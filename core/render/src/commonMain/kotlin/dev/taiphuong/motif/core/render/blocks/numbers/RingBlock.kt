package dev.taiphuong.motif.core.render.blocks.numbers

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.taiphuong.motif.core.render.blocks.BlockColors
import dev.taiphuong.motif.core.render.blocks.BlockText
import dev.taiphuong.motif.core.render.blocks.BlockTextStyle
import dev.taiphuong.motif.core.render.part
import dev.taiphuong.motif.domain.design.blocks.Block
import dev.taiphuong.motif.domain.design.blocks.BlockLook

private val SmallRing = 200.dp
private val GaugeWidth = 220.dp
private val GaugeHeight = 122.dp
private val CaptionHeight = 24.dp

@Composable
internal fun RingBlock(block: Block, look: BlockLook, width: Dp, height: Dp, colors: BlockColors) {
    val percent = block.value(0).toInt()
    val caption = block.value(1)
    val isSmall = width < SmallRing
    val isThick = look == BlockLook.RING_THICK
    val heightAboveCaption = if (caption.isEmpty()) height else height - CaptionHeight
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        when {
            look == BlockLook.RING_GAUGE -> Gauge(
                percent = percent,
                caption = caption,
                scale = if (isSmall) minOf(width / GaugeWidth, heightAboveCaption / GaugeHeight) else 1f,
                colors = colors,
            )

            isSmall -> SmallRing(percent, caption, minOf(width, heightAboveCaption), isThick, colors)

            else -> LargeRing(
                percent = percent,
                caption = caption,
                size = minOf(width, height),
                isThick = isThick,
                colors = colors,
            )
        }
    }
}

@Composable
private fun SmallRing(percent: Int, caption: String, size: Dp, isThick: Boolean, colors: BlockColors) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(contentAlignment = Alignment.Center) {
            RingLine(percent, lineWidth = if (isThick) 12.dp else 8.dp, isThick, colors, Modifier.size(size))
            Percent(percent, size = size.value * 0.22f, lineHeight = size.value * 0.26f, colors)
        }
        CaptionBelow(caption, colors)
    }
}

@Composable
private fun LargeRing(percent: Int, caption: String, size: Dp, isThick: Boolean, colors: BlockColors) {
    RingLine(
        percent = percent,
        lineWidth = if (isThick) 26.dp else 10.dp,
        hasFlatEnds = isThick,
        colors = colors,
        modifier = Modifier.size(size),
    )
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Percent(percent, size = size.value * 0.22f, lineHeight = size.value * 0.26f, colors)
        if (caption.isNotEmpty()) {
            BlockText(
                text = caption,
                style = BlockTextStyle.Small.copy(lineHeight = 16.sp),
                color = colors.quiet,
                modifier = Modifier.widthIn(max = size * 0.62f),
                mostLines = 2,
                align = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun Gauge(percent: Int, caption: String, scale: Float, colors: BlockColors) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(GaugeWidth * scale, GaugeHeight * scale), contentAlignment = Alignment.BottomCenter) {
            Canvas(Modifier.fillMaxSize().part("primary")) {
                val line = 20.dp.toPx() * scale
                val arcSize = Size(size.width - line, size.height * 2 - line * 2)
                val style = Stroke(line, cap = StrokeCap.Round)
                val corner = Offset(line / 2, line / 2)
                drawArc(colors.track, 180f, 180f, useCenter = false, corner, arcSize, style = style)
                drawArc(colors.primary, 180f, 1.8f * percent, useCenter = false, corner, arcSize, style = style)
            }
            Percent(percent, size = 40f * scale, lineHeight = 44f * scale, colors)
        }
        CaptionBelow(caption, colors)
    }
}

@Composable
private fun CaptionBelow(caption: String, colors: BlockColors) {
    if (caption.isNotEmpty()) {
        BlockText(caption, BlockTextStyle.Small, colors.quiet, Modifier.padding(top = 6.dp))
    }
}

@Composable
private fun RingLine(percent: Int, lineWidth: Dp, hasFlatEnds: Boolean, colors: BlockColors, modifier: Modifier) {
    Canvas(modifier.part("primary")) {
        val line = lineWidth.toPx()
        val corner = Offset(line / 2, line / 2)
        val arcSize = Size(size.width - line, size.height - line)
        drawArc(colors.track, 0f, 360f, useCenter = false, corner, arcSize, style = Stroke(line))
        drawArc(
            colors.primary,
            -90f,
            3.6f * percent,
            useCenter = false,
            corner,
            arcSize,
            style = Stroke(line, cap = if (hasFlatEnds) StrokeCap.Butt else StrokeCap.Round),
        )
    }
}

@Composable
private fun Percent(percent: Int, size: Float, lineHeight: Float, colors: BlockColors) {
    val style = BlockTextStyle.Heading.copy(fontSize = size.sp, lineHeight = lineHeight.sp, letterSpacing = 0.sp)
    BlockText("$percent%", style, colors.text)
}
