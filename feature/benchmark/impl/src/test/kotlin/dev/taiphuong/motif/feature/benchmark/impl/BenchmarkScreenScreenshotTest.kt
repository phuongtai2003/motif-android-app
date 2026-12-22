package dev.taiphuong.motif.feature.benchmark.impl

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import dev.taiphuong.motif.core.designsystem.MotifBackground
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

    private fun capture(darkTheme: Boolean) {
        composeRule.setContent {
            MotifTheme(darkTheme = darkTheme) {
                MotifBackground {
                    BenchmarkScreen(
                        state = finishedState,
                        onBack = {},
                        onMultiTokenPredictionChange = {},
                        onReplyFormatChange = {},
                        onRun = {},
                        onCancel = {},
                    )
                }
            }
        }
        composeRule.onRoot().captureRoboImage()
    }
}
