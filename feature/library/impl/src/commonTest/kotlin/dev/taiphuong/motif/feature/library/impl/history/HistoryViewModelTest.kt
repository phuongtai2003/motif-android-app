package dev.taiphuong.motif.feature.library.impl.history

import androidx.paging.testing.asSnapshot
import dev.taiphuong.motif.core.testing.fake.FakeCollectionRepository
import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fake.FakeTasteRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.core.testing.fixture.sampleDesign
import dev.taiphuong.motif.domain.taste.usecase.RateDesign
import dev.taiphuong.motif.feature.library.api.AddToCollectionNavKey
import dev.taiphuong.motif.feature.library.api.LibraryNavKey
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModelTest {
    private val templates = FakeTemplateRepository(listOf(musicCard03))
    private val tidalGlass = sampleDesign(1, "Tidal Glass")
    private val slowHarbor = sampleDesign(2, "Slow Harbor")
    private val unseen = sampleDesign(3, "Rising Tide")
    private val repository = FakeDesignRepository(listOf(tidalGlass, slowHarbor, unseen))
    private val viewModel by lazy {
        HistoryViewModel(
            repository,
            templates,
            RateDesign(repository, FakeCollectionRepository(), templates, FakeTasteRepository()),
        )
    }

    @BeforeTest
    fun replaceMainDispatcher() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun resetMainDispatcher() = Dispatchers.resetMain()

    @Test
    fun `the seen designs that left Feed become cells with the last seen first`() = runTest {
        startNewDayAfterTwoVisits()

        assertEquals(listOf(slowHarbor.id, tidalGlass.id), shownCells().map { it.id })
        assertEquals(listOf(slowHarbor.id, tidalGlass.id), viewModel.state.value.ids)
    }

    @Test
    fun `a design can be saved and unsaved and stays in History`() = runTest {
        startNewDayAfterTwoVisits()

        viewModel.onIntent(HistoryIntent.SetSaved(tidalGlass.id, isSaved = true))
        assertEquals(listOf(false, true), shownCells().map { it.isSaved })

        viewModel.onIntent(HistoryIntent.SetSaved(tidalGlass.id, isSaved = false))
        assertEquals(listOf(false, false), shownCells().map { it.isSaved })
    }

    @Test
    fun `a tap on a design asks for its Detail`() = runTest {
        viewModel.onIntent(HistoryIntent.OpenDesign(tidalGlass.id))

        assertEquals(HistoryEffect.ShowDetail(tidalGlass.id), viewModel.effects.first())
    }

    @Test
    fun `Add to collection asks for the sheet of that design`() = runTest {
        viewModel.onIntent(HistoryIntent.AddToCollection(tidalGlass.id))

        assertEquals(HistoryEffect.Navigate(AddToCollectionNavKey(tidalGlass.id)), viewModel.effects.first())
    }

    @Test
    fun `another view is asked for by its key`() = runTest {
        viewModel.onIntent(HistoryIntent.ShowView(LibraryNavKey))

        assertEquals(HistoryEffect.ShowView(LibraryNavKey), viewModel.effects.first())
    }

    private suspend fun startNewDayAfterTwoVisits() {
        repository.markSeen(setOf(tidalGlass.id))
        repository.markSeen(setOf(slowHarbor.id))
        repository.startNewDay(emptyList())
    }

    private suspend fun shownCells() = viewModel.state.value.cells.asSnapshot()
}
