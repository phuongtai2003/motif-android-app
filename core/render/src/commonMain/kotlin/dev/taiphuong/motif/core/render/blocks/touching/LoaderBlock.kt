package dev.taiphuong.motif.core.render.blocks.touching

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.render.LocalDesignMoves
import dev.taiphuong.motif.core.render.blocks.BlockColors
import dev.taiphuong.motif.core.render.blocks.BlockText
import dev.taiphuong.motif.core.render.blocks.BlockTextStyle
import dev.taiphuong.motif.core.render.blocks.wavePath
import dev.taiphuong.motif.core.render.part
import dev.taiphuong.motif.domain.design.blocks.Block
import dev.taiphuong.motif.domain.design.blocks.BlockLook
import kotlin.math.PI
import kotlin.math.sin

private const val TURN_MILLIS = 1400
private const val STILL_TIME = 0.4f
private const val DOTS = 3
private const val FULL_TURN = 2 * PI.toFloat()

@Composable
internal fun LoaderBlock(block: Block, look: BlockLook, colors: BlockColors) {
    val time = if (LocalDesignMoves.current) movingTime() else remember { mutableFloatStateOf(STILL_TIME) }
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        when (look) {
            BlockLook.LOADER_DOTS -> JumpingDots(time, colors)
            BlockLook.LOADER_WAVE -> MovingWave(time, colors)
            else -> TurningRing(time, colors)
        }
        BlockText(block.value(0), BlockTextStyle.RowTitle, colors.text, mostLines = 2, align = TextAlign.Center)
    }
}

@Composable
private fun movingTime(): State<Float> = rememberInfiniteTransition(label = "loader").animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(tween(TURN_MILLIS, easing = LinearEasing)),
    label = "time",
)

@Composable
private fun TurningRing(time: State<Float>, colors: BlockColors) {
    Canvas(Modifier.size(68.dp).part("primary")) {
        val line = 9.dp.toPx()
        val corner = Offset(line / 2, line / 2)
        val arcSize = Size(size.width - line, size.height - line)
        val startAngle = time.value * 360 - 90
        val style = Stroke(line, cap = StrokeCap.Round)
        drawArc(colors.track, 0f, 360f, useCenter = false, corner, arcSize, style = style)
        drawArc(colors.primary, startAngle, 100f, useCenter = false, corner, arcSize, style = style)
    }
}

@Composable
private fun JumpingDots(time: State<Float>, colors: BlockColors) {
    Canvas(Modifier.size(74.dp, 34.dp).part("primary")) {
        repeat(DOTS) { index ->
            val jump = sin((time.value - index * 0.15f) * FULL_TURN).coerceAtLeast(0f)
            val x = 9.dp.toPx() + index * 28.dp.toPx()
            drawCircle(colors.primary, radius = 9.dp.toPx(), center = Offset(x, center.y - jump * 10.dp.toPx()))
        }
    }
}

@Composable
private fun MovingWave(time: State<Float>, colors: BlockColors) {
    Canvas(Modifier.fillMaxWidth().height(34.dp).part("primary")) {
        val line = 7.dp.toPx()
        drawPath(
            path = wavePath(
                start = Offset(line, center.y),
                width = size.width - 2 * line,
                waveLength = 44.dp.toPx(),
                waveHeight = 9.dp.toPx(),
                turn = time.value,
            ),
            color = colors.primary,
            style = Stroke(line, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}
