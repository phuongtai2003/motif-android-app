package dev.taiphuong.motif.core.render

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

val LocalHighlightedToken = compositionLocalOf<String?> { null }

@Composable
fun Modifier.part(vararg tokens: String): Modifier {
    val active = LocalHighlightedToken.current
    val scale = LocalDesignScale.current
    if (active == null || active !in tokens) return this
    return drawWithContent {
        drawContent()
        drawRect(
            color = Color.Magenta,
            style = Stroke(
                width = 2.dp.toPx() / scale,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f)),
            ),
        )
    }
}
