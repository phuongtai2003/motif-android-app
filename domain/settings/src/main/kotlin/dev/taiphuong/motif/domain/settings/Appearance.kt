package dev.taiphuong.motif.domain.settings

import dev.taiphuong.motif.core.model.ColorTheme
import dev.taiphuong.motif.core.model.ThemeMode

data class Appearance(
    val mode: ThemeMode = ThemeMode.SYSTEM,
    val lightTheme: ColorTheme = ColorTheme.LIME_SODA,
    val darkTheme: ColorTheme = ColorTheme.LIME_SODA,
)
