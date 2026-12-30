package dev.taiphuong.motif.domain.taste.usecase

import dev.taiphuong.motif.core.model.CollectionId
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.testing.fake.FakeCollectionRepository
import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fake.FakeTasteRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.fixture.sampleDesign
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.repository.DesignRepository
import dev.taiphuong.motif.domain.design.repository.DesignWriteResult
import dev.taiphuong.motif.domain.taste.model.DesignRating
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.model.TagKind
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

private const val SLOW_WRITE_MILLIS = 1_000L

@OptIn(ExperimentalCoroutinesApi::class)
class RateDesignTest {
    private val unsaved = warmDesign(id = 1)
    private val savedInVersion1 = warmDesign(id = 2).copy(isSaved = true)
    private val designs = FakeDesignRepository(listOf(unsaved, savedInVersion1))
    private val collections = FakeCollectionRepository(listOf(unsaved, savedInVersion1))
    private val taste = FakeTasteRepository()
    private val rateDesign = rateDesignWith(designs)
    private val music = CollectionId(1)
    private val warm = Tag(TagKind.TONE, "warm")
    private val brutalist = Tag(TagKind.STYLE, "brutalist")

    @Test
    fun `a save teaches 1 and a second save teaches nothing more`() = runTest {
        repeat(2) { assertEquals(DesignWriteResult.Written(unsaved.id), rateDesign(DesignRating.Save(unsaved.id))) }

        assertEquals(mapOf(warm to 2.0), taste.weights())
    }

    @Test
    fun `an unsave takes the lesson back`() = runTest {
        rateDesign(DesignRating.Save(unsaved.id))

        rateDesign(DesignRating.Unsave(unsaved.id))

        assertEquals(mapOf(warm to 1.0), taste.weights())
        assertEquals(false, isSaved(unsaved.id))
    }

    @Test
    fun `a design that was saved in version 1 teaches nothing when it is saved or unsaved`() = runTest {
        rateDesign(DesignRating.Save(savedInVersion1.id))
        rateDesign(DesignRating.Unsave(savedInVersion1.id))

        assertEquals(emptyMap(), taste.weights())
        assertEquals(false, isSaved(savedInVersion1.id))
    }

    @Test
    fun `a copy teaches the tags of its own recipe and unsaving the copy takes them back`() = runTest {
        val recipe = unsaved.recipe.copy(tags = listOf("brutalist"))

        val result = rateDesign(DesignRating.SaveCopy(unsaved.id, recipe))
        assertEquals(DesignWriteResult.Written(DesignId(3)), result)
        assertEquals(mapOf(brutalist to 2.0), taste.weights())

        rateDesign(DesignRating.Unsave(DesignId(3)))
        assertEquals(mapOf(brutalist to 1.0), taste.weights())
    }

    @Test
    fun `a created design is saved once with its text and teaches the tags of its recipe`() = runTest {
        val recipe = unsaved.recipe.copy(tags = listOf("brutalist", "warm"))

        val result = rateDesign(DesignRating.SaveCreated(recipe, "a card about my cat"))

        val created = Design(DesignId(3), recipe, isSaved = true)
        assertEquals(DesignWriteResult.Written(created.id), result)
        assertEquals(listOf(created, savedInVersion1), designs.observeSavedDesigns().first())
        assertEquals("a card about my cat", designs.userPromptOf(created.id))
        assertEquals(mapOf(brutalist to 2.0, warm to 2.0), taste.weights())
    }

    @Test
    fun `a design that goes into a collection teaches 1`() = runTest {
        collections.create("Music app")

        val result = rateDesign(DesignRating.SaveInCollection(unsaved.id, music))

        assertEquals(DesignWriteResult.Written(unsaved.id), result)
        assertEquals(setOf(music), collections.observeCollectionsOf(unsaved.id).first())
        assertEquals(mapOf(warm to 2.0), taste.weights())
    }

    @Test
    fun `a saved design that goes into a collection teaches nothing`() = runTest {
        collections.create("Music app")

        rateDesign(DesignRating.SaveInCollection(savedInVersion1.id, music))

        assertEquals(setOf(music), collections.observeCollectionsOf(savedInVersion1.id).first())
        assertEquals(emptyMap(), taste.weights())
    }

    @Test
    fun `a failed save teaches nothing`() = runTest {
        designs.failsWrites = true
        collections.failsWrites = true

        val results = listOf(
            DesignRating.Save(unsaved.id),
            DesignRating.SaveInCollection(unsaved.id, music),
            DesignRating.SaveCopy(unsaved.id, unsaved.recipe),
            DesignRating.SaveCreated(unsaved.recipe, "a card about my cat"),
        ).map { rateDesign(it) }

        assertEquals(List(4) { DesignWriteResult.Failed }, results)
        assertEquals(emptyMap(), taste.weights())
    }

    @Test
    fun `a failed unsave takes nothing back`() = runTest {
        rateDesign(DesignRating.Save(unsaved.id))
        designs.failsWrites = true

        assertEquals(DesignWriteResult.Failed, rateDesign(DesignRating.Unsave(unsaved.id)))

        assertEquals(mapOf(warm to 2.0), taste.weights())
    }

    @Test
    fun `Not for me hides the design and takes a quarter and Undo gives it back`() = runTest {
        assertEquals(DesignWriteResult.Written(unsaved.id), rateDesign(DesignRating.NotForMe(unsaved.id)))
        assertEquals(savedInVersion1.id, firstInFeed())
        assertEquals(mapOf(warm to 0.75), taste.weights())

        assertEquals(DesignWriteResult.Written(unsaved.id), rateDesign(DesignRating.UndoNotForMe(unsaved.id)))
        assertEquals(unsaved.id, firstInFeed())
        assertEquals(mapOf(warm to 1.0), taste.weights())
    }

    @Test
    fun `Not for me on a saved or an unreadable design fails and hides nothing`() = runTest {
        designs.setDesigns(listOf(savedInVersion1, unsaved))
        val results = listOf(savedInVersion1.id, DesignId(99)).map { rateDesign(DesignRating.NotForMe(it)) }

        assertEquals(List(2) { DesignWriteResult.Failed }, results)
        assertEquals(savedInVersion1.id, firstInFeed())
        assertEquals(emptyMap(), taste.weights())
    }

    @Test
    fun `a save after Not for me makes the lesson 1 and Undo keeps it and shows the design`() = runTest {
        rateDesign(DesignRating.NotForMe(unsaved.id))

        rateDesign(DesignRating.Save(unsaved.id))
        assertEquals(mapOf(warm to 2.0), taste.weights())

        rateDesign(DesignRating.UndoNotForMe(unsaved.id))
        assertEquals(mapOf(warm to 2.0), taste.weights())
        assertEquals(unsaved.id, firstInFeed())
    }

    @Test
    fun `a failed Not for me teaches nothing and a failed Undo takes nothing back`() = runTest {
        designs.failsWrites = true
        assertEquals(DesignWriteResult.Failed, rateDesign(DesignRating.NotForMe(unsaved.id)))
        assertEquals(emptyMap(), taste.weights())
        designs.failsWrites = false
        rateDesign(DesignRating.NotForMe(unsaved.id))
        designs.failsWrites = true

        assertEquals(DesignWriteResult.Failed, rateDesign(DesignRating.UndoNotForMe(unsaved.id)))

        assertEquals(mapOf(warm to 0.75), taste.weights())
    }

    @Test
    fun `a design that can't be read is saved without a lesson`() = runTest {
        val unreadable = object : DesignRepository by designs {
            override suspend fun design(id: DesignId): Design? = null
        }

        val result = rateDesignWith(unreadable)(DesignRating.Save(unsaved.id))

        assertEquals(DesignWriteResult.Written(unsaved.id), result)
        assertEquals(true, isSaved(unsaved.id))
        assertEquals(emptyMap(), taste.weights())
    }

    @Test
    fun `a slow save and an unsave at once end at 0 with the design unsaved`() = runTest {
        val slowSaves = object : DesignRepository by designs {
            override suspend fun save(id: DesignId): DesignWriteResult {
                delay(SLOW_WRITE_MILLIS)
                return designs.save(id)
            }
        }
        val rateDesign = rateDesignWith(slowSaves)

        launch { rateDesign(DesignRating.Save(unsaved.id)) }
        launch { rateDesign(DesignRating.Unsave(unsaved.id)) }
        advanceUntilIdle()

        assertEquals(false, isSaved(unsaved.id))
        assertEquals(mapOf(warm to 1.0), taste.weights())
    }

    @Test
    fun `a running and a waiting rating finish both writes when their callers are cancelled`() = runTest {
        val alsoUnsaved = warmDesign(id = 3)
        designs.setDesigns(listOf(unsaved, alsoUnsaved))
        designs.writeMillis = SLOW_WRITE_MILLIS
        val screen = launch {
            launch { rateDesign(DesignRating.Save(unsaved.id)) }
            launch { rateDesign(DesignRating.Save(alsoUnsaved.id)) }
        }
        runCurrent()

        screen.cancel()
        advanceUntilIdle()

        assertEquals(listOf(true, true), listOf(unsaved, alsoUnsaved).map { isSaved(it.id) })
        assertEquals(mapOf(warm to 3.0), taste.weights())
    }

    private suspend fun firstInFeed(): DesignId? = designs.observeFirstOfFeed(type = null).first()

    private fun rateDesignWith(designs: DesignRepository) =
        RateDesign(designs, collections, FakeTemplateRepository(), taste)

    private suspend fun isSaved(id: DesignId): Boolean? = designs.design(id)?.isSaved

    private fun warmDesign(id: Long): Design =
        sampleDesign(id, "Design $id").run { copy(recipe = recipe.copy(tags = listOf("calm", "warm"))) }
}
