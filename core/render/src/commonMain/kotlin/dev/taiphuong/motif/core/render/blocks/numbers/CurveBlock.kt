package dev.taiphuong.motif.core.render.blocks.numbers

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.render.blocks.BlockColors
import dev.taiphuong.motif.core.render.blocks.pathThrough
import dev.taiphuong.motif.core.render.part
import dev.taiphuong.motif.domain.design.blocks.Block
import dev.taiphuong.motif.domain.design.blocks.BlockLook

private const val HIGHEST_POINT = 0.92f
private val RoomForStroke = 8.dp

@Composable
internal fun CurveBlock(block: Block, look: BlockLook, colors: BlockColors) {
    val numbers = block.lines.first().map { it.toFloat() }
    val token = if (look == BlockLook.CURVE_AREA) arrayOf("primary", "accent") else arrayOf("primary")
    Canvas(Modifier.fillMaxSize().part(*token)) {
        val points = pointsOf(numbers)
        if (look == BlockLook.CURVE_DOTS) {
            drawPath(pathThrough(points), colors.line, style = roundStroke(2.dp))
            points.forEach { drawCircle(colors.primary, radius = 7.dp.toPx(), center = it) }
        } else {
            if (look == BlockLook.CURVE_AREA) drawAreaBelow(points, colors.accent)
            drawPath(smoothPathThrough(points), colors.primary, style = roundStroke(5.dp))
        }
    }
}

private fun DrawScope.pointsOf(numbers: List<Float>): List<Offset> {
    val lowest = numbers.min()
    val span = numbers.max() - lowest
    val room = RoomForStroke.toPx()
    val width = size.width - 2 * room
    val height = size.height - 2 * room
    return numbers.mapIndexed { index, number ->
        val part = if (span > 0) (number - lowest) / span * HIGHEST_POINT else 0f
        Offset(x = room + width * index / numbers.lastIndex, y = room + height * (1 - part))
    }
}

private fun smoothPathThrough(points: List<Offset>): Path = Path().apply {
    moveTo(points.first().x, points.first().y)
    points.zipWithNext { from, to ->
        val middle = (from.x + to.x) / 2
        cubicTo(middle, from.y, middle, to.y, to.x, to.y)
    }
}

private fun DrawScope.drawAreaBelow(points: List<Offset>, color: Color) {
    val area = smoothPathThrough(points).apply {
        lineTo(points.last().x, size.height)
        lineTo(points.first().x, size.height)
        close()
    }
    drawPath(area, Brush.verticalGradient(listOf(color.copy(alpha = 0.75f), color.copy(alpha = 0.12f))))
}

private fun DrawScope.roundStroke(width: Dp): Stroke =
    Stroke(width.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
