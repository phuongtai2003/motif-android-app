package dev.taiphuong.motif.feature.settings.impl.home

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import dev.taiphuong.motif.core.designsystem.MotifTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w412dp-h915dp-xhdpi")
class SettingsScreenScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun settingsLight() = capture(darkTheme = false)

    @Test
    fun settingsDark() = capture(darkTheme = true)

    @Test
    fun largeFontLight() = capture(darkTheme = false, fontScale = 2f)

    @Test
    fun largeFontDark() = capture(darkTheme = true, fontScale = 2f)

    private fun capture(darkTheme: Boolean, fontScale: Float = 1f) {
        RuntimeEnvironment.setFontScale(fontScale)
        composeRule.setContent {
            MotifTheme(darkTheme = darkTheme) {
                SettingsScreen(onAppearanceClick = {}, onAiModelsClick = {}, onBack = {})
            }
        }
        composeRule.onRoot().captureRoboImage()
    }
}
