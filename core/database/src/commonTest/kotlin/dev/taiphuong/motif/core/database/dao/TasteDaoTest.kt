package dev.taiphuong.motif.core.database.dao

import androidx.room3.Room
import androidx.room3.executeSQL
import androidx.room3.useWriterConnection
import dev.taiphuong.motif.core.database.MotifDatabase
import dev.taiphuong.motif.core.database.entity.CollectionDesignEntity
import dev.taiphuong.motif.core.database.entity.CollectionEntity
import dev.taiphuong.motif.core.database.entity.DesignLessonEntity
import dev.taiphuong.motif.core.database.entity.TagWeightEntity
import dev.taiphuong.motif.core.database.testDriver
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest

class TasteDaoTest {
    private val database = Room.inMemoryDatabaseBuilder<MotifDatabase>()
        .setDriver(testDriver())
        .build()
    private val dao = database.tasteDao()
    private val tags = listOf(TagWeightEntity("THEME", "music"), TagWeightEntity("STYLE", "neon"))

    @AfterTest
    fun closeDatabase() = database.close()

    @Test
    fun `the same lesson twice counts once and a lesson of 0 takes it back`() = runTest {
        val design = insertDesign()

        dao.learnFrom(DesignLessonEntity(design, amount = 1.0), tags)
        dao.learnFrom(DesignLessonEntity(design, amount = 1.0), tags)
        assertEquals(mapOf("music" to 1.0, "neon" to 1.0), learnedByTag())

        dao.learnFrom(DesignLessonEntity(design, amount = 0.0), tags)
        assertEquals(mapOf("music" to 0.0, "neon" to 0.0), learnedByTag())
    }

    @Test
    fun `a lesson of 0 for a design without a lesson changes nothing`() = runTest {
        val design = insertDesign()

        dao.learnFrom(DesignLessonEntity(design, amount = 0.0), tags)

        assertNull(dao.lessonAmount(design))
        assertEquals(emptyMap(), learnedByTag())
    }

    @Test
    fun `a deleted design takes its lesson along and leaves the weights`() = runTest {
        val design = insertDesign()
        dao.learnFrom(DesignLessonEntity(design, amount = 1.0), tags)

        database.useWriterConnection { it.executeSQL("DELETE FROM designs WHERE id = $design") }

        assertNull(dao.lessonAmount(design))
        assertEquals(mapOf("music" to 1.0, "neon" to 1.0), learnedByTag())
    }

    @Test
    fun `a pick is stored with its time and taking it away keeps what was learned`() = runTest {
        dao.learnFrom(DesignLessonEntity(insertDesign(), amount = 1.0), tags)

        dao.setPickedAt("THEME", "music", pickedAt = 5)
        dao.setPickedAt("TONE", "warm", pickedAt = 6)
        assertEquals(mapOf("music" to 5L, "neon" to null, "warm" to 6L), pickedAtByTag())

        dao.setPickedAt("THEME", "music", pickedAt = null)
        assertEquals(mapOf("music" to null, "neon" to null, "warm" to 6L), pickedAtByTag())
        assertEquals(mapOf("music" to 1.0, "neon" to 1.0, "warm" to 0.0), learnedByTag())
    }

    @Test
    fun `new answers replace the ones of the round before and nothing else`() = runTest {
        dao.learnFrom(DesignLessonEntity(insertDesign(), amount = 1.0), tags)
        dao.setPickedAt("THEME", "music", pickedAt = 5)
        dao.replaceAnswers(listOf(TagWeightEntity("STYLE", "neon", answered = 1.0)))

        dao.replaceAnswers(
            listOf(TagWeightEntity("THEME", "music", answered = 1.0), TagWeightEntity("TONE", "warm", answered = 0.5)),
        )

        assertEquals(
            setOf(
                TagWeightEntity("THEME", "music", pickedAt = 5, learned = 1.0, answered = 1.0),
                TagWeightEntity("STYLE", "neon", learned = 1.0),
                TagWeightEntity("TONE", "warm", answered = 0.5),
            ),
            dao.tagWeights().toSet(),
        )
    }

    @Test
    fun `picks and answers are removed and what was learned stays`() = runTest {
        dao.learnFrom(DesignLessonEntity(insertDesign(), amount = 1.0), tags)
        dao.setPickedAt("THEME", "music", pickedAt = 5)
        dao.replaceAnswers(
            listOf(TagWeightEntity("STYLE", "neon", answered = 1.0), TagWeightEntity("TONE", "warm", answered = 0.5)),
        )

        dao.removePicksAndAnswers()

        assertEquals(mapOf("music" to null, "neon" to null, "warm" to null), pickedAtByTag())
        assertEquals(mapOf("music" to 1.0, "neon" to 1.0, "warm" to 0.0), learnedByTag())
        assertEquals(mapOf("music" to 0.0, "neon" to 0.0, "warm" to 0.0), answeredByTag())
    }

    @Test
    fun `new picks replace the old picks and the answers and what was learned stays`() = runTest {
        dao.learnFrom(DesignLessonEntity(insertDesign(), amount = 1.0), tags)
        dao.setPickedAt("THEME", "music", pickedAt = 5)
        dao.setPickedAt("TONE", "warm", pickedAt = 6)
        dao.replaceAnswers(listOf(TagWeightEntity("STYLE", "neon", answered = 0.5)))
        val newPicks = listOf(
            TagWeightEntity("STYLE", "neon", pickedAt = 8),
            TagWeightEntity("THEME", "travel", pickedAt = 7),
        )

        dao.replacePicks(newPicks)

        assertEquals(mapOf("music" to null, "neon" to 8L, "warm" to null, "travel" to 7L), pickedAtByTag())
        assertEquals(mapOf("music" to 1.0, "neon" to 1.0, "warm" to 0.0, "travel" to 0.0), learnedByTag())
        assertEquals(setOf(0.0), answeredByTag().values.toSet())
    }

    @Test
    fun `everything is forgotten with its lessons and saves and collections stay`() = runTest {
        val design = insertDesign()
        dao.learnFrom(DesignLessonEntity(design, amount = 1.0), tags)
        dao.setPickedAt("THEME", "music", pickedAt = 5)
        val collections = database.collectionDao()
        val collection = collections.insert(CollectionEntity(name = "Album", createdAt = 1))
        collections.addAndSaveDesign(CollectionDesignEntity(collection, design, addedAt = 6))

        dao.forgetEverything()

        assertEquals(emptyList(), dao.tagWeights())
        assertNull(dao.lessonAmount(design))
        assertEquals(6, database.designDao().design(design)?.bookmarkedAt)
        assertEquals(listOf(design), collections.observeDesigns(collection).first().map { it.id })
    }

    @Test
    fun `a pick that is stored later comes to the one who watches`() = runTest {
        val pickedTags = dao.observeTagWeights().map { rows -> rows.filter { it.pickedAt != null }.map { it.tag } }
        val firstPick = async { pickedTags.first { it.isNotEmpty() } }

        dao.setPickedAt("THEME", "music", pickedAt = 5)

        assertEquals(listOf("music"), firstPick.await())
    }

    private suspend fun insertDesign(): Long = database.designDao().insert(designRow(title = "Design"))

    private suspend fun learnedByTag(): Map<String, Double> = dao.tagWeights().associate { it.tag to it.learned }

    private suspend fun answeredByTag(): Map<String, Double> = dao.tagWeights().associate { it.tag to it.answered }

    private suspend fun pickedAtByTag(): Map<String, Long?> = dao.tagWeights().associate { it.tag to it.pickedAt }
}
