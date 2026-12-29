package dev.taiphuong.motif.core.database.dao

import androidx.room3.Room
import androidx.room3.executeSQL
import androidx.room3.useWriterConnection
import dev.taiphuong.motif.core.database.MotifDatabase
import dev.taiphuong.motif.core.database.entity.DesignLessonEntity
import dev.taiphuong.motif.core.database.entity.TagWeightEntity
import dev.taiphuong.motif.core.database.testDriver
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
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
        val kinds = listOf("STYLE_ANSWER", "TONE_ANSWER")
        dao.replaceAnswers(kinds, listOf(TagWeightEntity("STYLE_ANSWER", "neon", learned = 1.0)))
        val secondRound = TagWeightEntity("TONE_ANSWER", "warm", learned = 0.5)

        dao.replaceAnswers(kinds, listOf(secondRound))

        assertEquals(
            setOf(
                TagWeightEntity("THEME", "music", learned = 1.0),
                TagWeightEntity("STYLE", "neon", learned = 1.0),
                secondRound,
            ),
            dao.tagWeights().toSet(),
        )
    }

    @Test
    fun `picks and answers are removed and what was learned stays`() = runTest {
        dao.learnFrom(DesignLessonEntity(insertDesign(), amount = 1.0), tags)
        dao.setPickedAt("THEME", "music", pickedAt = 5)
        dao.replaceAnswers(listOf("TONE_ANSWER"), listOf(TagWeightEntity("TONE_ANSWER", "warm", learned = 0.5)))

        dao.removePicksAndAnswers(listOf("STYLE_ANSWER", "TONE_ANSWER"))

        assertEquals(mapOf("music" to null, "neon" to null), pickedAtByTag())
        assertEquals(mapOf("music" to 1.0, "neon" to 1.0), learnedByTag())
    }

    private suspend fun insertDesign(): Long = database.designDao().insert(designRow(title = "Design"))

    private suspend fun learnedByTag(): Map<String, Double> = dao.tagWeights().associate { it.tag to it.learned }

    private suspend fun pickedAtByTag(): Map<String, Long?> = dao.tagWeights().associate { it.tag to it.pickedAt }
}
