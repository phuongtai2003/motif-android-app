package dev.taiphuong.motif.feature.library.impl.collection

import dev.taiphuong.motif.core.model.CollectionId
import dev.taiphuong.motif.core.testing.fake.FakeCollectionRepository
import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.core.testing.fixture.sampleDesign
import dev.taiphuong.motif.domain.design.repository.CollectionWriteResult
import dev.taiphuong.motif.domain.design.rule.CollectionNameProblem
import dev.taiphuong.motif.domain.design.usecase.RenameCollection
import dev.taiphuong.motif.feature.library.api.CollectionNavKey
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class CollectionViewModelTest {
    private val designs = listOf("Tidal Glass", "Slow Harbor", "Rising Tide").mapIndexed { index, title ->
        sampleDesign(index + 1L, title)
    }
    private val tidalGlass = designs.first().id
    private val music = CollectionId(1)
    private val collectionRepository = FakeCollectionRepository(designs)
    private val designRepository = FakeDesignRepository(designs)

    @BeforeTest
    fun replaceMainDispatcher() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun resetMainDispatcher() = Dispatchers.resetMain()

    @Test
    fun `a collection shows its name and its designs with the last added first`() = runTest {
        val state = viewModelWithThreeDesigns().state.value

        assertEquals("Music app", state.name)
        assertEquals(listOf("Rising Tide", "Slow Harbor", "Tidal Glass"), state.cells.map { it.title })
        assertFalse(state.isLoading)
        assertFalse(state.isGone)
    }

    @Test
    fun `a good name renames the collection and closes the dialog`() = runTest {
        val viewModel = viewModelWithThreeDesigns()
        viewModel.onAction(CollectionAction.StartRename)
        assertTrue(viewModel.state.value.isRenaming)

        viewModel.onAction(CollectionAction.Rename(" Player "))

        assertEquals("Player", viewModel.state.value.name)
        assertFalse(viewModel.state.value.isRenaming)
    }

    @Test
    fun `a refused name keeps the dialog with the problem until it is dismissed`() = runTest {
        val viewModel = viewModelWithThreeDesigns()
        viewModel.onAction(CollectionAction.StartRename)

        viewModel.onAction(CollectionAction.Rename("calm MOODS"))

        val refused = CollectionWriteResult.NameRefused(CollectionNameProblem.TAKEN)
        assertEquals("Music app", viewModel.state.value.name)
        assertTrue(viewModel.state.value.isRenaming)
        assertEquals(refused, viewModel.state.value.lastRenameResult)

        viewModel.onAction(CollectionAction.DismissRename)
        assertFalse(viewModel.state.value.isRenaming)
    }

    @Test
    fun `a removed design leaves the collection and stays saved`() = runTest {
        val viewModel = viewModelWithThreeDesigns()

        viewModel.onAction(CollectionAction.RemoveDesign(tidalGlass))

        assertEquals(listOf("Rising Tide", "Slow Harbor"), viewModel.state.value.cells.map { it.title })
        assertTrue(isSaved())
    }

    @Test
    fun `the save button takes the save mark of a design`() = runTest {
        val viewModel = viewModelWithThreeDesigns()

        viewModel.onAction(CollectionAction.SetSaved(tidalGlass, isSaved = false))

        assertFalse(isSaved())
    }

    @Test
    fun `a deleted collection is gone`() = runTest {
        val viewModel = viewModelWithThreeDesigns()

        viewModel.onAction(CollectionAction.Delete)

        assertTrue(viewModel.state.value.isGone)
        assertTrue(isSaved())
    }

    @Test
    fun `a collection that is not stored is gone`() = runTest {
        assertEquals(CollectionUiState(isGone = true), viewModel(CollectionId(9)).state.value)
    }

    @Test
    fun `the name dialog stays when the new name can't be written`() = runTest {
        val viewModel = viewModelWithThreeDesigns()
        viewModel.onAction(CollectionAction.StartRename)
        val stateBefore = viewModel.state.value
        collectionRepository.failsWrites = true

        viewModel.onAction(CollectionAction.Rename("Player"))

        assertEquals(stateBefore.copy(lastRenameResult = CollectionWriteResult.Failed), viewModel.state.value)
    }

    @Test
    fun `a delete that can't be written says so and changes nothing else`() = runTest {
        val viewModel = viewModelWithThreeDesigns()
        val stateBefore = viewModel.state.value
        collectionRepository.failsWrites = true

        viewModel.onAction(CollectionAction.Delete)
        assertEquals(stateBefore.copy(message = CollectionMessage.COULD_NOT_DELETE), viewModel.state.value)

        viewModel.onAction(CollectionAction.DismissMessage)
        assertEquals(stateBefore, viewModel.state.value)
    }

    @Test
    fun `a design that can't be removed stays in the collection with a message`() = runTest {
        val viewModel = viewModelWithThreeDesigns()
        val stateBefore = viewModel.state.value
        collectionRepository.failsWrites = true

        viewModel.onAction(CollectionAction.RemoveDesign(tidalGlass))

        assertEquals(stateBefore.copy(message = CollectionMessage.COULD_NOT_REMOVE), viewModel.state.value)
    }

    private suspend fun isSaved(): Boolean =
        designRepository.observeSavedDesigns().first().any { it.id == tidalGlass }

    private suspend fun viewModelWithThreeDesigns(): CollectionViewModel {
        collectionRepository.create("Music app")
        collectionRepository.create("Calm moods")
        designs.forEach {
            designRepository.save(it.id)
            collectionRepository.addDesign(music, it.id)
        }
        return viewModel(music)
    }

    private fun viewModel(id: CollectionId) = CollectionViewModel(
        collectionRepository,
        designRepository,
        FakeTemplateRepository(listOf(musicCard03)),
        RenameCollection(collectionRepository),
        CollectionNavKey(id),
    )
}
