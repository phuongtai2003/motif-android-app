package dev.taiphuong.motif.domain.settings

import dev.taiphuong.motif.core.model.AppIcon
import dev.taiphuong.motif.core.model.ColorTheme
import dev.taiphuong.motif.core.model.ThemeMode

data class Appearance(
    val mode: ThemeMode = ThemeMode.SYSTEM,
    val lightTheme: ColorTheme = ColorTheme.LIME_SODA,
    val darkTheme: ColorTheme = ColorTheme.LIME_SODA,
    val icon: AppIcon = AppIcon.LIME_SODA,
) {
    fun usesDarkMode(phoneUsesDarkMode: Boolean): Boolean = when (mode) {
        ThemeMode.SYSTEM -> phoneUsesDarkMode
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    fun themeInUse(phoneUsesDarkMode: Boolean): ColorTheme =
        if (usesDarkMode(phoneUsesDarkMode)) darkTheme else lightTheme
}
