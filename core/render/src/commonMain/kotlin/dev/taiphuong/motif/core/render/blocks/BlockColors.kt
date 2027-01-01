package dev.taiphuong.motif.core.render.blocks

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import dev.taiphuong.motif.core.render.DesignTokens
import dev.taiphuong.motif.core.render.hexToColor
import dev.taiphuong.motif.domain.design.rule.contrastRatio
import dev.taiphuong.motif.domain.design.rule.strongestTextColor

private const val SMALLEST_TEXT_CONTRAST = 4.5
private const val FILL_ON_PANEL_ALPHA = 0.55f
private const val LINE_ALPHA = 0.18f
private const val TRACK_ALPHA = 0.14f
private const val STRONGEST_CIRCLE = 0.75f

@Immutable
internal data class BlockColors(
    val behind: Color,
    val text: Color,
    val quiet: Color,
    val strong: Color,
    val line: Color,
    val track: Color,
    val fill: Color,
    val textOnFill: Color,
    val quietOnFill: Color,
    val primary: Color,
    val onPrimary: Color,
    val accent: Color,
    val onAccent: Color,
)

@Immutable
internal data class PageColors(
    val onPage: BlockColors,
    val onPanel: BlockColors,
    val accentCircle: Color,
    val primaryCircle: Color,
)

@Immutable
internal data class WidgetColors(
    val blocks: BlockColors,
    val accentCircle: Color,
    val primaryCircle: Color,
)

internal fun DesignTokens.pageColors(): PageColors {
    val panel = surface.copy(alpha = surfaceAlpha)
    val fillOnPanel = bg.copy(alpha = FILL_ON_PANEL_ALPHA)
    val accentCircle = softCircle(accent, panel, fillOnPanel)
    val primaryCircle = softCircle(primary, panel, fillOnPanel)
    val behindPanelBlocks = listOf(bg, accentCircle, primaryCircle).map { panel.compositeOver(it) }
    return PageColors(
        onPage = blockColors(backgrounds = listOf(bg), fill = panel),
        onPanel = blockColors(backgrounds = behindPanelBlocks, fill = fillOnPanel),
        accentCircle = accentCircle,
        primaryCircle = primaryCircle,
    )
}

internal fun DesignTokens.widgetColors(): WidgetColors {
    val widget = bg.copy(alpha = surfaceAlpha)
    val panel = surface.copy(alpha = surfaceAlpha)
    val accentCircle = softCircle(accent, widget, panel)
    val primaryCircle = softCircle(primary, widget, panel)
    val behindBlocks = listOf(bg, accentCircle, primaryCircle).map { widget.compositeOver(it) }
    return WidgetColors(blockColors(behindBlocks, fill = panel), accentCircle, primaryCircle)
}

internal fun isReadable(text: Color, background: Color): Boolean =
    contrastRatio(text.toHex(), background.toHex()) >= SMALLEST_TEXT_CONTRAST

private fun DesignTokens.blockColors(backgrounds: List<Color>, fill: Color): BlockColors {
    val behindFill = backgrounds.map { fill.compositeOver(it) }
    val textOnBlock = textColorOn(backgrounds.first())
    val textOnFill = textColorOn(behindFill.first())
    return BlockColors(
        behind = backgrounds.first(),
        text = textOnBlock,
        quiet = quietColor(textOnBlock, backgrounds),
        strong = towardText(primary, textOnBlock, backgrounds),
        line = textOnBlock.copy(alpha = LINE_ALPHA),
        track = textOnBlock.copy(alpha = TRACK_ALPHA),
        fill = fill,
        textOnFill = textOnFill,
        quietOnFill = quietColor(textOnFill, behindFill),
        primary = primary,
        onPrimary = onPrimary,
        accent = accent,
        onAccent = strongestColorOn(accent),
    )
}

private fun DesignTokens.textColorOn(background: Color): Color =
    if (isReadable(text, background)) text else strongestColorOn(background)

private fun DesignTokens.softCircle(color: Color, panel: Color, fillOnPanel: Color): Color {
    val panelOnPage = panel.compositeOver(bg)
    val textOnPage = textColorOn(bg)
    val textOnPanel = textColorOn(panelOnPage)
    val textOnFill = textColorOn(fillOnPanel.compositeOver(panelOnPage))
    val softColors = (10 downTo 1).map { tenths -> lerp(bg, color, STRONGEST_CIRCLE * tenths / 10) }
    return softColors.firstOrNull { circle ->
        val panelOnCircle = panel.compositeOver(circle)
        isReadable(textOnPage, circle) &&
            isReadable(textOnPanel, panelOnCircle) &&
            isReadable(textOnFill, fillOnPanel.compositeOver(panelOnCircle))
    } ?: bg
}

private fun quietColor(text: Color, backgrounds: List<Color>): Color =
    (7..9).map { tenths -> lerp(backgrounds.first(), text, tenths / 10f) }.firstReadableOn(backgrounds) ?: text

private fun towardText(color: Color, text: Color, backgrounds: List<Color>): Color =
    (0..9).map { tenths -> lerp(color, text, tenths / 10f) }.firstReadableOn(backgrounds) ?: text

private fun List<Color>.firstReadableOn(backgrounds: List<Color>): Color? =
    firstOrNull { color -> backgrounds.all { isReadable(color, it) } }

private fun strongestColorOn(background: Color): Color = hexToColor(strongestTextColor(background.toHex()))

private fun Color.toHex(): String = "#" + (toArgb() and 0xFFFFFF).toString(16).padStart(6, '0')
