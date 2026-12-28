package dev.taiphuong.motif.core.render

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp

@Immutable
data class DesignTokens(
    val bg: Color,
    val surface: Color,
    val surfaceAlpha: Float,
    val primary: Color,
    val onPrimary: Color,
    val accent: Color,
    val text: Color,
    val radius: Dp,
    val blur: Dp,
    val space: Dp,
    val borderWidth: Dp,
    val font: FontFamily,
    val press: FiniteAnimationSpec<Float>,
)
