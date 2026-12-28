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

    private val scrollableState = finishedState.copy(multiTokenPrediction = true)
    private val pickerState = BenchmarkUiState(models = twoReadyModels)

    @Test
    fun benchmarkFinishedLight() = capture(darkTheme = false)

    @Test
    fun benchmarkFinishedDark() = capture(darkTheme = true)

    @Test
    fun benchmarkScrolledLight() = captureScrolled(darkTheme = false)

    @Test
    fun benchmarkScrolledDark() = captureScrolled(darkTheme = true)

    @Test
    fun benchmarkPickerLight() = capture(darkTheme = false, pickerState)

    @Test
    fun benchmarkPickerDark() = capture(darkTheme = true, pickerState)

    private fun capture(darkTheme: Boolean, state: BenchmarkUiState = scrollableState) {
        showWithSecondFrame(darkTheme, state)
        composeRule.onRoot().captureRoboImage()
    }

    private fun captureScrolled(darkTheme: Boolean) {
        showWithSecondFrame(darkTheme, scrollableState)
        composeRule.onRoot().performTouchInput { swipeUp() }
        composeRule.onRoot().captureRoboImage()
    }

    private fun showWithSecondFrame(darkTheme: Boolean, state: BenchmarkUiState) {
        val drawnFrame = mutableIntStateOf(0)
        composeRule.setContent {
            MotifTheme(darkTheme = darkTheme) {
                BenchmarkScreen(
                    state = state,
                    onBack = {},
                    onModelPick = {},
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
