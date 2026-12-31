package dev.taiphuong.motif.core.render.blocks.numbers

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.render.DesignTokens
import dev.taiphuong.motif.core.render.blocks.BlockColors
import dev.taiphuong.motif.core.render.blocks.BlockText
import dev.taiphuong.motif.core.render.blocks.BlockTextStyle
import dev.taiphuong.motif.core.render.blocks.shape
import dev.taiphuong.motif.core.render.blocks.wavePath
import dev.taiphuong.motif.core.render.part
import dev.taiphuong.motif.domain.design.blocks.Block
import dev.taiphuong.motif.domain.design.blocks.BlockLook
import kotlin.math.ceil

private const val PIECES = 8
private const val SHORTEST_BAR = 0.02f
private val LargestBarRadius = 7.dp

@Composable
internal fun ProgressBlock(block: Block, look: BlockLook, tokens: DesignTokens, colors: BlockColors) {
    val part = block.value(0).toInt() / 100f
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically)) {
        if (block.value(1).isNotEmpty() || block.value(2).isNotEmpty()) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BlockText(block.value(1), BlockTextStyle.SmallBold, colors.text, Modifier.weight(1f))
                BlockText(
                    text = block.value(2),
                    style = BlockTextStyle.Small,
                    color = colors.quiet,
                    modifier = Modifier.weight(1f),
                    align = TextAlign.End,
                )
            }
        }
        when (look) {
            BlockLook.PROGRESS_WAVE -> Wave(part, colors)
            BlockLook.PROGRESS_STEPS -> Pieces(part, tokens, colors)
            else -> Bar(part, tokens, colors)
        }
    }
}

@Composable
private fun Bar(part: Float, tokens: DesignTokens, colors: BlockColors) {
    val shape = tokens.shape(LargestBarRadius)
    Box(Modifier.fillMaxWidth().height(14.dp).part("radius").background(colors.track, shape)) {
        Box(
            Modifier
                .fillMaxWidth(maxOf(part, SHORTEST_BAR))
                .fillMaxHeight()
                .part("primary")
                .background(colors.primary, shape),
        )
    }
}

@Composable
private fun Pieces(part: Float, tokens: DesignTokens, colors: BlockColors) {
    val fullPieces = ceil(part * PIECES - 0.01f).toInt()
    val shape = tokens.shape(largestRadius = 8.dp, part = 0.3f)
    Row(Modifier.fillMaxWidth().height(16.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        repeat(PIECES) { index ->
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .part("primary", "radius")
                    .background(if (index < fullPieces) colors.primary else colors.track, shape),
            )
        }
    }
}

@Composable
private fun Wave(part: Float, colors: BlockColors) {
    Canvas(Modifier.fillMaxWidth().height(16.dp).part("primary")) {
        val line = 5.dp.toPx()
        val middle = size.height / 2
        val waveWidth = maxOf((size.width - line) * part - line / 2, 1f)
        val end = Offset(size.width - line / 2, middle)
        val restStart = Offset(line / 2 + waveWidth + 12.dp.toPx(), middle)
        if (restStart.x < end.x) drawLine(colors.track, restStart, end, line, StrokeCap.Round)
        drawPath(
            path = wavePath(
                start = Offset(line / 2, middle),
                width = waveWidth,
                waveLength = 26.dp.toPx(),
                waveHeight = 4.5.dp.toPx(),
            ),
            color = colors.primary,
            style = Stroke(line, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}
