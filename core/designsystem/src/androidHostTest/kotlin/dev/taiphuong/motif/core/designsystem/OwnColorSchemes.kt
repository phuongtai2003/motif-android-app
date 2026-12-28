package dev.taiphuong.motif.core.designsystem

import android.content.Context
import androidx.compose.material3.ColorScheme
import dev.taiphuong.motif.core.model.ColorTheme

private val ownThemes = ColorTheme.entries - ColorTheme.DYNAMIC

internal fun ownLightSchemes(context: Context): Map<String, ColorScheme> =
    ownThemes.associate { "$it light" to it.lightScheme(context) }

internal fun ownDarkSchemes(context: Context): Map<String, ColorScheme> =
    ownThemes.associate { "$it dark" to it.darkScheme(context) }
