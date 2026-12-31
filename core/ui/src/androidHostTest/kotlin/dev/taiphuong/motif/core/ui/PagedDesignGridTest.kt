package dev.taiphuong.motif.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasStateDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingSource
import androidx.paging.PagingState
import androidx.paging.cachedIn
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.testing.asPagingSourceFactory
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.model.DesignId
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.yield
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val HEADER_TEXT = "Views"
private const val FOOTER = "Quick mix"
private const val MILLIS_UNTIL_LOADED = 200L
private const val FRAMES_OF_A_FADE = 20
private const val FRAMES_OF_A_SLIDE = 60

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w800dp-h915dp-xhdpi")
class PagedDesignGridTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val portrait = DpSize(412.dp, 915.dp)
    private val landscape = DpSize(800.dp, 412.dp)
    private val unfolded = DpSize(800.dp, 915.dp)
    private var gridSize by mutableStateOf(portrait)

    private val scope = CoroutineScope(Dispatchers.Main)
    private val feed = MutableStateFlow(cellsOf(1..200))
    private val feedPaging = PagingConfig(
        pageSize = 20,
        prefetchDistance = 10,
        enablePlaceholders = true,
        initialLoadSize = 40,
        maxSize = 120,
        jumpThreshold = 60,
    )
    private val sources = feed.asPagingSourceFactory(scope)
    private val mayRead = MutableStateFlow(true)
    private var pages = newPages()
    private var timesFooterWasShown = 0
    private var timesNearEnd = 0
    private var waitsForTheEnd by mutableStateOf(true)
    private val designsNotForMe = mutableListOf<DesignId>()
    private var designToShow by mutableStateOf<DesignId?>(null)
    private var idsOfList by mutableStateOf((1L..200).map(::DesignId))
    private var isGridAway by mutableStateOf(false)

    @After
    fun stopReading() = scope.cancel()

    @Test
    fun `design 151 of 200 is at the same place again after a turn and a turn back`() {
        composeRule.setContent { Grid() }
        val placeBeforeTurn = scrollToDesign151()

        changeSize(landscape)
        assertDesign151IsInTheTopRow()
        changeSize(portrait)

        assertEquals(placeBeforeTurn, boundsOf(cell(151)))
    }

    @Test
    fun `design 151 of 200 stays in the top row when a fold gives the grid 4 columns`() {
        composeRule.setContent { Grid() }
        scrollToDesign151()

        changeSize(unfolded)

        assertDesign151IsInTheTopRow()
    }

    @Test
    fun `design 151 of 200 is at the same place when the screen is made again`() {
        val restoration = StateRestorationTester(composeRule)
        restoration.setContent { Grid() }
        val placeBefore = scrollToDesign151()

        restoration.emulateSavedInstanceStateRestore()

        assertEquals(placeBefore, boundsOf(cell(151)))
    }

    @Test
    fun `design 151 of 200 is at the same place after a turn in which the screen is made again and a turn back`() {
        val restoration = StateRestorationTester(composeRule)
        restoration.setContent { Grid() }
        val placeBeforeTurn = scrollToDesign151()

        gridSize = landscape
        restoration.emulateSavedInstanceStateRestore()
        assertDesign151IsInTheTopRow()
        gridSize = portrait
        restoration.emulateSavedInstanceStateRestore()

        assertEquals(placeBeforeTurn, boundsOf(cell(151)))
    }

    @Test
    fun `design 151 of 200 is at the same place after it was saved`() {
        composeRule.setContent { Grid() }
        val placeBeforeSave = scrollToDesign151()

        feed.update { cells -> cells.map { if (it.id.value == 151L) it.copy(isSaved = true) else it } }
        composeRule.waitForIdle()

        composeRule.onAllNodes(hasStateDescription("Saved")).assertCountEquals(1)
        assertEquals(placeBeforeSave, boundsOf(cell(151)))
    }

    @Test
    fun `the designs at the end stay at their place when 20 more come in after them`() {
        composeRule.setContent { Grid() }
        grid().performScrollToIndex(200)
        val placeBefore = boundsOf(cell(200))

        feed.update { it + cellsOf(201..220) }
        composeRule.waitForIdle()

        assertEquals(placeBefore, boundsOf(cell(200)))
        cell(201).assertIsDisplayed()
        composeRule.onNodeWithText(FOOTER).assertDoesNotExist()
    }

    @Test
    fun `no design on screen moves when single designs come in at the end`() {
        composeRule.setContent { Grid() }
        composeRule.onNode(hasScrollToIndexAction()).performScrollToIndex(200)
        composeRule.waitForIdle()
        val placesBefore = placesOfVisibleDesigns()

        (201..203).forEach { number ->
            feed.update { it + cellsOf(number..number) }
            composeRule.waitForIdle()

            assertEquals(placesBefore, placesOfVisibleDesigns().filterKeys { it in placesBefore })
        }
        cell(201).assertIsDisplayed()
    }

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun `the designs are there at once after a save while the grid was away`() {
        var isAway by mutableStateOf(false)
        composeRule.setContent {
            val savedStates = rememberSaveableStateHolder()
            Box(Modifier.size(portrait)) {
                if (!isAway) savedStates.SaveableStateProvider("grid") { Grid() }
            }
        }
        val cardColor = colorOfFirstCard()
        isAway = true
        composeRule.waitForIdle()
        feed.update { cells -> cells.map { if (it.id.value == 1L) it.copy(isSaved = true) else it } }
        composeRule.waitForIdle()

        composeRule.mainClock.autoAdvance = false
        isAway = false
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.waitForIdle()

        assertEquals(setOf(cardColor), colorsOfFirstCardInNextFrames())
    }

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun `an empty cell becomes a design without a fade`() {
        composeRule.setContent { Grid() }
        composeRule.waitForIdle()
        mayRead.value = false
        grid().performScrollToIndex(100)
        composeRule.onAllNodes(hasContentDescription(", card", substring = true)).assertCountEquals(0)
        val cardColor = colorOfFirstCard()

        composeRule.mainClock.autoAdvance = false
        mayRead.value = true

        assertEquals(setOf(cardColor), colorsOfFirstCardInNextFrames())
        cell(101).assertIsDisplayed()
    }

    @Test
    fun `Not for me is the third entry of an unsaved design, also for a screen reader`() {
        composeRule.setContent { Grid() }

        assertEquals(listOf("Save", "Add to collection", "Not for me"), actionsOf(1).map { it.label })
        cell(1).performTouchInput { longClick() }
        val tops = listOf("Save", "Add to collection", "Not for me")
            .map { boundsOf(composeRule.onNodeWithText(it)).top }
        assertEquals(tops.sorted(), tops)
        composeRule.onNodeWithText("Not for me").performClick()
        composeRule.onNodeWithText("Not for me").assertDoesNotExist()
        composeRule.runOnIdle { actionsOf(2).last().action() }

        assertEquals(listOf(DesignId(1), DesignId(2)), designsNotForMe)
    }

    @Test
    fun `a saved design has no entry Not for me`() {
        feed.value = listOf(cardCell(1, "Design 1", isSaved = true))
        composeRule.setContent { Grid() }

        assertEquals(listOf("Remove from saved", "Add to collection"), actionsOf(1).map { it.label })
        cell(1).performTouchInput { longClick() }

        composeRule.onNodeWithText("Remove from saved").assertIsDisplayed()
        composeRule.onNodeWithText("Not for me").assertDoesNotExist()
    }

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun `a design that goes fades out`() {
        feed.value = cellsOf(1..3)
        composeRule.setContent { Box(Modifier.background(Color.Black)) { Grid() } }
        val place = boundsOf(cell(3))
        val insideOfCard = Offset(place.center.x, place.bottom - 6.dp.inPixels())
        val cardColor = colorAt(insideOfCard)

        composeRule.mainClock.autoAdvance = false
        feed.value = cellsOf(1..2)
        val redOfFrames = colorsInNextFrames(insideOfCard).map { it.red }

        assertEquals(redOfFrames.sortedDescending(), redOfFrames)
        assertTrue(redOfFrames.count { it > 0f && it < cardColor.red } >= 3, "$redOfFrames")
        assertEquals(0f, redOfFrames.last())
    }

    @Test
    fun `the others slide into the gap, and a design that comes back is at its place`() {
        feed.value = cellsOf(1..6)
        composeRule.setContent { Grid() }
        val placesBefore = (1..6).map { boundsOf(cell(it)) }

        composeRule.mainClock.autoAdvance = false
        feed.value = cellsOf(2..6)
        val leftOfSecond = List(FRAMES_OF_A_SLIDE) {
            composeRule.mainClock.advanceTimeByFrame()
            composeRule.waitForIdle()
            boundsOf(cell(2)).left
        }
        composeRule.mainClock.autoAdvance = true
        composeRule.waitForIdle()

        assertTrue(leftOfSecond.any { it > placesBefore[0].left && it < placesBefore[1].left }, "$leftOfSecond")
        assertEquals(placesBefore.dropLast(1), (2..6).map { boundsOf(cell(it)) })

        feed.value = cellsOf(1..6)
        composeRule.waitForIdle()

        assertEquals(placesBefore, (1..6).map { boundsOf(cell(it)) })
    }

    @Test
    fun `design 151 of 200 is at the same place after it was hidden and came back`() {
        composeRule.setContent { Grid() }
        val placeBefore = scrollToDesign151()

        feed.update { cells -> cells.filter { it.id.value != 151L } }
        composeRule.waitForIdle()
        cell(151).assertDoesNotExist()
        assertEquals(placeBefore, boundsOf(cell(152)))
        feed.value = cellsOf(1..200)
        composeRule.waitForIdle()

        assertEquals(placeBefore, boundsOf(cell(151)))
    }

    @Test
    fun `a saved place at design 151 shows the last designs when only 20 are left`() {
        val restoration = StateRestorationTester(composeRule)
        restoration.setContent { Grid() }
        scrollToDesign151()

        feed.value = cellsOf(1..20)
        pages = newPages()
        restoration.emulateSavedInstanceStateRestore()

        cell(20).assertIsDisplayed()
        cell(1).assertDoesNotExist()
    }

    @Test
    fun `the grid shows design 151 when it comes back, and a turn and a turn back keep it`() {
        composeRule.setContent { GridThatGoesAway() }

        comeBackWith(151)
        assertDesign151IsWhereTheFirstRowStarts()
        val placeBeforeTurn = boundsOf(cell(151))
        changeSize(landscape)
        assertDesign151IsWhereTheFirstRowStarts()
        changeSize(portrait)

        assertEquals(placeBeforeTurn, boundsOf(cell(151)))
    }

    @Test
    fun `the grid shows design 151 below its header and when the list has designs that cannot be read`() {
        idsOfList = listOf(1_001L, 1_002L, 1_003L).map(::DesignId) + idsOfList
        composeRule.setContent { GridThatGoesAway(header = { Text(HEADER_TEXT, Modifier.fillMaxWidth()) }) }

        comeBackWith(151)

        assertDesign151IsWhereTheFirstRowStarts()
    }

    @Test
    fun `the grid stays at its place when the design to show is visible already`() {
        composeRule.setContent { GridThatGoesAway() }
        val placeBefore = scrollToDesign151()

        comeBackWith(153)

        assertEquals(placeBefore, boundsOf(cell(151)))
    }

    @Test
    fun `the grid stays at its place when the design to show is not in its list`() {
        composeRule.setContent { GridThatGoesAway() }
        val placeBefore = scrollToDesign151()

        comeBackWith(999)

        assertEquals(placeBefore, boundsOf(cell(151)))
    }

    @Test
    fun `the grid stays where the user scrolled when the screen is made again after it showed a design`() {
        val restoration = StateRestorationTester(composeRule)
        restoration.setContent { Grid() }
        designToShow = DesignId(20)
        cell(20).assertIsDisplayed()
        val placeBefore = scrollToDesign151()

        restoration.emulateSavedInstanceStateRestore()

        assertEquals(placeBefore, boundsOf(cell(151)))
    }

    @Test
    fun `a tap on a design that is half visible does not move the grid`() {
        composeRule.setContent { Grid() }
        val halfVisible = (1..200).first { boundsOf(cell(it)).height < boundsOf(cell(1)).height }
        val placesBefore = placesOfVisibleDesigns()

        cell(halfVisible).performClick()
        designToShow = DesignId(halfVisible.toLong())

        composeRule.waitForIdle()
        assertEquals(placesBefore, placesOfVisibleDesigns())
    }

    @Test
    fun `the footer is the last row over all columns`() {
        composeRule.setContent { Grid() }

        grid().performScrollToIndex(200)

        val footer = boundsOf(composeRule.onNodeWithText(FOOTER))
        assertEquals(boundsOf(cell(199)).left, footer.left)
        assertEquals(boundsOf(cell(200)).right, footer.right)
        assertEquals(boundsOf(cell(200)).bottom + 12.dp.inPixels(), footer.top)
    }

    @Test
    fun `the header is the first row over all columns, and design 151 stays at its place below it`() {
        val restoration = StateRestorationTester(composeRule)
        restoration.setContent { Grid(header = { Text(HEADER_TEXT, Modifier.fillMaxWidth()) }) }
        val header = boundsOf(composeRule.onNodeWithText(HEADER_TEXT))
        assertEquals(boundsOf(cell(1)).left, header.left)
        assertEquals(boundsOf(cell(2)).right, header.right)
        assertEquals(boundsOf(cell(1)).top, header.bottom + 12.dp.inPixels())
        val placeBefore = scrollToDesign151(itemsBeforeCells = 1)

        restoration.emulateSavedInstanceStateRestore()

        assertEquals(placeBefore, boundsOf(cell(151)))
    }

    @Test
    fun `there is no footer while the first pages load, also when it may stand without cells`() {
        mayRead.value = false
        composeRule.setContent { Grid(footerWithoutCells = true) }
        composeRule.onNodeWithText(FOOTER).assertDoesNotExist()

        mayRead.value = true

        cell(1).assertIsDisplayed()
        assertEquals(0, timesFooterWasShown)
    }

    @Test
    fun `a footer without cells stays while the pages are read again, and the new cells start at the top`() {
        feed.value = emptyList()
        composeRule.setContent { Grid(footerWithoutCells = true) }
        composeRule.onNodeWithText(FOOTER).assertIsDisplayed()

        mayRead.value = false
        feed.value = cellsOf(1..20)
        composeRule.onNodeWithText(FOOTER).assertIsDisplayed()
        mayRead.value = true

        cell(1).assertIsDisplayed()
        composeRule.onNodeWithText(FOOTER).assertDoesNotExist()
    }

    @Test
    fun `without cells there is no footer unless it may stand without them`() {
        feed.value = emptyList()
        composeRule.setContent { Grid() }

        composeRule.onNodeWithText(FOOTER).assertDoesNotExist()
        assertEquals(0, timesFooterWasShown)
    }

    @Test
    fun `the end is near once as soon as only 9 designs are left below the screen`() {
        feed.value = cellsOf(1..20)
        idsOfList = (1L..20).map(::DesignId)
        composeRule.setContent { Grid() }
        composeRule.waitForIdle()
        assertEquals(0, timesNearEnd)

        scrollUntilLastVisibleIs(10)
        assertEquals(0, timesNearEnd)
        feed.value = cellsOf(1..19)
        idsOfList = (1L..19).map(::DesignId)
        composeRule.waitForIdle()
        assertEquals(1, timesNearEnd)
        grid().performScrollToIndex(19)
        composeRule.waitForIdle()

        assertEquals(1, timesNearEnd)
    }

    @Test
    fun `the end is near again when somebody waits for it again and not before`() {
        feed.value = cellsOf(1..20)
        idsOfList = (1L..20).map(::DesignId)
        composeRule.setContent { Grid() }
        grid().performScrollToIndex(20)
        composeRule.waitForIdle()

        waitsForTheEnd = false
        composeRule.waitForIdle()
        assertEquals(1, timesNearEnd)
        waitsForTheEnd = true
        composeRule.waitForIdle()
        assertEquals(2, timesNearEnd)

        waitsForTheEnd = false
        feed.update { it + cellsOf(21..40) }
        idsOfList = (1L..40).map(::DesignId)
        composeRule.waitForIdle()
        waitsForTheEnd = true
        composeRule.waitForIdle()
        assertEquals(2, timesNearEnd)
    }

    @Test
    fun `an empty grid is never near its end, but a footer without cells is`() {
        feed.value = emptyList()
        idsOfList = listOf(DesignId(1))
        var footerWithoutCells by mutableStateOf(false)
        composeRule.setContent { Grid(footerWithoutCells) }
        composeRule.waitForIdle()
        assertEquals(0, timesNearEnd)

        footerWithoutCells = true
        composeRule.waitForIdle()

        assertEquals(1, timesNearEnd)
    }

    @Test
    fun `an empty cell has the size of a design and nothing for a finger or a screen reader`() {
        composeRule.setContent {
            MotifTheme(darkTheme = false) {
                Row {
                    Box(Modifier.width(184.dp).testTag("empty")) { EmptyGridCell() }
                    Box(Modifier.width(184.dp).testTag("design")) {
                        DesignGridCell(cardCell(1, "Tidal Glass"), isSelected = false, {}, {}, {}, null)
                    }
                }
            }
        }

        val isReadOrTapped = hasClickAction() or hasText("", substring = true) or
            hasContentDescription("", substring = true)
        composeRule.onAllNodes(isReadOrTapped and hasAnyAncestor(hasTestTag("empty"))).assertCountEquals(0)
        val sizes = listOf("empty", "design").map { boundsOf(composeRule.onNodeWithTag(it)).size }
        assertEquals(sizes[1], sizes[0])
    }

    @Composable
    private fun Grid(
        footerWithoutCells: Boolean = false,
        header: (@Composable () -> Unit)? = null,
    ) = MotifTheme(darkTheme = false) {
        Box(Modifier.size(gridSize)) {
            PagedDesignGrid(
                cells = pages.collectAsLazyPagingItems(),
                onDesignClick = {},
                onSavedChange = { _, _ -> },
                onAddToCollection = {},
                onNotForMe = designsNotForMe::add,
                header = header,
                footer = {
                    SideEffect { timesFooterWasShown++ }
                    Text(FOOTER, Modifier.fillMaxWidth())
                },
                footerWithoutCells = footerWithoutCells,
                designToShow = designToShow,
                ids = idsOfList,
                onNearEnd = if (waitsForTheEnd) ({ timesNearEnd++ }) else null,
            )
        }
    }

    @Composable
    private fun GridThatGoesAway(header: (@Composable () -> Unit)? = null) {
        val savedStates = rememberSaveableStateHolder()
        Box(Modifier.size(gridSize)) {
            if (!isGridAway) savedStates.SaveableStateProvider("grid") { Grid(header = header) }
        }
    }

    private fun comeBackWith(design: Long) {
        isGridAway = true
        composeRule.waitForIdle()
        designToShow = DesignId(design)
        isGridAway = false
        composeRule.waitForIdle()
        composeRule.mainClock.advanceTimeBy(MILLIS_UNTIL_LOADED)
        composeRule.waitForIdle()
    }

    private fun newPages() = Pager(feedPaging) { SuspendingPages(sources(), mayRead) }.flow.cachedIn(scope)

    private fun cellsOf(numbers: IntRange) = numbers.map { cardCell(it.toLong(), "Design $it") }

    private fun scrollToDesign151(itemsBeforeCells: Int = 0): Rect {
        grid().performScrollToIndex(148 + itemsBeforeCells)
        val rowHeight = boundsOf(cell(151)).top - boundsOf(cell(149)).top
        composeRule.onRoot().performTouchInput {
            val start = Offset(200.dp.toPx(), height * 0.9f)
            swipe(start, start.copy(y = start.y - rowHeight - viewConfiguration.touchSlop), durationMillis = 2_000)
        }
        assertDesign151IsInTheTopRow()
        return boundsOf(cell(151))
    }

    private fun scrollUntilLastVisibleIs(number: Int) {
        val bottomOfGrid = boundsOf(grid()).bottom
        while (!isLastVisible(number, bottomOfGrid)) {
            composeRule.onRoot().performTouchInput {
                val start = Offset(200.dp.toPx(), height * 0.9f)
                swipe(
                    start,
                    start.copy(y = start.y - viewConfiguration.touchSlop - 20.dp.toPx()),
                    durationMillis = 2_000,
                )
            }
            composeRule.waitForIdle()
        }
    }

    private fun isLastVisible(number: Int, bottomOfGrid: Float): Boolean {
        val visible = placesOfVisibleDesigns().filterValues { it.top < bottomOfGrid }.keys.map { it.single() }
        return "Design $number, card" in visible && "Design ${number + 1}, card" !in visible
    }

    private fun changeSize(size: DpSize) {
        gridSize = size
        composeRule.waitForIdle()
    }

    private fun assertDesign151IsInTheTopRow() {
        cell(151).assertIsDisplayed()
        val visibleCells = composeRule.onAllNodes(hasContentDescription(", card", substring = true))
            .fetchSemanticsNodes()
            .map { it.boundsInRoot }
            .filter { it.height > 0 }
        assertEquals(visibleCells.minOf { it.top }, boundsOf(cell(151)).top)
    }

    private fun assertDesign151IsWhereTheFirstRowStarts() {
        cell(151).assertIsDisplayed()
        assertEquals(16.dp.inPixels(), boundsOf(cell(151)).top)
    }

    private fun placesOfVisibleDesigns(): Map<List<String>, Rect> =
        composeRule.onAllNodes(hasContentDescription(", card", substring = true)).fetchSemanticsNodes()
            .filter { it.boundsInRoot.height > 0 }
            .associate { it.config[SemanticsProperties.ContentDescription] to it.boundsInRoot }

    private fun grid() = composeRule.onNode(hasScrollToIndexAction())

    private fun cell(number: Int) = composeRule.onNodeWithContentDescription("Design $number, card")

    private fun boundsOf(node: SemanticsNodeInteraction): Rect = node.fetchSemanticsNode().boundsInRoot

    private fun colorsOfFirstCardInNextFrames(): Set<Color> = List(FRAMES_OF_A_FADE) {
        composeRule.mainClock.advanceTimeByFrame()
        colorOfFirstCard()
    }.toSet()

    private fun colorsInNextFrames(place: Offset): List<Color> = List(FRAMES_OF_A_SLIDE) {
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.waitForIdle()
        colorAt(place)
    }

    private fun colorAt(place: Offset): Color =
        composeRule.onRoot().captureToImage().toPixelMap()[place.x.toInt(), place.y.toInt()]

    private fun actionsOf(number: Int): List<CustomAccessibilityAction> =
        cell(number).fetchSemanticsNode().config[SemanticsActions.CustomActions]

    private fun colorOfFirstCard(): Color {
        val insideOfCard = 22.dp.inPixels().toInt()
        return composeRule.onRoot().captureToImage().toPixelMap()[insideOfCard + 20, insideOfCard]
    }

    private fun Dp.inPixels(): Float = with(composeRule.density) { toPx() }
}

private class SuspendingPages(
    private val pages: PagingSource<Int, DesignCell>,
    private val mayRead: Flow<Boolean>,
) : PagingSource<Int, DesignCell>() {
    override val jumpingSupported: Boolean get() = pages.jumpingSupported

    init {
        pages.registerInvalidatedCallback(::invalidate)
    }

    override fun getRefreshKey(state: PagingState<Int, DesignCell>): Int? = pages.getRefreshKey(state)

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, DesignCell> {
        yield()
        mayRead.first { it }
        return pages.load(params)
    }
}
