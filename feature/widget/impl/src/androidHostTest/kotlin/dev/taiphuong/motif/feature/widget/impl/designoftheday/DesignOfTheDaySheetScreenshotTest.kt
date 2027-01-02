package dev.taiphuong.motif.feature.widget.impl.designoftheday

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
class DesignOfTheDaySheetScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun sevenDesignsLight() = capture(sevenDesigns, darkTheme = false)

    @Test
    fun sevenDesignsDark() = capture(sevenDesigns, darkTheme = true)

    @Test
    @Config(fontScale = 2f)
    fun sevenDesignsLargeFont() = capture(sevenDesigns, darkTheme = false)

    @Test
    fun noDesignLight() = capture(noDesign, darkTheme = false)

    @Test
    fun byHandLight() = capture(stepsByHand, darkTheme = false)

    private fun capture(state: DesignOfTheDayUiState, darkTheme: Boolean) {
        composeRule.setContent { DesignOfTheDaySheetPicture(state, darkTheme) }
        composeRule.onRoot().captureRoboImage()
    }
}
