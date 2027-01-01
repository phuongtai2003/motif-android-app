package dev.taiphuong.motif.core.render.code.compose.numbers

import dev.taiphuong.motif.core.render.code.BlockCode
import dev.taiphuong.motif.domain.design.blocks.PlacedBlock
import kotlin.math.roundToInt

internal fun curveCode(placed: PlacedBlock, vararg functions: String): BlockCode = BlockCode(
    "Curve(${placed.block.numbersInKotlin()}, height = ${placed.frame.height.roundToInt()}.dp)",
    *functions,
    pointsOfCurve,
)

private val pointsOfCurve = """
private fun DrawScope.pointsOf(numbers: FloatArray): List<Offset> {
    val lowest = numbers.min()
    val span = numbers.max() - lowest
    val room = 8.dp.toPx()
    return numbers.mapIndexed { index, number ->
        val part = if (span > 0) (number - lowest) / span * 0.92f else 0f
        Offset(
            x = room + (size.width - 2 * room) * index / numbers.lastIndex,
            y = room + (size.height - 2 * room) * (1 - part),
        )
    }
}
"""

internal val smoothPath = """
private fun smoothPathThrough(points: List<Offset>) = Path().apply {
    moveTo(points.first().x, points.first().y)
    points.zipWithNext().forEach { (from, to) ->
        val middle = (from.x + to.x) / 2
        cubicTo(middle, from.y, middle, to.y, to.x, to.y)
    }
}
"""

internal val curveLine = """
@Composable
private fun Curve(vararg numbers: Float, height: Dp) {
    Canvas(Modifier.fillMaxWidth().height(height)) {
        val stroke = Stroke(5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawPath(smoothPathThrough(pointsOf(numbers)), Primary, style = stroke)
    }
}
"""

internal val curveWithArea = """
@Composable
private fun Curve(vararg numbers: Float, height: Dp) {
    Canvas(Modifier.fillMaxWidth().height(height)) {
        val points = pointsOf(numbers)
        val area = smoothPathThrough(points).apply {
            lineTo(points.last().x, size.height)
            lineTo(points.first().x, size.height)
            close()
        }
        val stroke = Stroke(5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawPath(area, Brush.verticalGradient(listOf(Accent.copy(alpha = 0.75f), Accent.copy(alpha = 0.12f))))
        drawPath(smoothPathThrough(points), Primary, style = stroke)
    }
}
"""

internal val curveWithDots = """
@Composable
private fun Curve(vararg numbers: Float, height: Dp) {
    Canvas(Modifier.fillMaxWidth().height(height)) {
        val points = pointsOf(numbers)
        points.zipWithNext().forEach { (from, to) ->
            drawLine(LineColor, from, to, strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
        }
        points.forEach { point -> drawCircle(Primary, radius = 7.dp.toPx(), center = point) }
    }
}
"""
