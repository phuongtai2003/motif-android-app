package dev.taiphuong.motif.data.taste.repository

import dev.taiphuong.motif.core.database.entity.DesignLessonEntity
import dev.taiphuong.motif.core.database.entity.TagWeightEntity
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.domain.taste.model.Lesson
import dev.taiphuong.motif.domain.taste.model.Picks
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.model.TagKind
import dev.taiphuong.motif.domain.taste.repository.TasteWriteResult
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest

private const val WEIGHT_WITHOUT_TASTE = 1.0
private val design = DesignId(4)
private val music = Tag(TagKind.THEME, "music")
private val retro = Tag(TagKind.STYLE, "retro")

private val neon = Tag(TagKind.TONE, "neon")

class RoomTasteRepositoryTest {
    private val tasteDao = FakeTasteDao()
    private var now = 1_000L
    private val repository = RoomTasteRepository(tasteDao) { now }

    @Test
    fun `each tag has the weight of its pick and of what was learned`() = runTest {
        tasteDao.rows = listOf(
            TagWeightEntity("THEME", "music", learned = 2.0),
            TagWeightEntity("STYLE", "retro", pickedAt = 5, learned = -5.0),
            TagWeightEntity("TONE", "neon", learned = -5.0),
        )

        assertEquals(mapOf(music to 3.0, retro to 6.0, neon to 0.1), repository.weights())
    }

    @Test
    fun `a row with an unknown kind is left out`() = runTest {
        tasteDao.rows = listOf(TagWeightEntity("MOOD", "calm"), TagWeightEntity("THEME", "music"))

        assertEquals(mapOf(music to 1.0), repository.weights())
    }

    @Test
    fun `weights that can't be read are null`() = runTest {
        tasteDao.failsReads = true

        assertNull(repository.weights())
    }

    @Test
    fun `a lesson is stored for the design and moves each of its tags`() = runTest {
        repository.learnFrom(design, setOf(music, retro), Lesson.NOT_FOR_ME)

        assertEquals(listOf(DesignLessonEntity(designId = 4, amount = -0.25)), tasteDao.lessons)
        assertEquals(mapOf(music to 0.75, retro to 0.75), repository.weights())
    }

    @Test
    fun `a lesson that can't be stored is given up without an error`() = runTest {
        tasteDao.failsWrites = true

        repository.learnFrom(design, setOf(music), Lesson.SAVED)

        assertEquals(emptyMap(), repository.weights())
    }

    @Test
    fun `picks come back in their order also when they have one time or the clock went back`() = runTest {
        repository.setPicked(retro, isPicked = true)
        repository.setPicked(neon, isPicked = true)
        now = 500
        repository.setPicked(music, isPicked = true)
        assertEquals(Picks(listOf(retro, neon, music)), repository.picks())

        repository.setPicked(neon, isPicked = false)
        assertEquals(Picks(listOf(retro, music)), repository.picks())
    }

    @Test
    fun `the weight adds the pick and what was learned and what was answered`() = runTest {
        repository.learnFrom(design, setOf(retro), Lesson.SAVED)
        repository.setPicked(retro, isPicked = true)

        repository.replaceAnswers(listOf(retro, neon, retro))

        assertEquals(mapOf(retro to 13.0, neon to 1.5), repository.weights())
    }

    @Test
    fun `only the answers of the last round count`() = runTest {
        repository.learnFrom(design, setOf(retro), Lesson.SAVED)
        repository.replaceAnswers(listOf(retro, neon))

        repository.replaceAnswers(listOf(neon))

        assertEquals(mapOf(retro to 2.0, neon to 1.5), repository.weights())
    }

    @Test
    fun `a new round of answers keeps the picks and the lessons that came after the last round`() = runTest {
        repository.replaceAnswers(listOf(retro, music))
        repository.learnFrom(design, setOf(retro), Lesson.SAVED)
        repository.setPicked(retro, isPicked = true)
        assertEquals(12.5, weightOf(retro))

        repository.replaceAnswers(listOf(neon, music, music))

        assertEquals(Picks(listOf(retro)), repository.picks())
        assertEquals(mapOf(retro to 12.0, neon to 1.5, music to 2.0), repository.weights())
    }

    @Test
    fun `a tag that is no longer picked keeps its answer`() = runTest {
        repository.replaceAnswers(listOf(retro))
        repository.setPicked(retro, isPicked = true)

        repository.setPicked(retro, isPicked = false)

        assertEquals(mapOf(retro to 1.5), repository.weights())
    }

    @Test
    fun `without picks and answers what was learned stays`() = runTest {
        repository.learnFrom(design, setOf(retro), Lesson.SAVED)
        repository.setPicked(retro, isPicked = true)
        repository.replaceAnswers(listOf(retro, neon))

        assertEquals(TasteWriteResult.Written, repository.removePicks())

        assertEquals(Picks(), repository.picks())
        assertEquals(2.0, weightOf(retro))
        assertEquals(WEIGHT_WITHOUT_TASTE, weightOf(neon))
    }

    @Test
    fun `new picks replace the old ones in their order and only what was learned stays`() = runTest {
        repository.learnFrom(design, setOf(retro), Lesson.SAVED)
        repository.setPicked(retro, isPicked = true)
        repository.replaceAnswers(listOf(retro, neon))

        assertEquals(TasteWriteResult.Written, repository.replacePicks(Picks(listOf(neon, music))))

        assertEquals(Picks(listOf(neon, music)), repository.picks())
        assertEquals(mapOf(retro to 2.0, neon to 11.0, music to 11.0), repository.weights())
    }

    @Test
    fun `nothing is left when everything is forgotten`() = runTest {
        repository.learnFrom(design, setOf(retro), Lesson.SAVED)
        repository.setPicked(music, isPicked = true)
        repository.replaceAnswers(listOf(neon))

        assertEquals(TasteWriteResult.Written, repository.forgetEverything())

        assertEquals(emptyMap(), repository.weights())
        assertEquals(emptyList(), tasteDao.lessons)
    }

    @Test
    fun `the watched picks follow each stored pick`() = runTest {
        assertEquals(Picks(), repository.observePicks().first())

        repository.setPicked(music, isPicked = true)
        repository.setPicked(retro, isPicked = true)

        assertEquals(Picks(listOf(music, retro)), repository.observePicks().first())
    }

    @Test
    fun `watched picks that can't be read are no picks`() = runTest {
        repository.setPicked(music, isPicked = true)
        tasteDao.failsReads = true

        assertEquals(Picks(), repository.observePicks().first())
    }

    @Test
    fun `picks that can't be read are null and a write that fails says so`() = runTest {
        tasteDao.failsWrites = true
        assertEquals(TasteWriteResult.Failed, repository.setPicked(music, isPicked = true))
        assertEquals(TasteWriteResult.Failed, repository.replaceAnswers(listOf(retro)))
        assertEquals(TasteWriteResult.Failed, repository.removePicks())
        assertEquals(TasteWriteResult.Failed, repository.replacePicks(Picks(listOf(music))))
        assertEquals(TasteWriteResult.Failed, repository.forgetEverything())

        tasteDao.failsReads = true
        assertNull(repository.picks())
    }

    private suspend fun weightOf(tag: Tag): Double =
        checkNotNull(repository.weights()).getOrElse(tag) { WEIGHT_WITHOUT_TASTE }
}
