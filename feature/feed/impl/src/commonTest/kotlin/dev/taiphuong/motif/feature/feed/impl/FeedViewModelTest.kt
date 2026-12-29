package dev.taiphuong.motif.feature.feed.impl

import androidx.lifecycle.viewModelScope
import androidx.paging.testing.asSnapshot
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.fixture.ctaButton01
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.core.testing.fixture.sampleDesign
import dev.taiphuong.motif.core.ui.DesignCell
import dev.taiphuong.motif.domain.design.model.ComponentType
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.model.resolved
import dev.taiphuong.motif.domain.taste.usecase.AddQuickMix
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.job
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class FeedViewModelTest {
    private val buttonTemplate = ctaButton01
    private val templates = FakeTemplateRepository(listOf(musicCard03, buttonTemplate))

    private val tidalGlass = sampleDesign(1, "Tidal Glass")
    private val lemonPress = sampleDesign(2, "Lemon Press").withTemplate(buttonTemplate.id)
    private val tidalGlassCell =
        DesignCell(DesignId(1), "Tidal Glass", ComponentType.CARD, tidalGlass.recipe.resolved(musicCard03), false, 0)
    private val lemonPressCell =
        DesignCell(
            DesignId(2),
            "Lemon Press",
            ComponentType.BUTTON,
            lemonPress.recipe.resolved(buttonTemplate),
            false,
            0,
        )

    @BeforeTest
    fun replaceMainDispatcher() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun resetMainDispatcher() = Dispatchers.resetMain()

    @Test
    fun `each design becomes a cell with the type of its template`() = runTest {
        val viewModel = viewModelOf(FakeDesignRepository(listOf(tidalGlass, lemonPress)))

        assertEquals(listOf(tidalGlassCell, lemonPressCell), viewModel.allCells())
    }

    @Test
    fun `the first design is known before any page is read`() = runTest {
        val viewModel = viewModelOf(FakeDesignRepository(listOf(lemonPress, tidalGlass)))

        assertEquals(lemonPress.id, viewModel.state.value.firstDesign)
        assertFalse(viewModel.state.value.isLoading)
    }

    @Test
    fun `an empty feed has no first design and is not loading`() = runTest {
        val viewModel = viewModelOf(FakeDesignRepository())

        assertNull(viewModel.state.value.firstDesign)
        assertFalse(viewModel.state.value.isLoading)
    }

    @Test
    fun `the types are the ones with a template in the order of ComponentType and none is selected`() = runTest {
        val templates = FakeTemplateRepository(
            listOf(musicCard03.copy(type = ComponentType.LOADER), buttonTemplate, musicCard03, musicCard03),
        )

        val state = viewModelOf(FakeDesignRepository(), templates).state.value

        assertEquals(listOf(ComponentType.CARD, ComponentType.BUTTON, ComponentType.LOADER), state.types)
        assertNull(state.selectedType)
    }

    @Test
    fun `a selected type has only its own cells and its own first design until All is selected again`() = runTest {
        val viewModel = viewModelOf(repositoryWithBothTypes())

        viewModel.onTypeSelect(ComponentType.BUTTON)
        val buttons = viewModel.state.value
        assertEquals(listOf(lemonPressCell), viewModel.cellsOf(buttons.selectedType).asSnapshot())
        assertEquals(lemonPress.id, buttons.firstDesign)
        assertFalse(buttons.isLoading)

        viewModel.onTypeSelect(null)
        val all = viewModel.state.value
        assertEquals(listOf(tidalGlassCell, lemonPressCell), viewModel.cellsOf(all.selectedType).asSnapshot())
        assertEquals(tidalGlass.id, all.firstDesign)
    }

    @Test
    fun `a tap on the selected type changes nothing`() = runTest {
        val viewModel = viewModelOf(repositoryWithBothTypes())
        viewModel.onTypeSelect(ComponentType.BUTTON)
        val stateBefore = viewModel.state.value

        viewModel.onTypeSelect(ComponentType.BUTTON)

        assertEquals(stateBefore, viewModel.state.value)
    }

    @Test
    fun `a token that a design leaves out has the value of its template`() = runTest {
        val viewModel = viewModelOf(FakeDesignRepository(listOf(tidalGlass)))

        assertFalse("surfaceAlpha" in tidalGlass.recipe.tokens)
        assertEquals(TokenValue.Number(14), viewModel.allCells().single().recipe.tokens["surfaceAlpha"])
    }

    @Test
    fun `a design whose template does not exist has no cell`() = runTest {
        val lostDesign = sampleDesign(3, "Lost Design").withTemplate("deleted_01")
        val viewModel = viewModelOf(FakeDesignRepository(listOf(lostDesign, tidalGlass)))

        assertEquals(listOf(tidalGlassCell), viewModel.allCells())
    }

    @Test
    fun `the cells follow changes in the repository`() = runTest {
        val repository = FakeDesignRepository(listOf(tidalGlass))
        val viewModel = viewModelOf(repository)

        assertEquals(listOf(tidalGlassCell), viewModel.allCells())
        repository.setDesigns(listOf(lemonPress, tidalGlass))

        assertEquals(listOf(lemonPressCell, tidalGlassCell), viewModel.allCells())
        assertEquals(lemonPress.id, viewModel.state.value.firstDesign)
    }

    @Test
    fun `the cell of a saved design is saved`() = runTest {
        val repository = FakeDesignRepository(listOf(tidalGlass.copy(isSaved = true), lemonPress))
        val viewModel = viewModelOf(repository)

        assertEquals(listOf(true, false), viewModel.savedMarks())
    }

    @Test
    fun `a design is saved and its save mark is removed again`() = runTest {
        val viewModel = viewModelOf(FakeDesignRepository(listOf(tidalGlass, lemonPress)))

        viewModel.onSavedChange(lemonPress.id, isSaved = true)
        assertEquals(listOf(false, true), viewModel.savedMarks())

        viewModel.onSavedChange(lemonPress.id, isSaved = false)
        assertEquals(listOf(false, false), viewModel.savedMarks())
    }

    @Test
    fun `when a write fails the cells stay as they are`() = runTest {
        val repository = FakeDesignRepository(listOf(tidalGlass.copy(isSaved = true), lemonPress))
        val viewModel = viewModelOf(repository)
        val cellsBefore = viewModel.allCells()
        repository.failsWrites = true

        viewModel.onSavedChange(tidalGlass.id, isSaved = false)
        viewModel.onSavedChange(lemonPress.id, isSaved = true)

        assertEquals(cellsBefore, viewModel.allCells())
    }

    @Test
    fun `a quick mix adds 20 designs of the selected type after the others`() = runTest {
        val repository = repositoryWithBothTypes()
        val viewModel = viewModelOf(repository)
        viewModel.onTypeSelect(ComponentType.BUTTON)

        viewModel.onQuickMix()
        viewModel.awaitMix(MixState.ADDED)

        val buttons = viewModel.cellsOf(ComponentType.BUTTON).asSnapshot()
        assertEquals(List(20) { ctaButton01.id }, repository.addedPages.single().map { it.template })
        assertEquals(listOf("Lemon Press") + repository.addedPages.single().map { it.title }, buttons.map { it.title })
    }

    @Test
    fun `a second tap while a quick mix works starts nothing`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val repository = repositoryWithBothTypes()
        val viewModel = viewModelOf(repository)
        viewModel.onQuickMix()
        val jobsOfFirstTap = viewModel.runningJobs()

        viewModel.onQuickMix()

        assertEquals(MixState.WORKING, viewModel.state.value.mix)
        assertEquals(jobsOfFirstTap, viewModel.runningJobs())
        viewModel.awaitMix(MixState.ADDED)
        assertEquals(1, repository.addedPages.size)
    }

    @Test
    fun `a quick mix that can't be written fails and the next tap adds the page`() = runTest {
        val repository = repositoryWithBothTypes()
        val viewModel = viewModelOf(repository)
        repository.failsWrites = true

        viewModel.onQuickMix()
        viewModel.awaitMix(MixState.FAILED)
        assertEquals(listOf(tidalGlassCell, lemonPressCell), viewModel.allCells())

        repository.failsWrites = false
        viewModel.onQuickMix()
        viewModel.awaitMix(MixState.ADDED)
        assertEquals(22, viewModel.allCells().size)
    }

    @Test
    fun `a scroll to the end without a tap adds nothing`() = runTest {
        val repository = repositoryWithBothTypes()
        val viewModel = viewModelOf(repository)

        viewModel.cellsOf(type = null).asSnapshot { scrollTo(1) }

        assertEquals(MixState.READY, viewModel.state.value.mix)
        assertEquals(emptyList(), repository.addedPages)
    }

    @Test
    fun `another type clears the result of the last quick mix`() = runTest {
        val repository = repositoryWithBothTypes()
        val viewModel = viewModelOf(repository)

        viewModel.onQuickMix()
        viewModel.awaitMix(MixState.ADDED)
        viewModel.onTypeSelect(ComponentType.BUTTON)
        assertEquals(MixState.READY, viewModel.state.value.mix)

        repository.failsWrites = true
        viewModel.onQuickMix()
        viewModel.awaitMix(MixState.FAILED)
        viewModel.onTypeSelect(ComponentType.CARD)
        assertEquals(MixState.READY, viewModel.state.value.mix)
    }

    @Test
    fun `a quick mix goes on after another type is picked and adds the type of its tap`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val repository = repositoryWithBothTypes()
        val viewModel = viewModelOf(repository)
        viewModel.onTypeSelect(ComponentType.BUTTON)
        viewModel.onQuickMix()

        viewModel.onTypeSelect(ComponentType.CARD)

        assertEquals(MixState.WORKING, viewModel.state.value.mix)
        viewModel.awaitMix(MixState.ADDED)
        assertEquals(setOf(ctaButton01.id), repository.addedPages.single().map { it.template }.toSet())
    }

    private fun viewModelOf(repository: FakeDesignRepository, templates: FakeTemplateRepository = this.templates) =
        FeedViewModel(repository, templates, AddQuickMix(repository, templates))

    private suspend fun FeedViewModel.awaitMix(mix: MixState) = state.first { it.mix == mix }

    private fun FeedViewModel.runningJobs(): Int = viewModelScope.coroutineContext.job.children.count()

    private fun repositoryWithBothTypes() =
        FakeDesignRepository(listOf(tidalGlass, lemonPress), listOf(musicCard03, buttonTemplate))

    private suspend fun FeedViewModel.savedMarks(): List<Boolean> = allCells().map { it.isSaved }

    private suspend fun FeedViewModel.allCells(): List<DesignCell> = cellsOf(type = null).asSnapshot()

    private fun Design.withTemplate(id: String): Design = copy(recipe = recipe.copy(template = id))
}
