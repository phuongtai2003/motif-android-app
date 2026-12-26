package dev.taiphuong.motif.feature.library.impl

import dev.taiphuong.motif.core.testing.FakeDesignRepository
import dev.taiphuong.motif.core.testing.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.MainDispatcherRule
import dev.taiphuong.motif.core.testing.musicCard03
import dev.taiphuong.motif.core.testing.sampleDesign
import dev.taiphuong.motif.core.ui.toCells
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

class LibraryViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val templates = FakeTemplateRepository(listOf(musicCard03))
    private val tidalGlass = sampleDesign(1, "Tidal Glass")
    private val slowHarbor = sampleDesign(2, "Slow Harbor")
    private val risingTide = sampleDesign(3, "Rising Tide")
    private val repository = FakeDesignRepository(listOf(tidalGlass, slowHarbor, risingTide))

    @Test
    fun `the saved designs become cells, the last saved first`() = runTest {
        repository.save(tidalGlass.id)
        repository.save(risingTide.id)

        val viewModel = LibraryViewModel(repository, templates)

        val savedDesigns = listOf(risingTide.copy(isSaved = true), tidalGlass.copy(isSaved = true))
        assertEquals(savedDesigns.toCells(mapOf(musicCard03.id to musicCard03)), viewModel.state.value.cells)
        assertFalse(viewModel.state.value.isLoading)
    }

    @Test
    fun `without a saved design there is no cell and nothing loads`() = runTest {
        val viewModel = LibraryViewModel(repository, templates)

        assertEquals(LibraryUiState(cells = emptyList(), isLoading = false), viewModel.state.value)
    }

    @Test
    fun `a design that is no longer saved leaves the list`() = runTest {
        repository.save(tidalGlass.id)
        repository.save(risingTide.id)
        val viewModel = LibraryViewModel(repository, templates)

        viewModel.onSavedChange(risingTide.id, isSaved = false)

        assertEquals(listOf(tidalGlass.id), viewModel.state.value.cells.map { it.id })
    }

    @Test
    fun `when a save mark can't be removed the list stays as it is`() = runTest {
        repository.save(tidalGlass.id)
        val viewModel = LibraryViewModel(repository, templates)
        val stateBefore = viewModel.state.value
        repository.failsWrites = true

        viewModel.onSavedChange(tidalGlass.id, isSaved = false)

        assertEquals(listOf(tidalGlass.id), stateBefore.cells.map { it.id })
        assertEquals(stateBefore, viewModel.state.value)
    }
}
