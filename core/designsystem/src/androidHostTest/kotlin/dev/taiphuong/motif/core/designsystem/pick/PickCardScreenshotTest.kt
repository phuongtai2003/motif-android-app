package dev.taiphuong.motif.core.designsystem.pick

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h580dp-xhdpi")
class PickCardScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun pickCardsLight() = capture(darkTheme = false)

    @Test
    fun pickCardsDark() = capture(darkTheme = true)

    private fun capture(darkTheme: Boolean) {
        composeRule.setContent {
            MotifTheme(darkTheme = darkTheme) { PickCardSheet() }
        }
        composeRule.onRoot().captureRoboImage()
    }
}
