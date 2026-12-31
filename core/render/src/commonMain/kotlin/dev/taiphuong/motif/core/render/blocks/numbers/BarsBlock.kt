package dev.taiphuong.motif.core.render.blocks.numbers

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.render.DesignTokens
import dev.taiphuong.motif.core.render.blocks.BlockColors
import dev.taiphuong.motif.core.render.blocks.borderOfDesign
import dev.taiphuong.motif.core.render.part
import dev.taiphuong.motif.domain.design.blocks.Block
import dev.taiphuong.motif.domain.design.blocks.BlockLook

private const val LOWEST_BAR = 0.05f
private val WidestBar = 64.dp
private val SlimBar = 12.dp

@Composable
internal fun BarsBlock(block: Block, look: BlockLook, tokens: DesignTokens, colors: BlockColors) {
    val heights = barHeights(block.lines.first().map { it.toFloat() })
    val highest = heights.indexOf(heights.max())
    val gap = when (look) {
        BlockLook.BARS_STEPS -> 0.dp
        BlockLook.BARS_SLIM -> 4.dp
        else -> 8.dp
    }
    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(gap, Alignment.CenterHorizontally),
    ) {
        heights.forEachIndexed { index, height ->
            Box(
                modifier = Modifier.weight(1f, fill = false).width(WidestBar).fillMaxHeight(),
                contentAlignment = Alignment.BottomCenter,
            ) {
                when (look) {
                    BlockLook.BARS_SLIM -> SlimBar(height, colors)
                    BlockLook.BARS_STEPS -> Step(height, isStronger = index % 2 == 0, colors)
                    else -> SolidBar(height, isHighest = index == highest, tokens, colors)
                }
            }
        }
    }
}

private fun barHeights(numbers: List<Float>): List<Float> {
    val ground = minOf(numbers.min(), 0f)
    val span = numbers.max() - ground
    return numbers.map { number -> if (span > 0) maxOf((number - ground) / span, LOWEST_BAR) else LOWEST_BAR }
}

@Composable
private fun SlimBar(height: Float, colors: BlockColors) {
    Box(Modifier.width(SlimBar).fillMaxHeight().background(colors.track, CircleShape))
    Box(
        Modifier
            .width(SlimBar)
            .fillMaxHeight(height)
            .part("primary")
            .background(colors.primary, CircleShape),
    )
}

@Composable
private fun Step(height: Float, isStronger: Boolean, colors: BlockColors) {
    Box(
        Modifier
            .fillMaxWidth()
            .fillMaxHeight(height)
            .part("primary")
            .background(colors.primary.copy(alpha = if (isStronger) 1f else 0.78f)),
    )
}

@Composable
private fun SolidBar(height: Float, isHighest: Boolean, tokens: DesignTokens, colors: BlockColors) {
    val radius = minOf(tokens.radius / 2, 12.dp)
    val shape = RoundedCornerShape(topStart = radius, topEnd = radius)
    Box(
        Modifier
            .fillMaxWidth()
            .fillMaxHeight(height)
            .part(if (isHighest) "primary" else "accent", "radius", "borderWidth")
            .background(if (isHighest) colors.primary else colors.accent, shape)
            .borderOfDesign(tokens, colors.text, shape),
    )
}
