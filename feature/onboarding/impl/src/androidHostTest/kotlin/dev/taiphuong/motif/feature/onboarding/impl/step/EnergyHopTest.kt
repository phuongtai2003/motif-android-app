package dev.taiphuong.motif.feature.onboarding.impl.step

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.domain.taste.model.OnboardingStep
import dev.taiphuong.motif.feature.onboarding.impl.stateOf
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val FRAMES_OF_A_HOP = 90

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w412dp-h915dp")
class EnergyHopTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val firstState = stateOf(OnboardingStep.FEEL)
    private var feel by mutableStateOf(firstState.feel)
    private var stickerColor = Color.Unspecified

    @Test
    fun `the sticker gets smaller once when the energy slider is let go`() {
        show()
        val restingWidth = stickerWidth()
        assertTrue(restingWidth > 0)

        drag("Calm to energetic")
        assertNotEquals(firstState.feel.energy, feel.energy)
        assertEquals(restingWidth, stickerWidth())
        letGo("Calm to energetic")

        val widths = widthsOfNextFrames()
        val isSmall = widths.map { it < restingWidth * 0.9f }
        assertEquals(listOf(false, true, false), listOf(false).plus(isSmall).withoutRepeats(), "$widths")
        assertEquals(restingWidth, widths.last())
    }

    @Test
    fun `the other sliders leave the sticker at rest`() {
        show()
        val restingWidth = stickerWidth()

        listOf("Soft to sharp", "Airy to compact").forEach { slider ->
            drag(slider)
            letGo(slider)

            assertEquals(setOf(restingWidth), widthsOfNextFrames().toSet(), slider)
        }
        assertNotEquals(firstState.feel.sharpness, feel.sharpness)
        assertNotEquals(firstState.feel.density, feel.density)
    }

    private fun show() {
        composeRule.setContent {
            MotifTheme(darkTheme = false) {
                stickerColor = MaterialTheme.colorScheme.tertiary
                FeelStep(feel, firstState.taste.sample, onFeelChange = { feel = it }, onFeelKept = {})
            }
        }
        composeRule.waitForIdle()
        composeRule.mainClock.autoAdvance = false
    }

    private fun drag(slider: String) {
        composeRule.onNodeWithContentDescription(slider).performTouchInput {
            down(center)
            moveBy(Offset(width / 8f, 0f))
            moveBy(Offset(width / 8f, 0f))
        }
        widthsOfNextFrames(count = 10)
    }

    private fun letGo(slider: String) {
        composeRule.onNodeWithContentDescription(slider).performTouchInput { up() }
    }

    private fun widthsOfNextFrames(count: Int = FRAMES_OF_A_HOP): List<Int> = List(count) {
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.waitForIdle()
        stickerWidth()
    }

    private fun stickerWidth(): Int {
        val pixels = composeRule.onRoot().captureToImage().toPixelMap()
        val columns = (0 until pixels.width).filter { x ->
            (0 until pixels.height).any { y -> pixels[x, y] == stickerColor }
        }
        return if (columns.isEmpty()) 0 else columns.last() - columns.first() + 1
    }

    private fun List<Boolean>.withoutRepeats() =
        filterIndexed { index, value -> index == 0 || value != this[index - 1] }
}
