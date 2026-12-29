package dev.taiphuong.motif.shared.start

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w412dp-h915dp-xxhdpi")
class DatabaseErrorScreenScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val drawnFrame = mutableIntStateOf(0)

    @Test
    fun databaseErrorLight() = capture(darkTheme = false)

    @Test
    fun databaseErrorDark() = capture(darkTheme = true)

    @Test
    fun databaseErrorAfterFailedTryLight() = capture(darkTheme = false, hasTryAgainFailed = true)

    @Test
    fun databaseErrorAfterFailedTryDark() = capture(darkTheme = true, hasTryAgainFailed = true)

    private fun capture(darkTheme: Boolean, hasTryAgainFailed: Boolean = false) {
        composeRule.setContent {
            Box(Modifier.drawBehind { drawnFrame.intValue }, propagateMinConstraints = true) {
                DatabaseErrorPicture(darkTheme, hasTryAgainFailed)
            }
        }
        drawSecondFrame()
        composeRule.onRoot().captureRoboImage()
    }

    private fun drawSecondFrame() {
        composeRule.waitForIdle()
        drawnFrame.intValue++
        composeRule.waitForIdle()
    }
}
