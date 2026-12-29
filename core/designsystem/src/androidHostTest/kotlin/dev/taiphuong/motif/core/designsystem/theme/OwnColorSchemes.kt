package dev.taiphuong.motif.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import dev.taiphuong.motif.core.model.ColorTheme

private val ownThemes = ColorTheme.entries - ColorTheme.DYNAMIC

internal fun ownLightSchemes(): Map<String, ColorScheme> =
    ownThemes.associate { "$it light" to it.ownLightScheme() }

internal fun ownDarkSchemes(): Map<String, ColorScheme> =
    ownThemes.associate { "$it dark" to it.ownDarkScheme() }
