package dev.taiphuong.motif.core.designsystem.theme

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import dev.taiphuong.motif.core.model.ColorTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h500dp-xhdpi")
class ColorThemeScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val drawnFrame = mutableIntStateOf(0)

    @Test
    fun limeSodaLight() = capture(ColorTheme.LIME_SODA, darkTheme = false)

    @Test
    fun limeSodaDark() = capture(ColorTheme.LIME_SODA, darkTheme = true)

    @Test
    fun bubblegumLight() = capture(ColorTheme.BUBBLEGUM, darkTheme = false)

    @Test
    fun bubblegumDark() = capture(ColorTheme.BUBBLEGUM, darkTheme = true)

    @Test
    fun tangerineLight() = capture(ColorTheme.TANGERINE, darkTheme = false)

    @Test
    fun tangerineDark() = capture(ColorTheme.TANGERINE, darkTheme = true)

    @Test
    fun blueberryLight() = capture(ColorTheme.BLUEBERRY, darkTheme = false)

    @Test
    fun blueberryDark() = capture(ColorTheme.BLUEBERRY, darkTheme = true)

    private fun capture(colorTheme: ColorTheme, darkTheme: Boolean) {
        composeRule.setContent {
            Box(Modifier.drawBehind { drawnFrame.intValue }, propagateMinConstraints = true) {
                MotifTheme(darkTheme = darkTheme, colorTheme = colorTheme) { ThemeSheet(title = colorTheme.name) }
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
