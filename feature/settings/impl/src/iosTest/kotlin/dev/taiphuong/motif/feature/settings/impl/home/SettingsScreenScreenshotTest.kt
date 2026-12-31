package dev.taiphuong.motif.feature.settings.impl.home

import dev.taiphuong.motif.feature.settings.impl.iosPicture
import kotlin.test.Test

class SettingsScreenScreenshotTest {
    @Test
    fun settingsLight() = capture("settingsLight", darkTheme = false)

    @Test
    fun settingsDark() = capture("settingsDark", darkTheme = true)

    @Test
    fun nightlyOnLight() = capture("nightlyOnLight", darkTheme = false, nightlyOn)

    @Test
    fun nightlyOnDark() = capture("nightlyOnDark", darkTheme = true, nightlyOn)

    @Test
    fun noModelLight() = capture("noModelLight", darkTheme = false, nightlyWithoutModel)

    @Test
    fun noModelDark() = capture("noModelDark", darkTheme = true, nightlyWithoutModel)

    @Test
    fun largeFontLight() = capture("largeFontLight", darkTheme = false, fontScale = 2f)

    @Test
    fun largeFontDark() = capture("largeFontDark", darkTheme = true, fontScale = 2f)

    private fun capture(
        name: String,
        darkTheme: Boolean,
        nightlySwitch: NightlySwitch = nightlyOff,
        fontScale: Float = 1f,
    ) = iosPicture("${this::class.qualifiedName}.$name", widthDp = 412, heightDp = 915, density = 2f, fontScale) {
        SettingsPicture(darkTheme, nightlySwitch)
    }
}
