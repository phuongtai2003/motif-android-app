package dev.taiphuong.motif.domain.design.usecase

import dev.taiphuong.motif.core.model.CollectionId
import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.model.DesignList
import dev.taiphuong.motif.core.testing.fake.FakeCollectionRepository
import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fixture.ctaButton01
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.core.testing.fixture.sampleDesign
import dev.taiphuong.motif.domain.design.model.Design
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest

class ObserveIdsOfListTest {
    private val designs = listOf(
        design(id = 4, template = musicCard03.id, tag = "calm"),
        design(id = 1, template = ctaButton01.id, tag = "bold"),
        design(id = 3, template = musicCard03.id, tag = "bold"),
        design(id = 2, template = ctaButton01.id, tag = "calm"),
    )
    private val designRepository = FakeDesignRepository(designs, templates = listOf(musicCard03, ctaButton01))
    private val collectionRepository = FakeCollectionRepository(designs)
    private val observeIdsOfList = ObserveIdsOfList(designRepository, collectionRepository)

    @Test
    fun `the ids of Feed are in its order and only of the picked type`() = runTest {
        assertEquals(listOf<Long>(4, 1, 3, 2), idsOf(DesignList.Feed(type = null)))
        assertEquals(listOf<Long>(1, 2), idsOf(DesignList.Feed(ComponentType.BUTTON)))
    }

    @Test
    fun `the ids of Saved have the last saved first and only those with the picked tag`() = runTest {
        listOf<Long>(1, 4, 3).forEach { designRepository.save(DesignId(it)) }

        assertEquals(listOf<Long>(3, 4, 1), idsOf(DesignList.Saved(tag = null)))
        assertEquals(listOf<Long>(3, 1), idsOf(DesignList.Saved(tag = "bold")))
    }

    @Test
    fun `the ids of a collection have the last added first and none of another collection`() = runTest {
        val musicApp = CollectionId(1)
        val travelApp = CollectionId(2)
        collectionRepository.create("Music app")
        collectionRepository.create("Travel app")
        listOf<Long>(2, 4, 1).forEach { collectionRepository.addDesign(musicApp, DesignId(it)) }
        collectionRepository.addDesign(travelApp, DesignId(3))

        assertEquals(listOf<Long>(1, 4, 2), idsOf(DesignList.InCollection(musicApp)))
    }

    @Test
    fun `the ids of History have the last seen first`() = runTest {
        designRepository.markSeen(setOf(DesignId(3)))
        designRepository.markSeen(setOf(DesignId(1), DesignId(4)))
        designRepository.startNewDay(emptyList())

        assertEquals(listOf<Long>(4, 1, 3), idsOf(DesignList.History))
    }

    @Test
    fun `a design on its own has one empty list`() = runTest {
        assertEquals(listOf(emptyList()), observeIdsOfList(DesignList.OnlyThisOne).toList())
    }

    @Test
    @OptIn(ExperimentalCoroutinesApi::class)
    fun `a change that moves no design gives no new list`() = runTest {
        designRepository.save(DesignId(1))
        val lists = mutableListOf<List<DesignId>>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            observeIdsOfList(DesignList.Saved(tag = null)).collect(lists::add)
        }

        designRepository.markSeen(setOf(DesignId(1)))
        designRepository.save(DesignId(2))

        assertEquals(listOf(listOf(DesignId(1)), listOf(DesignId(2), DesignId(1))), lists)
    }

    private suspend fun idsOf(list: DesignList): List<Long> = observeIdsOfList(list).first().map { it.value }

    private fun design(id: Long, template: String, tag: String): Design {
        val design = sampleDesign(id, title = "Design $id")
        return design.copy(recipe = design.recipe.copy(template = template, tags = listOf(tag)))
    }
}
