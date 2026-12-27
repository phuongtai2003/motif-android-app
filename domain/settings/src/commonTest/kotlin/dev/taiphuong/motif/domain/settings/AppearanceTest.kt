package dev.taiphuong.motif.domain.settings

import dev.taiphuong.motif.core.model.ColorTheme
import dev.taiphuong.motif.core.model.ThemeMode
import kotlin.test.Test
import kotlin.test.assertEquals

class AppearanceTest {
    private val picked = Appearance(lightTheme = ColorTheme.TANGERINE, darkTheme = ColorTheme.BLUEBERRY)

    @Test
    fun `Light and Dark use their own theme whatever the phone uses`() {
        val light = picked.copy(mode = ThemeMode.LIGHT)
        val dark = picked.copy(mode = ThemeMode.DARK)

        listOf(false, true).forEach { phoneUsesDarkMode ->
            assertEquals(ColorTheme.TANGERINE, light.themeInUse(phoneUsesDarkMode))
            assertEquals(ColorTheme.BLUEBERRY, dark.themeInUse(phoneUsesDarkMode))
        }
    }

    @Test
    fun `System uses the theme of the phone's mode`() {
        val system = picked.copy(mode = ThemeMode.SYSTEM)

        assertEquals(ColorTheme.TANGERINE, system.themeInUse(phoneUsesDarkMode = false))
        assertEquals(ColorTheme.BLUEBERRY, system.themeInUse(phoneUsesDarkMode = true))
    }
}
