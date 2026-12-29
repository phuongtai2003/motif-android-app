package dev.taiphuong.motif.core.designsystem.component

import androidx.compose.foundation.Canvas
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer

private val CloudGrid = Size(width = 9f, height = 20f)
private val FadeSteps = listOf(1f, 0.87f, 0.47f, 0.12f, 0f)

private class Cloud(val color: Color, val center: Offset, val radius: Float)

@Composable
fun ColorClouds(modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Canvas(modifier.keptAsPicture()) {
        drawRect(colors.background)
        scale(size.width / CloudGrid.width, size.height / CloudGrid.height, pivot = Offset.Zero) {
            colors.clouds().forEach { cloud -> drawCloud(cloud) }
        }
    }
}

private fun Modifier.keptAsPicture(): Modifier =
    graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }

private fun ColorScheme.clouds(): List<Cloud> = listOf(
    Cloud(tertiaryContainer, center = Offset(0f, 2.5f), radius = 8.5f),
    Cloud(tertiaryContainer, center = Offset(1f, 20f), radius = 8.5f),
    Cloud(primaryContainer, center = Offset(9.5f, 9f), radius = 7f),
    Cloud(secondaryContainer, center = Offset(9f, 1f), radius = 8.5f),
    Cloud(secondaryContainer, center = Offset(0f, 11f), radius = 8.5f),
    Cloud(secondaryContainer, center = Offset(9f, 18f), radius = 8.5f),
)

private fun DrawScope.drawCloud(cloud: Cloud) {
    val fadingColor = Brush.radialGradient(
        colors = FadeSteps.map { alpha -> cloud.color.copy(alpha = alpha) },
        center = cloud.center,
        radius = cloud.radius,
    )
    drawCircle(fadingColor, cloud.radius, cloud.center)
}
