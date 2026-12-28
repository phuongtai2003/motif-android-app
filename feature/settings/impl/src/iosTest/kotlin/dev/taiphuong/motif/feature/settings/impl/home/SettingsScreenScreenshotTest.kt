package dev.taiphuong.motif.feature.settings.impl.home

import dev.taiphuong.motif.feature.settings.impl.iosPicture
import kotlin.test.Test

class SettingsScreenScreenshotTest {
    @Test
    fun settingsLight() = capture("settingsLight", darkTheme = false)

    @Test
    fun settingsDark() = capture("settingsDark", darkTheme = true)

    @Test
    fun largeFontLight() = capture("largeFontLight", darkTheme = false, fontScale = 2f)

    @Test
    fun largeFontDark() = capture("largeFontDark", darkTheme = true, fontScale = 2f)

    private fun capture(name: String, darkTheme: Boolean, fontScale: Float = 1f) =
        iosPicture("${this::class.qualifiedName}.$name", widthDp = 412, heightDp = 915, density = 2f, fontScale) {
            SettingsPicture(darkTheme)
        }
}
