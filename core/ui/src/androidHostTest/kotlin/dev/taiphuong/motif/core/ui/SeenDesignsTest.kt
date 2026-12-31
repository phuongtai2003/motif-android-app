package dev.taiphuong.motif.core.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val A_MOMENT = 900L
private const val LONG_ENOUGH = 1_100L
private val BAR = 200.dp

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w800dp-h915dp-mdpi")
class SeenDesignsTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val pages = MutableStateFlow(PagingData.from(List(60) { cardCell(it + 1L, "Design ${it + 1}") }))
    private var gridSize by mutableStateOf(DpSize(412.dp, 915.dp))
    private val seen = mutableListOf<Long>()

    @After
    fun finishFrames() {
        composeRule.mainClock.autoAdvance = true
        composeRule.waitForIdle()
    }

    @Test
    fun `a design counts as seen after it was visible for a second and not before`() {
        show()

        composeRule.mainClock.advanceTimeBy(A_MOMENT)
        assertEquals(emptyList(), seen)
        composeRule.mainClock.advanceTimeBy(LONG_ENOUGH - A_MOMENT)

        assertTrue(seen.containsAll(listOf(1L, 2L)), "$seen")
        assertEquals(seen.distinct(), seen)
    }

    @Test
    fun `a pane of 400 dp counts the same way`() {
        gridSize = DpSize(400.dp, 915.dp)
        show()

        composeRule.mainClock.advanceTimeBy(A_MOMENT)
        assertEquals(emptyList(), seen)
        composeRule.mainClock.advanceTimeBy(LONG_ENOUGH - A_MOMENT)

        assertTrue(seen.containsAll(listOf(1L, 2L)), "$seen")
    }

    @Test
    fun `at the lower edge a design counts from half of its height on`() {
        show()
        changeHeight(BAR + 16.dp + heightOfCell() * 0.4f)
        composeRule.mainClock.advanceTimeBy(LONG_ENOUGH)
        assertEquals(emptyList(), seen)

        changeHeight(BAR + 16.dp + heightOfCell() * 0.6f)
        composeRule.mainClock.advanceTimeBy(LONG_ENOUGH)

        assertEquals(listOf(1L, 2L), seen.sorted())
    }

    @Test
    fun `behind the bar a design does not count when more than half of it is there`() {
        show()
        scrollBy(heightOfCell() * 0.6f + 16.dp)
        composeRule.mainClock.advanceTimeBy(LONG_ENOUGH)

        assertTrue(1L !in seen && 2L !in seen, "$seen")
        assertTrue(seen.containsAll(listOf(3L, 4L)), "$seen")
    }

    @Test
    fun `with less than half of it behind the bar a design counts`() {
        show()
        scrollBy(heightOfCell() * 0.4f + 16.dp)
        composeRule.mainClock.advanceTimeBy(LONG_ENOUGH)

        assertTrue(seen.containsAll(listOf(1L, 2L)), "$seen")
    }

    @Test
    fun `designs that pass in a fast scroll do not count but the ones at its end do`() {
        show()
        listOf(10, 20, 30, 40).forEach { index ->
            composeRule.onNode(hasScrollToIndexAction()).performScrollToIndex(index)
            composeRule.mainClock.advanceTimeBy(200)
        }
        composeRule.mainClock.advanceTimeBy(LONG_ENOUGH)

        assertTrue(seen.isNotEmpty() && seen.all { it > 40 }, "$seen")
        assertTrue(seen.containsAll(listOf(41L, 42L)), "$seen")
    }

    private fun heightOfCell(): Dp = with(composeRule.density) {
        composeRule.onNodeWithContentDescription("Design 1, card").fetchSemanticsNode().size.height.toDp()
    }

    private fun changeHeight(height: Dp) {
        gridSize = gridSize.copy(height = height)
        composeRule.waitForIdle()
        composeRule.mainClock.advanceTimeByFrame()
    }

    private fun scrollBy(distance: Dp) {
        composeRule.onNode(hasScrollToIndexAction()).performTouchInput {
            down(Offset(centerX, height * 0.9f))
            moveBy(Offset(0f, -viewConfiguration.touchSlop))
            moveBy(Offset(0f, -distance.toPx()))
            advanceEventTime(200)
            up()
        }
    }

    private fun show() {
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            MotifTheme(darkTheme = false) {
                Box(Modifier.size(gridSize)) {
                    PagedDesignGrid(
                        cells = pages.collectAsLazyPagingItems(),
                        onDesignClick = {},
                        onSavedChange = { _, _ -> },
                        onAddToCollection = {},
                        onNotForMe = null,
                        contentPadding = PaddingValues(top = BAR),
                        onSeen = { seen += it.value },
                    )
                }
            }
        }
        composeRule.mainClock.advanceTimeByFrame()
    }
}
