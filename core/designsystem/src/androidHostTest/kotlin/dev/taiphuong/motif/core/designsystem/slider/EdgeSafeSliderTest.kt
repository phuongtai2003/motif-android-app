package dev.taiphuong.motif.core.designsystem.slider

import android.graphics.Rect
import android.view.View
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import kotlin.math.roundToInt
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val SLIDER = "slider"
private val ScreenWidth = 412.dp
private val SidePadding = 32.dp
private val SpaceAboveSlider = 100.dp
private val ThumbHeight = 44.dp
private val HalfThumbWidth = 2.dp
private val HalfTouchWidth = 24.dp
private val AlmostHalfTouchHeight = 23.dp
private val FingerBesideSlider = 10.dp
private val MiddleValues = 15..25

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp-xxhdpi")
class EdgeSafeSliderTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val scrollState = ScrollState(initial = 0)
    private val sentValues = mutableListOf<Int>()
    private lateinit var view: View
    private var finishCount = 0

    @Test
    fun `at its lowest value the thumb keeps 48 dp free of the back gesture, also outside the panels`() {
        showSlider(value = 0)

        assertEquals(listOf(areaAround(SidePadding + HalfThumbWidth)), view.systemGestureExclusionRects)
    }

    @Test
    fun `at its highest value the thumb keeps 48 dp free of the back gesture, also outside the panels`() {
        showSlider(value = 40)

        assertEquals(
            listOf(areaAround(ScreenWidth - SidePadding - HalfThumbWidth)),
            view.systemGestureExclusionRects,
        )
    }

    @Test
    fun `a slider that is scrolled out of view keeps nothing free`() {
        showSlider(value = 0)

        scrollBy(SpaceAboveSlider * 2)

        assertEquals(emptyList(), view.systemGestureExclusionRects)
    }

    @Test
    fun `a slider that is half in view keeps only the visible half free`() {
        showSlider(value = 0)

        scrollBy(sliderCenter())

        val area = view.systemGestureExclusionRects.single()
        assertEquals(0, area.top)
        assertEquals((ThumbHeight / 2).toPixels(), area.bottom)
    }

    @Test
    fun `a finger that lands just left of the thumb at its lowest value moves it`() {
        showSlider(value = 0)

        dragToMiddle(from = SidePadding - FingerBesideSlider)

        assertTrue(sentValues.last() in MiddleValues)
    }

    @Test
    fun `a finger that lands just right of the thumb at its highest value moves it`() {
        showSlider(value = 40)

        dragToMiddle(from = ScreenWidth - SidePadding + FingerBesideSlider)

        assertTrue(sentValues.last() in MiddleValues)
    }

    @Test
    fun `a finger that lands almost 24 dp above or below the middle of a slider moves it`() {
        showSlider(value = 0)

        dragToMiddle(from = SidePadding, distanceBelowCenter = -AlmostHalfTouchHeight)
        assertTrue(sentValues.last() in MiddleValues)

        sentValues.clear()
        dragToMiddle(from = SidePadding, distanceBelowCenter = AlmostHalfTouchHeight)
        assertTrue(sentValues.last() in MiddleValues)
    }

    @Test
    fun `the end of a drag is told once, after the last value`() {
        showSlider(value = 0)

        dragToMiddle(from = SidePadding)

        assertEquals(1, finishCount)
    }

    @Test
    fun `a value that a screen reader sets is told as finished too`() {
        showSlider(value = 0)

        composeRule.onNodeWithTag(SLIDER).performSemanticsAction(SemanticsActions.SetProgress) { it(20f) }
        composeRule.waitForIdle()

        assertEquals(listOf(20), sentValues)
        assertEquals(1, finishCount)
    }

    private fun dragToMiddle(from: Dp, distanceBelowCenter: Dp = 0.dp) {
        composeRule.onRoot().performTouchInput {
            val y = (sliderCenter() + distanceBelowCenter).toPx()
            swipe(start = Offset(from.toPx(), y), end = Offset(centerX, y))
        }
        composeRule.waitForIdle()
    }

    private fun showSlider(value: Int) {
        composeRule.setContent {
            view = LocalView.current
            MotifTheme {
                Column(
                    Modifier
                        .padding(horizontal = SidePadding)
                        .height(SpaceAboveSlider * 2)
                        .verticalScroll(scrollState)
                        .padding(top = SpaceAboveSlider, bottom = SpaceAboveSlider * 3),
                ) {
                    EdgeSafeSlider(
                        value = value,
                        range = 0..40,
                        onValueChange = { sentValues += it },
                        modifier = Modifier.testTag(SLIDER),
                        onValueChangeFinished = { finishCount++ },
                    )
                }
            }
        }
        composeRule.waitForIdle()
    }

    private fun scrollBy(distance: Dp) {
        composeRule.runOnIdle { scrollState.dispatchRawDelta(distance.toPixels().toFloat()) }
        composeRule.waitForIdle()
    }

    private fun sliderCenter(): Dp = with(composeRule.density) {
        composeRule.onNodeWithTag(SLIDER).fetchSemanticsNode().boundsInRoot.center.y.toDp()
    }

    private fun areaAround(thumbCenter: Dp): Rect {
        val top = sliderCenter() - ThumbHeight / 2
        return Rect(
            (thumbCenter - HalfTouchWidth).toPixels(),
            top.toPixels(),
            (thumbCenter + HalfTouchWidth).toPixels(),
            (top + ThumbHeight).toPixels(),
        )
    }

    private fun Dp.toPixels(): Int = with(composeRule.density) { toPx().roundToInt() }
}
