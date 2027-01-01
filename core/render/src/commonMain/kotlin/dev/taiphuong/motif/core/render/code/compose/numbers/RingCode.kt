package dev.taiphuong.motif.core.render.code.compose.numbers

import dev.taiphuong.motif.core.render.code.BlockCode
import dev.taiphuong.motif.core.render.code.compose.text
import dev.taiphuong.motif.domain.design.blocks.PlacedBlock
import kotlin.math.roundToInt

private const val NARROWEST_LARGE_RING = 200f
private const val GAUGE_WIDTH = 220f
private const val GAUGE_HEIGHT = 122f
private const val CAPTION_HEIGHT = 24f

internal fun ringCode(placed: PlacedBlock, large: String, small: String): BlockCode {
    val frame = placed.frame
    return if (frame.width < NARROWEST_LARGE_RING) {
        ringCode("SmallRing", placed, size = minOf(frame.width, placed.heightAboveCaption()), small)
    } else {
        ringCode("Ring", placed, size = minOf(frame.width, frame.height), large)
    }
}

internal fun gaugeCode(placed: PlacedBlock): BlockCode {
    val width = placed.frame.width
    val isSmall = width < NARROWEST_LARGE_RING
    val scale = if (isSmall) minOf(width / GAUGE_WIDTH, placed.heightAboveCaption() / GAUGE_HEIGHT) else 1f
    return BlockCode(ringCall("Ring", placed, GAUGE_WIDTH * scale), gauge)
}

private fun ringCode(name: String, placed: PlacedBlock, size: Float, function: String): BlockCode =
    BlockCode(ringCall(name, placed, size), function, drawnRing)

private fun ringCall(name: String, placed: PlacedBlock, size: Float): String {
    val block = placed.block
    val caption = if (block.value(1).isEmpty()) "" else "${block.text(1)}, "
    return "$name(${block.value(0)}, ${caption}size = ${size.roundToInt()}.dp)"
}

private fun PlacedBlock.heightAboveCaption(): Float =
    if (block.value(1).isEmpty()) frame.height else frame.height - CAPTION_HEIGHT

private val drawnRing = """
private fun DrawScope.drawRing(percent: Int, color: Color, track: Color, lineWidth: Dp, cap: StrokeCap) {
    val line = lineWidth.toPx()
    val corner = Offset(line / 2, line / 2)
    val arcSize = Size(size.width - line, size.height - line)
    drawArc(track, 0f, 360f, useCenter = false, corner, arcSize, style = Stroke(line))
    drawArc(color, -90f, 3.6f * percent, useCenter = false, corner, arcSize, style = Stroke(line, cap = cap))
}
"""

internal val thinRing = largeRing(line = "lineWidth = 10.dp, StrokeCap.Round")
internal val thickRing = largeRing(line = "lineWidth = 26.dp, StrokeCap.Butt")
internal val smallThinRing = smallRing(line = "lineWidth = 8.dp, StrokeCap.Round")
internal val smallThickRing = smallRing(line = "lineWidth = 12.dp, StrokeCap.Butt")

private fun largeRing(line: String): String = $$"""
@Composable
private fun Ring(percent: Int, caption: String = "", size: Dp) {
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(size)) { drawRing(percent, Primary, TrackColor, $$line) }
        Column(Modifier.widthIn(max = size * 0.62f), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$percent%",
                color = TextColor,
                fontSize = (size.value * 0.22f).sp,
                fontWeight = FontWeight.Bold,
                lineHeight = (size.value * 0.26f).sp,
                maxLines = 1,
            )
            if (caption.isNotEmpty()) {
                Text(
                    text = caption,
                    color = QuietText,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 16.sp,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 2,
                )
            }
        }
    }
}
"""

private fun smallRing(line: String): String = $$"""
@Composable
private fun SmallRing(percent: Int, caption: String = "", size: Dp) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(size)) { drawRing(percent, Primary, TrackColor, $$line) }
            Text(
                text = "$percent%",
                color = TextColor,
                fontSize = (size.value * 0.22f).sp,
                fontWeight = FontWeight.Bold,
                lineHeight = (size.value * 0.26f).sp,
                maxLines = 1,
            )
        }
        if (caption.isNotEmpty()) {
            Text(
                text = caption,
                modifier = Modifier.padding(top = 6.dp),
                color = QuietText,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
            )
        }
    }
}
"""

private val gauge = $$"""
@Composable
private fun Ring(percent: Int, caption: String = "", size: Dp) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(width = size, height = size * 0.5545f), contentAlignment = Alignment.BottomCenter) {
            Canvas(Modifier.fillMaxSize()) { drawGauge(percent) }
            Text(
                text = "$percent%",
                color = TextColor,
                fontSize = (size.value * 0.18f).sp,
                fontWeight = FontWeight.Bold,
                lineHeight = (size.value * 0.2f).sp,
                maxLines = 1,
            )
        }
        if (caption.isNotEmpty()) {
            Text(
                text = caption,
                modifier = Modifier.padding(top = 6.dp),
                color = QuietText,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
            )
        }
    }
}

private fun DrawScope.drawGauge(percent: Int) {
    val line = size.width / 11
    val corner = Offset(line / 2, line / 2)
    val arcSize = Size(size.width - line, size.height * 2 - line * 2)
    val style = Stroke(line, cap = StrokeCap.Round)
    drawArc(TrackColor, 180f, 180f, useCenter = false, corner, arcSize, style = style)
    drawArc(Primary, 180f, 1.8f * percent, useCenter = false, corner, arcSize, style = style)
}
"""
