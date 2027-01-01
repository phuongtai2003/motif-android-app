package dev.taiphuong.motif.core.render.widget

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.render.DesignTokens
import dev.taiphuong.motif.core.render.blocks.BlockColors
import dev.taiphuong.motif.core.render.blocks.WidgetColors
import dev.taiphuong.motif.core.render.blocks.widgetColors
import dev.taiphuong.motif.core.render.blocks.withFontOf
import dev.taiphuong.motif.core.render.designTextStyle
import dev.taiphuong.motif.core.render.part
import dev.taiphuong.motif.domain.design.blocks.Block
import dev.taiphuong.motif.domain.design.blocks.BlockArrangement
import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.design.blocks.BlockLook
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.design.widget.WidgetSize
import dev.taiphuong.motif.domain.design.widget.blocksAt
import kotlinx.datetime.LocalDate

private const val SHARPEST_EDGE = 0.02f

@Immutable
internal class WidgetDesign(
    private val arrangement: BlockArrangement,
    val tokens: DesignTokens,
    val colors: BlockColors,
    val day: LocalDate,
) {
    private val blocks: Map<BlockKind, Block> = arrangement.blocksAt(day).associateBy { it.kind }

    fun block(kind: BlockKind): Block = blocks.getValue(kind)

    fun lookOf(kind: BlockKind): BlockLook = arrangement.lookOf(kind)

    fun captionLookWithoutChip(): BlockLook =
        lookOf(BlockKind.CAPTION).takeIf { it != BlockLook.CAPTION_CHIP } ?: BlockLook.CAPTION_PLAIN
}

@Composable
internal fun WidgetView(
    arrangement: BlockArrangement,
    tokens: DesignTokens,
    size: WidgetSize,
    modifier: Modifier = Modifier,
) {
    val day = rememberToday()
    val colors = remember(tokens) { tokens.widgetColors() }
    val design = remember(arrangement, tokens, colors, day) { WidgetDesign(arrangement, tokens, colors.blocks, day) }
    CompositionLocalProvider(
        LocalTextStyle provides designTextStyle.withFontOf(tokens),
        LocalContentColor provides Color.Black,
    ) {
        Box(
            modifier
                .size(size.width.dp, size.height.dp)
                .part("bg", "space", "surfaceAlpha", "blur")
                .background(tokens.bg)
                .clipToBounds()
                .drawBehind { if (tokens.surfaceAlpha < 1f) drawCirclesBehindGlass(colors, tokens) }
                .padding(edgeOf(tokens)),
        ) {
            WidgetContent(checkNotNull(arrangement.widget), design, size)
        }
    }
}

@Composable
private fun WidgetContent(kind: WidgetKind, design: WidgetDesign, size: WidgetSize) {
    Box(Modifier.fillMaxSize()) {
        when (kind) {
            WidgetKind.CLOCK -> ValueWidget(design, size, widestValue = "00:00")
            WidgetKind.DATE -> DateWidget(design, size)
            WidgetKind.MONTH -> MonthWidget(design, size)
            WidgetKind.WEATHER -> WeatherWidget(design, size)
            WidgetKind.COUNTDOWN -> ValueWidget(design, size, widestValue = "000")
            WidgetKind.PROGRESS -> ProgressWidget(design, size)
            WidgetKind.QUOTE -> QuoteWidget(design, size)
        }
    }
}

private fun edgeOf(tokens: DesignTokens): Dp = 10.dp + tokens.space * 0.3f

private fun DrawScope.drawCirclesBehindGlass(colors: WidgetColors, tokens: DesignTokens) {
    val diameter = size.height * 0.8f
    val softness = (tokens.blur.toPx() / (diameter / 2)).coerceIn(SHARPEST_EDGE, 1f)
    val alpha = 1f - tokens.surfaceAlpha
    drawSoftCircle(
        color = colors.accentCircle.copy(alpha = alpha),
        center = Offset(size.width - diameter * 0.22f, diameter * 0.2f),
        radius = diameter / 2,
        softness = softness,
    )
    drawSoftCircle(
        color = colors.primaryCircle.copy(alpha = alpha),
        center = Offset(diameter * 0.17f, size.height - diameter * 0.17f),
        radius = diameter * 0.45f,
        softness = softness,
    )
}

private fun DrawScope.drawSoftCircle(color: Color, center: Offset, radius: Float, softness: Float) {
    val startOfFade = radius * (1 - softness / 2)
    val endOfFade = radius * (1 + softness / 2)
    val fade = Brush.radialGradient(
        startOfFade / endOfFade to color,
        1f to color.copy(alpha = 0f),
        center = center,
        radius = endOfFade,
    )
    drawCircle(fade, endOfFade, center)
}
