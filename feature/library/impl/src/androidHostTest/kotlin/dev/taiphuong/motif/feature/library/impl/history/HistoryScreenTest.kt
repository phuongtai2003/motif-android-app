package dev.taiphuong.motif.feature.library.impl.history

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingSource
import androidx.paging.PagingState
import androidx.paging.cachedIn
import androidx.paging.compose.collectAsLazyPagingItems
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.navigation.LocalShowsTwoPanes
import dev.taiphuong.motif.core.testing.fake.FakeCollectionRepository
import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fake.FakeTasteRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.core.testing.fixture.sampleDesign
import dev.taiphuong.motif.core.ui.DesignCell
import dev.taiphuong.motif.domain.taste.usecase.RateDesign
import dev.taiphuong.motif.feature.library.api.CollectionListNavKey
import dev.taiphuong.motif.feature.library.api.LibraryNavKey
import dev.taiphuong.motif.feature.library.impl.savedCells
import kotlin.test.assertEquals
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val EMPTY_TITLE = "No history yet."
private const val EMPTY_HINT =
    "Designs you have seen in Feed come here the next day and stay until they are 30 days old."
private const val FAILED = "Couldn't load your history."
private const val TRY_AGAIN = "Try again"
private const val READ_TIMEOUT_MILLIS = 5_000L

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp-xhdpi")
class HistoryScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val twoCells = savedCells("Tidal Glass", "Slow Harbor").map { it.copy(isSaved = false) }
    private val intents = mutableListOf<HistoryIntent>()
    private val scope = CoroutineScope(Dispatchers.Main)

    @After
    fun finishFramesAndReading() {
        composeRule.waitForIdle()
        scope.cancel()
    }

    @Test
    fun `the seen designs open, are saved and added to a collection, and can't be hidden`() {
        show { page(twoCells) }
        waitForViewSwitch()

        design("Slow Harbor").performClick()
        val actions = design("Slow Harbor").fetchSemanticsNode().config[SemanticsActions.CustomActions]
        design("Slow Harbor").performTouchInput { longClick() }
        composeRule.onNodeWithText("Not for me").assertDoesNotExist()
        composeRule.onNodeWithText("Save").performClick()
        design("Slow Harbor").performTouchInput { longClick() }
        composeRule.onNodeWithText("Add to collection").performClick()

        assertEquals(listOf("Save", "Add to collection"), actions.map { it.label })
        assertEquals(
            listOf(
                HistoryIntent.OpenDesign(DesignId(2)),
                HistoryIntent.SetSaved(DesignId(2), isSaved = true),
                HistoryIntent.AddToCollection(DesignId(2)),
            ),
            intents,
        )
    }

    @Test
    fun `while loading only the title shows`() {
        val neverRead = CompletableDeferred<Unit>()
        show {
            neverRead.await()
            page(emptyList())
        }

        composeRule.onNodeWithText("Library").assertIsDisplayed()
        listOf("History", EMPTY_TITLE, FAILED).forEach { composeRule.onNodeWithText(it).assertDoesNotExist() }
    }

    @Test
    fun `without a seen design History says so and how it fills, below the view switch`() {
        show { page(emptyList()) }
        waitForViewSwitch()

        composeRule.onNodeWithText(EMPTY_TITLE).assertIsDisplayed()
        composeRule.onNodeWithText(EMPTY_HINT).assertIsDisplayed()
        composeRule.onNodeWithText(TRY_AGAIN).assertDoesNotExist()
        assertSwitchShowsHistory()
    }

    @Test
    fun `an empty History keeps its text while it is read again`() {
        val neverRead = CompletableDeferred<Unit>()
        val sources = mutableListOf<HistoryPages>()
        show(sources) {
            if (sources.size > 1) neverRead.await()
            page(emptyList())
        }
        waitForViewSwitch()

        composeRule.runOnIdle { sources.single().invalidate() }
        composeRule.waitForIdle()
        assertEquals(2, sources.size)

        composeRule.onNodeWithText(EMPTY_TITLE).assertIsDisplayed()
    }

    @Test
    fun `a History that can't be read is read again by Try again`() {
        var reads = 0
        show { if (++reads == 1) PagingSource.LoadResult.Error(IllegalStateException()) else page(twoCells) }
        waitForViewSwitch()

        composeRule.onNodeWithText(FAILED).assertIsDisplayed()
        composeRule.onNodeWithText("History").assertIsSelected()
        composeRule.onNodeWithText(TRY_AGAIN).performClick()

        design("Tidal Glass").assertIsDisplayed()
        composeRule.onNodeWithText(FAILED).assertDoesNotExist()
        assertEquals(2, reads)
    }

    @Test
    fun `a History whose next page can't be read says so, and Try again brings the designs back`() {
        val lastCell = savedCells("Tidal Glass", "Slow Harbor", "Amber Static").last()
        var reads = 0
        show {
            when (++reads) {
                1 -> page(twoCells, nextKey = 1)
                2 -> PagingSource.LoadResult.Error(IllegalStateException())
                else -> page(listOf(lastCell))
            }
        }
        waitForViewSwitch()

        composeRule.onNodeWithText(FAILED).assertIsDisplayed()
        composeRule.onNodeWithText("History").assertIsSelected()
        composeRule.onNodeWithText(TRY_AGAIN).performClick()

        listOf("Tidal Glass", "Slow Harbor", "Amber Static").forEach { design(it).assertIsDisplayed() }
        composeRule.onNodeWithText(FAILED).assertDoesNotExist()
        assertEquals(3, reads)
    }

    @Test
    fun `History is the selected view, and a tap on another button asks for that view`() {
        show { page(twoCells) }
        waitForViewSwitch()

        assertSwitchShowsHistory()
    }

    @Test
    fun `with two panes the last seen design opens by itself`() {
        assertEquals(listOf(DesignId(2)), designsOpenedByThemselves(showsTwoPanes = true))
    }

    @Test
    fun `with one pane no design opens by itself`() {
        assertEquals(emptyList(), designsOpenedByThemselves(showsTwoPanes = false))
    }

    private fun designsOpenedByThemselves(showsTwoPanes: Boolean): List<DesignId> {
        val designs = listOf(sampleDesign(1, "Tidal Glass"), sampleDesign(2, "Slow Harbor"))
        val repository = FakeDesignRepository(designs)
        runBlocking {
            repository.markSeen(designs.map { it.id }.toSet())
            repository.startNewDay(emptyList())
        }
        val templates = FakeTemplateRepository(listOf(musicCard03))
        val rateDesign = RateDesign(repository, FakeCollectionRepository(), templates, FakeTasteRepository())
        val viewModel = HistoryViewModel(repository, templates, rateDesign)
        val openedDesigns = mutableListOf<DesignId>()
        composeRule.setContent {
            CompositionLocalProvider(LocalShowsTwoPanes provides showsTwoPanes) {
                MotifTheme(darkTheme = false) {
                    HistoryScreen(
                        viewModel = viewModel,
                        openDesign = null,
                        designToShow = null,
                        isOnTop = true,
                        onShowDetail = openedDesigns::add,
                        onNavigate = {},
                        onShowView = {},
                    )
                }
            }
        }
        waitForViewSwitch()
        design("Slow Harbor").assertIsDisplayed()
        return openedDesigns
    }

    private fun assertSwitchShowsHistory() {
        composeRule.onNodeWithText("History").assertIsSelected().performClick()
        assertEquals(emptyList<HistoryIntent>(), intents)
        composeRule.onNodeWithText("Saved").assertIsNotSelected().performClick()
        composeRule.onNodeWithText("Collections").assertIsNotSelected().performClick()
        assertEquals(
            listOf<HistoryIntent>(
                HistoryIntent.ShowView(LibraryNavKey),
                HistoryIntent.ShowView(CollectionListNavKey),
            ),
            intents,
        )
    }

    private fun waitForViewSwitch() = composeRule.waitUntil(READ_TIMEOUT_MILLIS) {
        composeRule.onAllNodesWithText("History").fetchSemanticsNodes().isNotEmpty()
    }

    private fun design(title: String) = composeRule.onNodeWithContentDescription("$title, card")

    private fun page(cells: List<DesignCell>, nextKey: Int? = null) =
        PagingSource.LoadResult.Page<Int, DesignCell>(cells, prevKey = null, nextKey = nextKey)

    private fun show(
        sources: MutableList<HistoryPages> = mutableListOf(),
        read: suspend () -> PagingSource.LoadResult<Int, DesignCell>,
    ) {
        val pages = Pager(PagingConfig(pageSize = 20)) { HistoryPages(read).also(sources::add) }.flow.cachedIn(scope)
        composeRule.setContent {
            MotifTheme(darkTheme = false) {
                HistoryContent(pages.collectAsLazyPagingItems(), selectedDesign = null, onIntent = intents::add)
            }
        }
    }
}

private class HistoryPages(private val read: suspend () -> LoadResult<Int, DesignCell>) :
    PagingSource<Int, DesignCell>() {
    override fun getRefreshKey(state: PagingState<Int, DesignCell>): Int? = null

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, DesignCell> = read()
}
