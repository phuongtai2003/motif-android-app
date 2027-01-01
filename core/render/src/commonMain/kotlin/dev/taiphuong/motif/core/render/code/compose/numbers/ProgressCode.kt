package dev.taiphuong.motif.core.render.code.compose.numbers

import dev.taiphuong.motif.core.render.code.BlockCode
import dev.taiphuong.motif.core.render.code.compose.text
import dev.taiphuong.motif.domain.design.blocks.Block

internal fun progressCode(block: Block, vararg functions: String): BlockCode {
    val hasTexts = block.value(1).isNotEmpty() || block.value(2).isNotEmpty()
    val texts = if (hasTexts) ", ${block.text(1)}, ${block.text(2)}" else ""
    return BlockCode("Progress(${block.value(0)}$texts)", *functions)
}

internal val wavePath = """
private fun wavePath(start: Offset, width: Float, waveLength: Float, waveHeight: Float, turn: Float) = Path().apply {
    val steps = (width / 2).toInt().coerceAtLeast(1)
    for (step in 0..steps) {
        val x = width * step / steps
        val y = waveHeight * sin(2 * PI.toFloat() * (x / waveLength - turn))
        if (step == 0) moveTo(start.x, start.y + y) else lineTo(start.x + x, start.y + y)
    }
}
"""

internal val progressBar = progress(
    """
        Box(Modifier.fillMaxWidth().height(14.dp).background(TrackColor, ProgressCorners)) {
            val part = maxOf(percent / 100f, 0.02f)
            Box(Modifier.fillMaxWidth(part).fillMaxHeight().background(Primary, ProgressCorners))
        }
    """,
)

internal val progressInPieces = progress(
    """
        Row(Modifier.fillMaxWidth().height(16.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            repeat(8) { index ->
                val color = if (index * 100 < percent * 8) Primary else TrackColor
                Box(Modifier.weight(1f).fillMaxHeight().background(color, PieceCorners))
            }
        }
    """,
)

internal val progressWave = progress(
    """
        Canvas(Modifier.fillMaxWidth().height(16.dp)) {
            val line = 5.dp.toPx()
            val from = Offset(line / 2, center.y)
            val to = Offset(size.width - line / 2, center.y)
            val waveWidth = maxOf((size.width - line) * percent / 100 - line / 2, 1f)
            val rest = Offset(from.x + waveWidth + 12.dp.toPx(), center.y)
            val wave = wavePath(from, waveWidth, waveLength = 26.dp.toPx(), waveHeight = 4.5.dp.toPx(), turn = 0f)
            if (rest.x < to.x) drawLine(TrackColor, rest, to, line, StrokeCap.Round)
            drawPath(wave, Primary, style = Stroke(line, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    """,
)

private fun progress(bar: String): String = """
@Composable
private fun Progress(percent: Int, start: String = "", end: String = "") {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (start.isNotEmpty() || end.isNotEmpty()) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = start,
                    modifier = Modifier.weight(1f),
                    color = TextColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 18.sp,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1,
                )
                Text(
                    text = end,
                    modifier = Modifier.weight(1f),
                    color = QuietText,
                    fontSize = 13.sp,
                    textAlign = TextAlign.End,
                    lineHeight = 18.sp,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1,
                )
            }
        }
        ${bar.trim()}
    }
}
"""
