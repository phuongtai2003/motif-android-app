package dev.taiphuong.motif.core.render.code.compose.touching

import dev.taiphuong.motif.core.render.code.BlockCode
import dev.taiphuong.motif.core.render.code.compose.text
import dev.taiphuong.motif.domain.design.blocks.Block

internal fun loaderCode(block: Block, vararg functions: String): BlockCode =
    BlockCode("Loader(${block.text(0)})", *functions)

internal val loaderRing = loader(
    """
        Canvas(Modifier.size(68.dp)) {
            val line = 9.dp.toPx()
            val corner = Offset(line / 2, line / 2)
            val arcSize = Size(size.width - line, size.height - line)
            val style = Stroke(line, cap = StrokeCap.Round)
            drawArc(TrackColor, 0f, 360f, useCenter = false, corner, arcSize, style = style)
            drawArc(Primary, time * 360 - 90, 100f, useCenter = false, corner, arcSize, style = style)
        }
    """,
)

internal val loaderDots = loader(
    """
        Canvas(Modifier.size(width = 74.dp, height = 34.dp)) {
            repeat(3) { index ->
                val jump = sin((time - index * 0.15f) * 2 * PI.toFloat()).coerceAtLeast(0f)
                val middle = Offset(x = (9 + index * 28).dp.toPx(), y = center.y - jump * 10.dp.toPx())
                drawCircle(Primary, radius = 9.dp.toPx(), center = middle)
            }
        }
    """,
)

internal val loaderWave = loader(
    """
        Canvas(Modifier.fillMaxWidth().height(34.dp)) {
            val line = 7.dp.toPx()
            val start = Offset(line, center.y)
            val width = size.width - 2 * line
            val wave = wavePath(start, width, waveLength = 44.dp.toPx(), waveHeight = 9.dp.toPx(), turn = time)
            drawPath(wave, Primary, style = Stroke(line, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    """,
)

private fun loader(picture: String): String = """
@Composable
private fun Loader(text: String) {
    val time by rememberInfiniteTransition().animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing)),
    )
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ${picture.trim()}
        Text(
            text = text,
            color = TextColor,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp,
            overflow = TextOverflow.Ellipsis,
            maxLines = 2,
        )
    }
}
"""
