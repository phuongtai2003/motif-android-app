package dev.taiphuong.motif.feature.settings.impl

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import dev.taiphuong.motif.core.model.ColorTheme
import dev.taiphuong.motif.domain.settings.Appearance
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w412dp-h915dp-xxhdpi")
class AppearanceScreenScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun appearanceLight() = capture(darkTheme = false)

    @Test
    fun appearanceDark() = capture(darkTheme = true)

    private fun capture(darkTheme: Boolean) {
        composeRule.showAppearance(Appearance(darkTheme = ColorTheme.BLUEBERRY), darkTheme)
        composeRule.onRoot().captureRoboImage()
    }
}
