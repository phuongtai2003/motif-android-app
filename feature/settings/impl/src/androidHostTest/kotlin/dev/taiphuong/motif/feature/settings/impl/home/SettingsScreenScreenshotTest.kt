package dev.taiphuong.motif.feature.settings.impl.home

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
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
    fun nightlyOnLight() = capture(darkTheme = false, nightlyOn)

    @Test
    fun nightlyOnDark() = capture(darkTheme = true, nightlyOn)

    @Test
    fun noModelLight() = capture(darkTheme = false, nightlyWithoutModel)

    @Test
    fun noModelDark() = capture(darkTheme = true, nightlyWithoutModel)

    @Test
    fun largeFontLight() = capture(darkTheme = false, fontScale = 2f)

    @Test
    fun largeFontDark() = capture(darkTheme = true, fontScale = 2f)

    private fun capture(darkTheme: Boolean, nightlySwitch: NightlySwitch = nightlyOff, fontScale: Float = 1f) {
        RuntimeEnvironment.setFontScale(fontScale)
        composeRule.setContent { SettingsPicture(darkTheme, nightlySwitch) }
        composeRule.onRoot().captureRoboImage()
    }
}
