package dev.taiphuong.motif.feature.library.impl.addtocollection

import dev.taiphuong.motif.core.model.CollectionId
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.testing.fake.FakeCollectionRepository
import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fake.FakeTasteRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.fixture.sampleDesign
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.repository.CollectionWriteResult
import dev.taiphuong.motif.domain.design.rule.CollectionNameProblem
import dev.taiphuong.motif.domain.design.usecase.CreateCollection
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.model.TagKind
import dev.taiphuong.motif.domain.taste.usecase.RateDesign
import dev.taiphuong.motif.feature.library.api.AddToCollectionNavKey
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class AddToCollectionViewModelTest {
    private val design = DesignId(7)
    private val music = CollectionId(1)
    private val calm = CollectionId(2)
    private val travel = CollectionId(3)
    private val repository = FakeCollectionRepository()
    private val designRepository = FakeDesignRepository(listOf(warmDesign(design)))
    private val tasteRepository = FakeTasteRepository()

    @BeforeTest
    fun replaceMainDispatcher() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun resetMainDispatcher() = Dispatchers.resetMain()

    @Test
    fun `every collection is listed newest first with a mark for each one that holds the design`() = runTest {
        val state = viewModelWithThreeCollections().state.value

        assertEquals(listOf("Travel", "Calm moods", "Music app"), state.collections.map { it.name })
        assertEquals(setOf(music, calm), state.collectionsOfDesign)
        assertFalse(state.isLoading)
    }

    @Test
    fun `a change of one mark puts the design in or takes it out and the other marks stay`() = runTest {
        val viewModel = viewModelWithThreeCollections()

        viewModel.onIntent(AddToCollectionIntent.SetInCollection(travel, holdsDesign = true))
        assertEquals(setOf(music, calm, travel), viewModel.state.value.collectionsOfDesign)

        viewModel.onIntent(AddToCollectionIntent.SetInCollection(music, holdsDesign = false))
        assertEquals(setOf(calm, travel), viewModel.state.value.collectionsOfDesign)
    }

    @Test
    fun `a design that is put in teaches its tags and taking it out changes no weight`() = runTest {
        val viewModel = viewModelWithThreeCollections()

        viewModel.onIntent(AddToCollectionIntent.SetInCollection(travel, holdsDesign = true))
        assertEquals(mapOf(Tag(TagKind.TONE, "warm") to 2.0), tasteRepository.weights())

        viewModel.onIntent(AddToCollectionIntent.SetInCollection(travel, holdsDesign = false))
        assertEquals(mapOf(Tag(TagKind.TONE, "warm") to 2.0), tasteRepository.weights())
    }

    @Test
    fun `a mark stays when its change can't be written`() = runTest {
        val viewModel = viewModelWithThreeCollections()
        val stateBefore = viewModel.state.value
        repository.failsWrites = true

        viewModel.onIntent(AddToCollectionIntent.SetInCollection(music, holdsDesign = false))
        viewModel.onIntent(AddToCollectionIntent.SetInCollection(travel, holdsDesign = true))

        assertEquals(stateBefore, viewModel.state.value)
    }

    @Test
    fun `a new collection closes the dialog and is the first one without a mark`() = runTest {
        val viewModel = viewModelWithThreeCollections()
        viewModel.onIntent(AddToCollectionIntent.StartNaming)
        assertTrue(viewModel.state.value.isNamingCollection)

        viewModel.onIntent(AddToCollectionIntent.Create(" Buttons "))

        val state = viewModel.state.value
        assertFalse(state.isNamingCollection)
        assertEquals("Buttons", state.collections.first().name)
        assertEquals(setOf(music, calm), state.collectionsOfDesign)
    }

    @Test
    fun `the dialog stays with the problem of a refused name and opens without it the next time`() = runTest {
        val viewModel = viewModelWithThreeCollections()
        viewModel.onIntent(AddToCollectionIntent.StartNaming)

        viewModel.onIntent(AddToCollectionIntent.Create("music APP"))

        assertTrue(viewModel.state.value.isNamingCollection)
        assertEquals(
            CollectionWriteResult.NameRefused(CollectionNameProblem.TAKEN),
            viewModel.state.value.lastCreateResult,
        )

        viewModel.onIntent(AddToCollectionIntent.DismissNaming)
        assertFalse(viewModel.state.value.isNamingCollection)

        viewModel.onIntent(AddToCollectionIntent.StartNaming)
        assertEquals(null, viewModel.state.value.lastCreateResult)
    }

    @Test
    fun `the dialog stays when the collection can't be written`() = runTest {
        val viewModel = viewModelWithThreeCollections()
        viewModel.onIntent(AddToCollectionIntent.StartNaming)
        repository.failsWrites = true

        viewModel.onIntent(AddToCollectionIntent.Create("Buttons"))

        assertTrue(viewModel.state.value.isNamingCollection)
        assertEquals(CollectionWriteResult.Failed, viewModel.state.value.lastCreateResult)
    }

    private fun warmDesign(id: DesignId): Design =
        sampleDesign(id.value, "Tidal Glass").run { copy(recipe = recipe.copy(tags = listOf("warm"))) }

    private suspend fun viewModelWithThreeCollections(): AddToCollectionViewModel {
        listOf("Music app", "Calm moods", "Travel").forEach { repository.create(it) }
        repository.addDesign(music, design)
        repository.addDesign(calm, design)
        return AddToCollectionViewModel(
            repository,
            CreateCollection(repository),
            RateDesign(designRepository, repository, FakeTemplateRepository(), tasteRepository),
            AddToCollectionNavKey(design),
        )
    }
}
