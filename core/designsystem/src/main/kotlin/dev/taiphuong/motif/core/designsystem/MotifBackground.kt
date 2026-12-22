package dev.taiphuong.motif.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.lerp

@Composable
fun MotifBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val tint = lerp(colors.background, colors.primary, 0.12f)
    val circle = colors.primary.copy(alpha = 0.2f)
    GlassBackdrop {
        Box(modifier = modifier.fillMaxSize()) {
            Box(
                Modifier
                    .fillMaxSize()
                    .glassSource()
                    .background(Brush.linearGradient(listOf(colors.background, tint, colors.background)))
                    .drawBehind {
                        drawCircle(
                            color = circle,
                            radius = size.minDimension * 0.35f,
                            center = Offset(size.width * 0.8f, size.height * 0.2f),
                        )
                        drawCircle(
                            color = circle,
                            radius = size.minDimension * 0.4f,
                            center = Offset(size.width * 0.15f, size.height * 0.6f),
                        )
                    },
            )
            content()
        }
    }
}
