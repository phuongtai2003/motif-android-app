package dev.taiphuong.motif.feature.benchmark.impl

import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import com.github.takahirom.roborazzi.captureRoboImage
import dev.taiphuong.motif.core.designsystem.MotifTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w412dp-h915dp-xxhdpi")
class BenchmarkScreenScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun benchmarkFinishedLight() = capture(darkTheme = false)

    @Test
    fun benchmarkFinishedDark() = capture(darkTheme = true)

    @Test
    fun benchmarkScrolledLight() = captureScrolled(darkTheme = false)

    @Test
    fun benchmarkScrolledDark() = captureScrolled(darkTheme = true)

    private fun capture(darkTheme: Boolean) {
        showWithSecondFrame(darkTheme)
        composeRule.onRoot().captureRoboImage()
    }

    private fun captureScrolled(darkTheme: Boolean) {
        showWithSecondFrame(darkTheme)
        composeRule.onRoot().performTouchInput { swipeUp() }
        composeRule.onRoot().captureRoboImage()
    }

    private fun showWithSecondFrame(darkTheme: Boolean) {
        val drawnFrame = mutableIntStateOf(0)
        composeRule.setContent {
            MotifTheme(darkTheme = darkTheme) {
                BenchmarkScreen(
                    state = finishedState.copy(multiTokenPrediction = true),
                    onBack = {},
                    onMultiTokenPredictionChange = {},
                    onReplyFormatChange = {},
                    onRun = {},
                    onCancel = {},
                    modifier = Modifier.drawBehind { drawnFrame.intValue },
                )
            }
        }
        composeRule.waitForIdle()
        drawnFrame.intValue++
        composeRule.waitForIdle()
    }
}
