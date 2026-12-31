package dev.taiphuong.motif.core.render.blocks

import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.render.DesignTokens
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

internal val SmallRadius = 20.dp
private val ThinnestOutline = 1.5.dp
private const val PETALS = 9
private const val PETAL_DEPTH = 0.1f
private const val FLOWER_POINTS = 180

internal fun DesignTokens.shape(largestRadius: Dp = SmallRadius, part: Float = 1f): RoundedCornerShape =
    RoundedCornerShape(minOf(radius * part, largestRadius))

internal fun Modifier.outline(tokens: DesignTokens, color: Color, shape: Shape): Modifier =
    border(if (tokens.borderWidth > 0.dp) tokens.borderWidth else ThinnestOutline, color, shape)

internal fun Modifier.borderOfDesign(tokens: DesignTokens, color: Color, shape: Shape): Modifier =
    if (tokens.borderWidth > 0.dp) border(tokens.borderWidth, color, shape) else this

internal object FlowerShape : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val center = Offset(size.width / 2, size.height / 2)
        val largestRadius = min(size.width, size.height) / 2
        val points = (0 until FLOWER_POINTS).map { index ->
            val angle = 2 * PI.toFloat() * index / FLOWER_POINTS
            val radius = largestRadius * (1 - PETAL_DEPTH + PETAL_DEPTH * cos(PETALS * angle))
            center + Offset(x = radius * sin(angle), y = -radius * cos(angle))
        }
        return Outline.Generic(pathThrough(points).apply { close() })
    }
}

internal fun pathThrough(points: List<Offset>): Path = Path().apply {
    moveTo(points.first().x, points.first().y)
    points.drop(1).forEach { lineTo(it.x, it.y) }
}

internal fun wavePath(
    start: Offset,
    width: Float,
    waveLength: Float,
    waveHeight: Float,
    turn: Float = 0f,
): Path {
    val steps = (width / 2).toInt().coerceAtLeast(1)
    return pathThrough(
        (0..steps).map { step ->
            val x = width * step / steps
            start + Offset(x, waveHeight * sin(2 * PI.toFloat() * (x / waveLength - turn)))
        },
    )
}
