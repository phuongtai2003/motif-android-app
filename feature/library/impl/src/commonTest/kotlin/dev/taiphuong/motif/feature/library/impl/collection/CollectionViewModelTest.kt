package dev.taiphuong.motif.feature.library.impl.collection

import androidx.lifecycle.viewModelScope
import dev.taiphuong.motif.core.model.CollectionId
import dev.taiphuong.motif.core.testing.fake.FakeCollectionRepository
import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fake.FakeTasteRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.core.testing.fixture.sampleDesign
import dev.taiphuong.motif.domain.design.repository.CollectionWriteResult
import dev.taiphuong.motif.domain.design.rule.CollectionNameProblem
import dev.taiphuong.motif.domain.design.usecase.RenameCollection
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.model.TagKind
import dev.taiphuong.motif.domain.taste.usecase.RateDesign
import dev.taiphuong.motif.feature.library.api.AddToCollectionNavKey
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
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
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
    private val templates = FakeTemplateRepository(listOf(musicCard03))
    private val tasteRepository = FakeTasteRepository()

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
    }

    @Test
    fun `a good name renames the collection and closes the dialog`() = runTest {
        val viewModel = viewModelWithThreeDesigns()
        viewModel.onIntent(CollectionIntent.StartRename)
        assertTrue(viewModel.state.value.isRenaming)

        viewModel.onIntent(CollectionIntent.Rename(" Player "))

        assertEquals("Player", viewModel.state.value.name)
        assertFalse(viewModel.state.value.isRenaming)
    }

    @Test
    fun `a refused name keeps the dialog with the problem until it is dismissed`() = runTest {
        val viewModel = viewModelWithThreeDesigns()
        viewModel.onIntent(CollectionIntent.StartRename)

        viewModel.onIntent(CollectionIntent.Rename("calm MOODS"))

        val refused = CollectionWriteResult.NameRefused(CollectionNameProblem.TAKEN)
        assertEquals("Music app", viewModel.state.value.name)
        assertTrue(viewModel.state.value.isRenaming)
        assertEquals(refused, viewModel.state.value.lastRenameResult)

        viewModel.onIntent(CollectionIntent.DismissRename)
        assertFalse(viewModel.state.value.isRenaming)
    }

    @Test
    fun `a removed design leaves the collection and stays saved`() = runTest {
        val viewModel = viewModelWithThreeDesigns()

        viewModel.onIntent(CollectionIntent.RemoveDesign(tidalGlass))

        assertEquals(listOf("Rising Tide", "Slow Harbor"), viewModel.state.value.cells.map { it.title })
        assertTrue(isSaved())
    }

    @Test
    fun `the save button takes the save mark of a design`() = runTest {
        val viewModel = viewModelWithThreeDesigns()

        viewModel.onIntent(CollectionIntent.SetSaved(tidalGlass, isSaved = false))

        assertFalse(isSaved())
    }

    @Test
    fun `the save button teaches the tags of the design and takes the lesson back`() = runTest {
        val warmDesign = designs.first().run { copy(recipe = recipe.copy(tags = listOf("warm"))) }
        val viewModel = viewModelWithThreeDesigns()
        designRepository.setDesigns(listOf(warmDesign))

        viewModel.onIntent(CollectionIntent.SetSaved(tidalGlass, isSaved = true))
        assertEquals(mapOf(Tag(TagKind.TONE, "warm") to 2.0), tasteRepository.weights())

        viewModel.onIntent(CollectionIntent.SetSaved(tidalGlass, isSaved = false))
        assertEquals(mapOf(Tag(TagKind.TONE, "warm") to 1.0), tasteRepository.weights())
    }

    @Test
    fun `a deleted collection asks once to go back and keeps what it showed`() = runTest {
        val viewModel = viewModelWithThreeDesigns()
        val effects = viewModel.recordEffects()
        val stateBefore = viewModel.state.value

        viewModel.onIntent(CollectionIntent.Delete)
        collectionRepository.create("Travel")

        assertEquals(listOf<CollectionEffect>(CollectionEffect.GoBack), effects)
        assertEquals(stateBefore, viewModel.state.value)
        assertTrue(isSaved())
    }

    @Test
    fun `a collection that is not stored asks once to go back`() = runTest {
        val viewModel = viewModel(CollectionId(9))
        val effects = viewModel.recordEffects()

        collectionRepository.create("Travel")

        assertEquals(listOf<CollectionEffect>(CollectionEffect.GoBack), effects)
        assertEquals(CollectionUiState(), viewModel.state.value)
    }

    @Test
    fun `the name dialog stays when the new name can't be written`() = runTest {
        val viewModel = viewModelWithThreeDesigns()
        viewModel.onIntent(CollectionIntent.StartRename)
        val stateBefore = viewModel.state.value
        collectionRepository.failsWrites = true

        viewModel.onIntent(CollectionIntent.Rename("Player"))

        assertEquals(stateBefore.copy(lastRenameResult = CollectionWriteResult.Failed), viewModel.state.value)
    }

    @Test
    fun `a delete that can't be written says so and changes nothing else`() = runTest {
        val viewModel = viewModelWithThreeDesigns()
        val effects = viewModel.recordEffects()
        val stateBefore = viewModel.state.value
        collectionRepository.failsWrites = true

        viewModel.onIntent(CollectionIntent.Delete)

        assertEquals(stateBefore, viewModel.state.value)
        assertEquals(
            listOf<CollectionEffect>(CollectionEffect.ShowMessage(CollectionMessage.COULD_NOT_DELETE)),
            effects,
        )
    }

    @Test
    fun `a design that can't be removed stays in the collection with a message`() = runTest {
        val viewModel = viewModelWithThreeDesigns()
        val effects = viewModel.recordEffects()
        val stateBefore = viewModel.state.value
        collectionRepository.failsWrites = true

        viewModel.onIntent(CollectionIntent.RemoveDesign(tidalGlass))

        assertEquals(stateBefore, viewModel.state.value)
        assertEquals(
            listOf<CollectionEffect>(CollectionEffect.ShowMessage(CollectionMessage.COULD_NOT_REMOVE)),
            effects,
        )
    }

    @Test
    fun `a tap on a design asks for its Detail`() = runTest {
        val viewModel = viewModelWithThreeDesigns()

        viewModel.onIntent(CollectionIntent.OpenDesign(tidalGlass))

        assertEquals(CollectionEffect.ShowDetail(tidalGlass), viewModel.effects.first())
    }

    @Test
    fun `Add to collection asks for the sheet of that design`() = runTest {
        val viewModel = viewModelWithThreeDesigns()

        viewModel.onIntent(CollectionIntent.AddToCollection(tidalGlass))

        assertEquals(CollectionEffect.Navigate(AddToCollectionNavKey(tidalGlass)), viewModel.effects.first())
    }

    @Test
    fun `the Back button asks to go back`() = runTest {
        val viewModel = viewModelWithThreeDesigns()

        viewModel.onIntent(CollectionIntent.GoBack)

        assertEquals(CollectionEffect.GoBack, viewModel.effects.first())
    }

    private fun CollectionViewModel.recordEffects(): List<CollectionEffect> =
        mutableListOf<CollectionEffect>().also { viewModelScope.launch { effects.toList(it) } }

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
        templates,
        RenameCollection(collectionRepository),
        RateDesign(designRepository, collectionRepository, templates, tasteRepository),
        CollectionNavKey(id),
    )
}
