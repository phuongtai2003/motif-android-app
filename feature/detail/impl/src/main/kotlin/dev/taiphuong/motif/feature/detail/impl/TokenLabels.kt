package dev.taiphuong.motif.feature.detail.impl

import androidx.annotation.StringRes
import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color

internal enum class TokenPanel(
    @get:StringRes val heading: Int,
    val containerColor: (ColorScheme) -> Color,
    val contentColor: (ColorScheme) -> Color,
) {
    COLORS(R.string.detail_colors, ColorScheme::primaryContainer, ColorScheme::onPrimaryContainer),
    SHAPE(R.string.detail_shape, ColorScheme::secondaryContainer, ColorScheme::onSecondaryContainer),
    TYPE(R.string.detail_type, ColorScheme::tertiaryContainer, ColorScheme::onTertiaryContainer),
    MOTION(R.string.detail_motion, ColorScheme::tertiaryContainer, ColorScheme::onTertiaryContainer),
}

internal data class TokenLabel(
    val panel: TokenPanel,
    @get:StringRes val label: Int,
    @get:StringRes val unit: Int? = null,
)

internal val tokenLabels: Map<String, TokenLabel> = linkedMapOf(
    "bg" to TokenLabel(TokenPanel.COLORS, R.string.detail_token_bg),
    "surface" to TokenLabel(TokenPanel.COLORS, R.string.detail_token_surface),
    "primary" to TokenLabel(TokenPanel.COLORS, R.string.detail_token_primary),
    "accent" to TokenLabel(TokenPanel.COLORS, R.string.detail_token_accent),
    "text" to TokenLabel(TokenPanel.COLORS, R.string.detail_token_text),
    "surfaceAlpha" to TokenLabel(TokenPanel.SHAPE, R.string.detail_token_surface_alpha, R.string.detail_unit_percent),
    "radius" to TokenLabel(TokenPanel.SHAPE, R.string.detail_token_radius, R.string.detail_unit_dp),
    "blur" to TokenLabel(TokenPanel.SHAPE, R.string.detail_token_blur, R.string.detail_unit_dp),
    "space" to TokenLabel(TokenPanel.SHAPE, R.string.detail_token_space, R.string.detail_unit_dp),
    "borderWidth" to TokenLabel(TokenPanel.SHAPE, R.string.detail_token_border_width, R.string.detail_unit_dp),
    "font" to TokenLabel(TokenPanel.TYPE, R.string.detail_token_font),
    "pressEase" to TokenLabel(TokenPanel.MOTION, R.string.detail_token_press_ease),
    "pressDuration" to TokenLabel(TokenPanel.MOTION, R.string.detail_token_press_duration, R.string.detail_unit_ms),
)

internal val optionLabels: Map<String, Int> = mapOf(
    "sans" to R.string.detail_font_sans,
    "serif" to R.string.detail_font_serif,
    "mono" to R.string.detail_font_mono,
    "spring" to R.string.detail_press_spring,
    "smooth" to R.string.detail_press_smooth,
    "linear" to R.string.detail_press_linear,
)
