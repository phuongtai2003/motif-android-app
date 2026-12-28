package dev.taiphuong.motif.core.ui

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
@Config(qualifiers = "w412dp-h640dp-xxhdpi")
class DesignGridScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val drawnFrame = mutableIntStateOf(0)

    @Test
    fun gridLight() = capture(darkTheme = false)

    @Test
    fun gridDark() = capture(darkTheme = true)

    @Test
    fun selectedCellLight() = capture(darkTheme = false, isFirstSelected = true)

    @Test
    fun selectedCellDark() = capture(darkTheme = true, isFirstSelected = true)

    private fun capture(darkTheme: Boolean, isFirstSelected: Boolean = false) {
        composeRule.setContent {
            DesignGridPicture(darkTheme, isFirstSelected, Modifier.drawBehind { drawnFrame.intValue })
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
