package dev.taiphuong.motif.data.taste.repository

import dev.taiphuong.motif.core.database.entity.DesignLessonEntity
import dev.taiphuong.motif.core.database.entity.TagWeightEntity
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.domain.taste.model.Lesson
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.model.TagKind
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.test.runTest

private val design = DesignId(4)
private val music = Tag(TagKind.THEME, "music")
private val retro = Tag(TagKind.STYLE, "retro")

class RoomTasteRepositoryTest {
    private val tasteDao = FakeTasteDao()
    private val repository = RoomTasteRepository(tasteDao)

    @Test
    fun `each tag has the weight of its pick and of what was learned`() = runTest {
        tasteDao.rows = listOf(
            TagWeightEntity("THEME", "music", learned = 2.0),
            TagWeightEntity("STYLE", "retro", pickedAt = 5, learned = -5.0),
            TagWeightEntity("TONE", "neon", learned = -5.0),
        )

        assertEquals(mapOf(music to 3.0, retro to 6.0, Tag(TagKind.TONE, "neon") to 0.1), repository.weights())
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
}
