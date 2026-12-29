package dev.taiphuong.motif.feature.detail.impl

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import dev.taiphuong.motif.core.designsystem.component.StickerShape
import dev.taiphuong.motif.core.designsystem.component.StickerShape.BURST
import dev.taiphuong.motif.core.designsystem.component.StickerShape.CLOVER
import dev.taiphuong.motif.core.designsystem.component.StickerShape.COOKIE
import org.jetbrains.compose.resources.StringResource

internal enum class TokenPanel(
    val heading: StringResource,
    val sticker: StickerShape,
    val containerColor: (ColorScheme) -> Color,
    val contentColor: (ColorScheme) -> Color,
) {
    COLORS(Res.string.detail_colors, COOKIE, ColorScheme::primaryContainer, ColorScheme::onPrimaryContainer),
    SHAPE(Res.string.detail_shape, CLOVER, ColorScheme::secondaryContainer, ColorScheme::onSecondaryContainer),
    TYPE(Res.string.detail_type, BURST, ColorScheme::tertiaryContainer, ColorScheme::onTertiaryContainer),
    MOTION(Res.string.detail_motion, BURST, ColorScheme::tertiaryContainer, ColorScheme::onTertiaryContainer),
}

internal data class TokenLabel(
    val panel: TokenPanel,
    val label: StringResource,
    val unit: StringResource? = null,
)

internal val tokenLabels: Map<String, TokenLabel> = linkedMapOf(
    "bg" to TokenLabel(TokenPanel.COLORS, Res.string.detail_token_bg),
    "surface" to TokenLabel(TokenPanel.COLORS, Res.string.detail_token_surface),
    "primary" to TokenLabel(TokenPanel.COLORS, Res.string.detail_token_primary),
    "accent" to TokenLabel(TokenPanel.COLORS, Res.string.detail_token_accent),
    "text" to TokenLabel(TokenPanel.COLORS, Res.string.detail_token_text),
    "surfaceAlpha" to
        TokenLabel(TokenPanel.SHAPE, Res.string.detail_token_surface_alpha, Res.string.detail_unit_percent),
    "radius" to TokenLabel(TokenPanel.SHAPE, Res.string.detail_token_radius, Res.string.detail_unit_dp),
    "blur" to TokenLabel(TokenPanel.SHAPE, Res.string.detail_token_blur, Res.string.detail_unit_dp),
    "space" to TokenLabel(TokenPanel.SHAPE, Res.string.detail_token_space, Res.string.detail_unit_dp),
    "borderWidth" to TokenLabel(TokenPanel.SHAPE, Res.string.detail_token_border_width, Res.string.detail_unit_dp),
    "font" to TokenLabel(TokenPanel.TYPE, Res.string.detail_token_font),
    "pressEase" to TokenLabel(TokenPanel.MOTION, Res.string.detail_token_press_ease),
    "pressDuration" to TokenLabel(TokenPanel.MOTION, Res.string.detail_token_press_duration, Res.string.detail_unit_ms),
)

internal val optionLabels: Map<String, StringResource> = mapOf(
    "sans" to Res.string.detail_font_sans,
    "serif" to Res.string.detail_font_serif,
    "mono" to Res.string.detail_font_mono,
    "spring" to Res.string.detail_press_spring,
    "smooth" to Res.string.detail_press_smooth,
    "linear" to Res.string.detail_press_linear,
)
