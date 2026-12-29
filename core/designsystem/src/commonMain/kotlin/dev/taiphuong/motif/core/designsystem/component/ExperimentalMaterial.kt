@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package dev.taiphuong.motif.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.toPath
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Shape
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.RoundedPolygon
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.roundToInt

private const val STICKER_TILT_DEGREES = -12
private const val FLAT_AMPLITUDE = 0f
private const val WAVE_AMPLITUDE = 1f

enum class StickerShape { COOKIE, CLOVER, BURST, GHOST }

@Composable
fun stickerShape(shape: StickerShape): Shape {
    val polygon = when (shape) {
        StickerShape.COOKIE -> MaterialShapes.Cookie9Sided
        StickerShape.CLOVER -> MaterialShapes.Clover4Leaf
        StickerShape.BURST -> MaterialShapes.SoftBurst
        StickerShape.GHOST -> MaterialShapes.Ghostish
    }
    return polygon.toShape(startAngle = polygon.stickerAngle())
}

@Composable
internal fun circleToCookieShape(cookieFraction: Float): Shape {
    val morph = remember { Morph(MaterialShapes.Circle, MaterialShapes.Cookie9Sided) }
    return remember(cookieFraction) {
        GenericShape { size, _ ->
            addPath(morph.toPath(cookieFraction, startAngle = MaterialShapes.Cookie9Sided.stickerAngle()))
            transform(Matrix().apply { scale(size.width, size.height) })
            translate(size.center - getBounds().center)
        }
    }
}

@Composable
fun Sticker(shape: StickerShape, color: Color, modifier: Modifier = Modifier) {
    Box(modifier.background(color, stickerShape(shape)))
}

@Composable
fun MotifLoadingIndicator(modifier: Modifier = Modifier) {
    LoadingIndicator(modifier)
}

@Composable
fun MotifProgressBar(fraction: Float, isWaving: Boolean, modifier: Modifier = Modifier) {
    val amplitude = if (isWaving) WAVE_AMPLITUDE else FLAT_AMPLITUDE
    LinearWavyProgressIndicator(
        progress = { fraction },
        modifier = modifier,
        color = MaterialTheme.colorScheme.primary,
        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
        amplitude = { amplitude },
    )
}

@Composable
fun MotifBusyProgressBar(modifier: Modifier = Modifier) {
    LinearWavyProgressIndicator(
        modifier = modifier,
        color = MaterialTheme.colorScheme.primary,
        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
    )
}

private fun RoundedPolygon.stickerAngle(): Int = firstPointAngle() + STICKER_TILT_DEGREES

private fun RoundedPolygon.firstPointAngle(): Int {
    val firstPoint = cubics.first()
    val radians = atan2(firstPoint.anchor0Y - centerY, firstPoint.anchor0X - centerX)
    return (radians * 180 / PI).roundToInt()
}
