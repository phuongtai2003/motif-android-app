package dev.taiphuong.motif.feature.detail.impl.prompt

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
@Config(qualifiers = "w412dp-h915dp-xhdpi")
class PromptScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun promptLight() = capture(darkTheme = false)

    @Test
    fun promptDark() = capture(darkTheme = true)

    private fun capture(darkTheme: Boolean) {
        composeRule.setContent { PromptPicture(darkTheme) }
        composeRule.onRoot().captureRoboImage()
    }
}
