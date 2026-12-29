package dev.taiphuong.motif.core.designsystem.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

internal const val MINIMUM_TEXT_CONTRAST = 4.5f
internal const val MINIMUM_OUTLINE_CONTRAST = 3f

internal fun contrastRatio(first: Color, second: Color): Float {
    val lighter = maxOf(first.luminance(), second.luminance())
    val darker = minOf(first.luminance(), second.luminance())
    return (lighter + 0.05f) / (darker + 0.05f)
}
