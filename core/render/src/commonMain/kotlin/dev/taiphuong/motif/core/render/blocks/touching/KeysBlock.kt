package dev.taiphuong.motif.core.render.blocks.touching

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.taiphuong.motif.core.render.DesignTokens
import dev.taiphuong.motif.core.render.blocks.BlockColors
import dev.taiphuong.motif.core.render.blocks.BlockText
import dev.taiphuong.motif.core.render.blocks.BlockTextStyle
import dev.taiphuong.motif.core.render.blocks.borderOfDesign
import dev.taiphuong.motif.core.render.blocks.outline
import dev.taiphuong.motif.core.render.blocks.pressable
import dev.taiphuong.motif.core.render.blocks.shape
import dev.taiphuong.motif.core.render.part
import dev.taiphuong.motif.domain.design.blocks.Block
import dev.taiphuong.motif.domain.design.blocks.BlockLook

private const val LONGEST_LARGE_KEY = 3
private val LargestRadius = 24.dp
private val LargeKeyStyle = BlockTextStyle.Subheading.copy(fontSize = 22.sp, lineHeight = 28.sp)
private val SmallKeyStyle = BlockTextStyle.Subheading.copy(fontSize = 14.sp, lineHeight = 17.sp)

@Composable
internal fun KeysBlock(block: Block, look: BlockLook, tokens: DesignTokens, colors: BlockColors) {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        block.lines.forEach { row ->
            Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { key -> Key(key, look, tokens, colors, Modifier.weight(1f).fillMaxHeight()) }
            }
        }
    }
}

@Composable
private fun Key(text: String, look: BlockLook, tokens: DesignTokens, colors: BlockColors, modifier: Modifier) {
    if (text.isEmpty()) return Spacer(modifier)
    Box(
        modifier = modifier.pressable(tokens).keyShape(look, tokens, colors),
        contentAlignment = Alignment.Center,
    ) {
        BlockText(
            text = text,
            style = if (text.length > LONGEST_LARGE_KEY) SmallKeyStyle else LargeKeyStyle,
            color = when (look) {
                BlockLook.KEYS_ROUND -> colors.onAccent
                BlockLook.KEYS_OUTLINED -> colors.text
                else -> colors.textOnFill
            },
            modifier = Modifier.padding(horizontal = 6.dp),
            mostLines = 2,
            align = TextAlign.Center,
            colorToken = if (look == BlockLook.KEYS_ROUND) "accent" else "text",
        )
    }
}

@Composable
private fun Modifier.keyShape(look: BlockLook, tokens: DesignTokens, colors: BlockColors): Modifier {
    val shape = if (look == BlockLook.KEYS_ROUND) CircleShape else tokens.shape(LargestRadius)
    return when (look) {
        BlockLook.KEYS_OUTLINED -> part("radius", "borderWidth").outline(tokens, colors.text, shape)

        BlockLook.KEYS_ROUND ->
            part("accent", "borderWidth")
                .background(colors.accent, shape)
                .borderOfDesign(tokens, colors.text, shape)

        else ->
            part("surface", "surfaceAlpha", "radius", "borderWidth")
                .background(colors.fill, shape)
                .borderOfDesign(tokens, colors.text, shape)
    }
}
