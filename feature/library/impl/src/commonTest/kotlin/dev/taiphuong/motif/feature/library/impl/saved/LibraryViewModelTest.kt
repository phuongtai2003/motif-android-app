package dev.taiphuong.motif.feature.library.impl.saved

import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.testing.fake.FakeCollectionRepository
import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fake.FakeTasteRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.fake.widget.FakeHomeScreen
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.core.testing.fixture.sampleDesign
import dev.taiphuong.motif.core.ui.toCells
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.model.TagKind
import dev.taiphuong.motif.domain.taste.usecase.RateDesign
import dev.taiphuong.motif.feature.library.api.AddToCollectionNavKey
import dev.taiphuong.motif.feature.library.api.CollectionListNavKey
import dev.taiphuong.motif.feature.widget.api.DesignOfTheDayNavKey
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class LibraryViewModelTest {
    private val templates = FakeTemplateRepository(listOf(musicCard03))
    private val tidalGlass = sampleDesign(1, "Tidal Glass")
    private val slowHarbor = sampleDesign(2, "Slow Harbor")
    private val risingTide = sampleDesign(3, "Rising Tide")
    private val repository = FakeDesignRepository(listOf(tidalGlass, slowHarbor, risingTide))
    private val tasteRepository = FakeTasteRepository()

    @BeforeTest
    fun replaceMainDispatcher() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun resetMainDispatcher() = Dispatchers.resetMain()

    @Test
    fun `the saved designs become cells with the last saved first`() = runTest {
        repository.save(tidalGlass.id)
        repository.save(risingTide.id)

        val viewModel = libraryViewModel()

        val savedDesigns = listOf(risingTide.copy(isSaved = true), tidalGlass.copy(isSaved = true))
        assertEquals(savedDesigns.toCells(mapOf(musicCard03.id to musicCard03)), viewModel.state.value.cells)
        assertFalse(viewModel.state.value.isLoading)
    }

    @Test
    fun `without a saved design there is no cell and nothing loads`() = runTest {
        val viewModel = libraryViewModel()

        val nothingSaved = LibraryUiState(cells = emptyList(), isLoading = false, showsDesignOfTheDay = true)
        assertEquals(nothingSaved, viewModel.state.value)
    }

    @Test
    fun `a design that is no longer saved leaves the list`() = runTest {
        repository.save(tidalGlass.id)
        repository.save(risingTide.id)
        val viewModel = libraryViewModel()

        viewModel.onIntent(LibraryIntent.SetSaved(risingTide.id, isSaved = false))

        assertEquals(listOf(tidalGlass.id), viewModel.state.value.cells.map { it.id })
    }

    @Test
    fun `a design that leaves the list takes its lesson back and teaches it again when it is saved again`() = runTest {
        repository.setDesigns(listOf(tidalGlass.withTags("warm")))
        val viewModel = libraryViewModel()

        viewModel.onIntent(LibraryIntent.SetSaved(tidalGlass.id, isSaved = true))
        assertEquals(mapOf(Tag(TagKind.TONE, "warm") to 2.0), tasteRepository.weights())

        viewModel.onIntent(LibraryIntent.SetSaved(tidalGlass.id, isSaved = false))
        assertEquals(mapOf(Tag(TagKind.TONE, "warm") to 1.0), tasteRepository.weights())
    }

    @Test
    fun `when a save mark can't be removed the list stays as it is`() = runTest {
        repository.save(tidalGlass.id)
        val viewModel = libraryViewModel()
        val stateBefore = viewModel.state.value
        repository.failsWrites = true

        viewModel.onIntent(LibraryIntent.SetSaved(tidalGlass.id, isSaved = false))

        assertEquals(listOf(tidalGlass.id), stateBefore.cells.map { it.id })
        assertEquals(stateBefore, viewModel.state.value)
    }

    @Test
    fun `the tags of the saved designs are ordered by their number of designs and then by name`() = runTest {
        repository.setDesigns(
            listOf(
                savedDesign(1, "ocean", "warm"),
                savedDesign(2, "warm", "calm"),
                savedDesign(3, "night", "night"),
                sampleDesign(4, "Not saved").withTags("night", "retro"),
            ),
        )

        val viewModel = libraryViewModel()

        assertEquals(listOf("warm", "calm", "night", "ocean"), viewModel.state.value.tags)
        assertNull(viewModel.state.value.selectedTag)
    }

    @Test
    fun `a selected tag leaves only its designs and every tag stays`() = runTest {
        val viewModel = viewModelWithTwoTags()

        viewModel.onIntent(LibraryIntent.SelectTag("warm"))

        assertEquals("warm", viewModel.state.value.selectedTag)
        assertEquals(listOf(1L, 2L), viewModel.savedIds())
        assertEquals(listOf("warm", "ocean"), viewModel.state.value.tags)
    }

    @Test
    fun `without a selected tag every saved design is back`() = runTest {
        val viewModel = viewModelWithTwoTags()
        viewModel.onIntent(LibraryIntent.SelectTag("ocean"))

        viewModel.onIntent(LibraryIntent.SelectTag(null))

        assertNull(viewModel.state.value.selectedTag)
        assertEquals(listOf(1L, 2L, 3L), viewModel.savedIds())
    }

    @Test
    fun `a selected tag stays while another saved design has it`() = runTest {
        val viewModel = viewModelWithTwoTags()
        viewModel.onIntent(LibraryIntent.SelectTag("warm"))

        viewModel.onIntent(LibraryIntent.SetSaved(DesignId(1), isSaved = false))

        assertEquals("warm", viewModel.state.value.selectedTag)
        assertEquals(listOf(2L), viewModel.savedIds())
    }

    @Test
    fun `when no saved design has the selected tag any more no tag is selected and also not later`() = runTest {
        val viewModel = viewModelWithTwoTags()
        viewModel.onIntent(LibraryIntent.SelectTag("ocean"))

        viewModel.onIntent(LibraryIntent.SetSaved(DesignId(3), isSaved = false))

        assertNull(viewModel.state.value.selectedTag)
        assertEquals(listOf(1L, 2L), viewModel.savedIds())
        assertEquals(listOf("warm"), viewModel.state.value.tags)

        viewModel.onIntent(LibraryIntent.SetSaved(DesignId(3), isSaved = true))

        assertNull(viewModel.state.value.selectedTag)
    }

    @Test
    fun `a tap on a design asks for its Detail`() = runTest {
        val viewModel = libraryViewModel()

        viewModel.onIntent(LibraryIntent.OpenDesign(tidalGlass.id))

        assertEquals(LibraryEffect.ShowDetail(tidalGlass.id), viewModel.effects.first())
    }

    @Test
    fun `Add to collection asks for the sheet of that design`() = runTest {
        val viewModel = libraryViewModel()

        viewModel.onIntent(LibraryIntent.AddToCollection(tidalGlass.id))

        assertEquals(LibraryEffect.Navigate(AddToCollectionNavKey(tidalGlass.id)), viewModel.effects.first())
    }

    @Test
    fun `another view is asked for by its key`() = runTest {
        val viewModel = libraryViewModel()

        viewModel.onIntent(LibraryIntent.ShowView(CollectionListNavKey))

        assertEquals(LibraryEffect.ShowView(CollectionListNavKey), viewModel.effects.first())
    }

    @Test
    fun `the design of the day asks for its sheet`() = runTest {
        val viewModel = libraryViewModel()
        assertTrue(viewModel.state.value.showsDesignOfTheDay)

        viewModel.onIntent(LibraryIntent.OpenDesignOfTheDay)

        assertEquals(LibraryEffect.Navigate(DesignOfTheDayNavKey), viewModel.effects.first())
    }

    @Test
    fun `a phone without widgets has no design of the day`() = runTest {
        val viewModel = libraryViewModel(FakeHomeScreen(kinds = emptySet()))

        assertFalse(viewModel.state.value.showsDesignOfTheDay)
    }

    private fun libraryViewModel(homeScreen: FakeHomeScreen = FakeHomeScreen()) = LibraryViewModel(
        repository,
        templates,
        RateDesign(repository, FakeCollectionRepository(), templates, tasteRepository),
        homeScreen,
    )

    private fun viewModelWithTwoTags(): LibraryViewModel {
        repository.setDesigns(listOf(savedDesign(1, "warm"), savedDesign(2, "warm"), savedDesign(3, "ocean")))
        return libraryViewModel()
    }

    private fun LibraryViewModel.savedIds(): List<Long> = state.value.cells.map { it.id.value }

    private fun savedDesign(id: Long, vararg tags: String): Design =
        sampleDesign(id, "Design $id").withTags(*tags).copy(isSaved = true)

    private fun Design.withTags(vararg tags: String): Design = copy(recipe = recipe.copy(tags = tags.toList()))
}
