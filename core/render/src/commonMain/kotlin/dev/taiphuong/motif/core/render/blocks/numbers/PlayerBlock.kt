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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.render.DesignTokens
import dev.taiphuong.motif.core.render.blocks.BlockColors
import dev.taiphuong.motif.core.render.blocks.BlockText
import dev.taiphuong.motif.core.render.blocks.BlockTextStyle
import dev.taiphuong.motif.core.render.blocks.pathThrough
import dev.taiphuong.motif.core.render.blocks.pressable
import dev.taiphuong.motif.core.render.part
import dev.taiphuong.motif.domain.design.blocks.Block
import dev.taiphuong.motif.domain.design.blocks.BlockLook

private const val SHORTEST_BAR = 0.02f
private val soundHeights = listOf(
    0.3f, 0.55f, 0.9f, 0.45f, 0.7f, 1f, 0.6f, 0.35f, 0.8f, 0.5f, 0.95f, 0.65f,
    0.4f, 0.75f, 0.3f, 0.85f, 0.55f, 0.7f, 0.4f, 0.6f, 0.9f, 0.35f, 0.5f, 0.3f,
)

@Composable
internal fun PlayerBlock(block: Block, look: BlockLook, tokens: DesignTokens, colors: BlockColors) {
    val part = block.value(0).toInt() / 100f
    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PlayButton(block, tokens, colors)
        Column(Modifier.weight(1f)) {
            if (look == BlockLook.PLAYER_SOUND) SoundWave(part, colors) else PlayerBar(part, colors)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                BlockText(block.value(1), BlockTextStyle.Small, colors.quiet)
                BlockText(block.value(2), BlockTextStyle.Small, colors.quiet)
            }
        }
    }
}

@Composable
private fun PlayButton(block: Block, tokens: DesignTokens, colors: BlockColors) {
    var isPlaying by remember(block) { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .size(60.dp)
            .pressable(tokens) { isPlaying = !isPlaying }
            .semantics { contentDescription = if (isPlaying) "Pause" else "Play" }
            .part("primary")
            .background(colors.primary, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(22.dp)) { if (isPlaying) drawPause(colors.onPrimary) else drawPlay(colors.onPrimary) }
    }
}

private fun DrawScope.drawPlay(color: Color) {
    val corners = listOf(
        Offset(size.width * 0.18f, 0f),
        Offset(size.width, size.height / 2),
        Offset(size.width * 0.18f, size.height),
    )
    drawPath(pathThrough(corners).apply { close() }, color)
}

private fun DrawScope.drawPause(color: Color) {
    val bar = Size(size.width * 0.26f, size.height)
    drawRect(color, Offset(size.width * 0.12f, 0f), bar)
    drawRect(color, Offset(size.width * 0.62f, 0f), bar)
}

@Composable
private fun PlayerBar(part: Float, colors: BlockColors) {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 13.dp)
            .height(8.dp)
            .background(colors.track, CircleShape),
    ) {
        Box(
            Modifier
                .fillMaxWidth(maxOf(part, SHORTEST_BAR))
                .fillMaxHeight()
                .part("primary")
                .background(colors.primary, CircleShape),
        )
    }
}

@Composable
private fun SoundWave(part: Float, colors: BlockColors) {
    Row(
        modifier = Modifier.fillMaxWidth().height(34.dp).part("primary"),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        soundHeights.forEachIndexed { index, height ->
            val isPlayed = index < part * soundHeights.size
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxHeight(height)
                    .background(if (isPlayed) colors.primary else colors.text.copy(alpha = 0.25f), CircleShape),
            )
        }
    }
}
