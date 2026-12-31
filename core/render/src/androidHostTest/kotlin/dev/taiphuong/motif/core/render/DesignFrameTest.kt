package dev.taiphuong.motif.core.render

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.render.templates.musicCard03PreviewRecipe
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w412dp-h915dp-xxhdpi")
class DesignFrameTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `a design is scaled by the side that has the least room`() {
        assertEquals(350f / 740f, fitScale(328f, 350f, 360f, 740f))
        assertEquals(328f / 1280f, fitScale(328f, 350f, 1280f, 800f))
    }

    @Test
    fun `a design is never drawn larger than its real size`() {
        assertEquals(1f, fitScale(1000f, 1000f, 360f, 740f))
    }

    @Test
    fun `a design with a larger limit grows up to it`() {
        assertEquals(412f / 360f, fitScale(412f, 1000f, 360f, 450f, largestScale = 1.5f))
        assertEquals(1.5f, fitScale(1000f, 1000f, 360f, 450f, largestScale = 1.5f))
    }

    @Test
    fun `a design in a box of half its size is drawn at half its size and still reacts to touch`() {
        setContentAtHalfSize()

        val box = composeRule.onNodeWithTag("box").fetchSemanticsNode().boundsInRoot
        val play = composeRule.onNodeWithContentDescription("Play").fetchSemanticsNode().boundsInRoot
        val halfOfPlayButton = with(composeRule.density) { 28.dp.toPx() }
        assertTrue(play.left >= box.left && play.right <= box.right, "$play is not inside $box")
        assertTrue(play.top >= box.top && play.bottom <= box.bottom, "$play is not inside $box")
        assertEquals(halfOfPlayButton, play.width, absoluteTolerance = 1f)
        assertEquals(halfOfPlayButton, play.height, absoluteTolerance = 1f)

        composeRule.onNodeWithContentDescription("Play").performClick()

        composeRule.onNodeWithContentDescription("Pause").assertIsDisplayed()
    }

    @Test
    fun `a button of a design at half its size is at least 48 dp of the screen to the touch`() {
        setContentAtHalfSize()

        val touchBounds = composeRule.onNodeWithContentDescription("Play").fetchSemanticsNode().touchBoundsInRoot

        val smallestTouchTarget = with(composeRule.density) { 48.dp.toPx() }
        assertTrue(touchBounds.width >= smallestTouchTarget, "$touchBounds is narrower than $smallestTouchTarget")
        assertTrue(touchBounds.height >= smallestTouchTarget, "$touchBounds is lower than $smallestTouchTarget")
    }

    @Test
    fun `a touch 22 dp of the screen beside the middle of a button at half its size presses it`() {
        setContentAtHalfSize()
        val besideTheMiddle = with(composeRule.density) { Offset(22.dp.toPx(), 0f) }

        composeRule.onNodeWithContentDescription("Play").performTouchInput { click(center + besideTheMiddle) }

        composeRule.onNodeWithContentDescription("Pause").assertIsDisplayed()
    }

    @Test
    fun `a phone design in a low stage covers it and is scaled to its height`() {
        assertLayout(stage = DpSize(360.dp, 200.dp), design = DpSize(360.dp, 740.dp), scale = 200f / 740f)
    }

    @Test
    fun `a phone design in a stage of its own size is laid out at that size`() {
        assertLayout(stage = DpSize(360.dp, 740.dp), design = DpSize(360.dp, 740.dp), scale = 1f)
    }

    @Test
    fun `a tablet design in a narrow stage is laid out as wide as the tablet`() {
        assertLayout(stage = DpSize(360.dp, 300.dp), design = DpSize(1280.dp, 800.dp), scale = 360f / 1280f)
    }

    private fun setContentAtHalfSize() {
        composeRule.setContent {
            DesignFrame(
                recipe = musicCard03PreviewRecipe,
                width = 360.dp,
                height = 740.dp,
                highlightedToken = null,
                modifier = Modifier.size(180.dp, 370.dp).testTag("box"),
            )
        }
    }

    private fun assertLayout(stage: DpSize, design: DpSize, scale: Float) {
        composeRule.setContent {
            DesignFrame(
                recipe = musicCard03PreviewRecipe,
                width = design.width,
                height = design.height,
                highlightedToken = null,
                modifier = Modifier.size(stage).testTag("stage").background(Color.Green),
            )
        }
        assertDesignCovers(stage.width.value, stage.height.value)
        assertDesignScale(scale)
    }

    private fun assertDesignCovers(width: Float, height: Float) {
        val pixels = composeRule.onNodeWithTag("stage").captureToImage().toPixelMap()
        val drawnWidth = (0..<pixels.width).count { pixels[it, pixels.height / 2] != Color.Green }
        val drawnHeight = (0..<pixels.height).count { pixels[pixels.width / 2, it] != Color.Green }
        assertEquals(width, drawnWidth / composeRule.density.density, absoluteTolerance = 1f)
        assertEquals(height, drawnHeight / composeRule.density.density, absoluteTolerance = 1f)
    }

    private fun assertDesignScale(scale: Float) {
        val play = composeRule.onNodeWithContentDescription("Play").fetchSemanticsNode().boundsInRoot
        assertEquals(56f * scale, play.width / composeRule.density.density, absoluteTolerance = 0.5f)
    }
}
