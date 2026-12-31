package dev.taiphuong.motif.core.render.blocks.reading

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.render.DesignTokens
import dev.taiphuong.motif.core.render.blocks.BlockColors
import dev.taiphuong.motif.core.render.blocks.BlockText
import dev.taiphuong.motif.core.render.blocks.BlockTextStyle
import dev.taiphuong.motif.core.render.blocks.outline
import dev.taiphuong.motif.core.render.blocks.shape
import dev.taiphuong.motif.core.render.part
import dev.taiphuong.motif.domain.design.blocks.Block
import dev.taiphuong.motif.domain.design.blocks.BlockLook

private val LargestTagRadius = 16.dp

@Composable
internal fun TagsBlock(block: Block, look: BlockLook, tokens: DesignTokens, colors: BlockColors) {
    FlowRow(
        modifier = Modifier.fillMaxWidth().wrapContentHeight(Alignment.Top, unbounded = true),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        block.lines.first().forEach { word -> Tag(word, look, tokens, colors) }
    }
}

@Composable
private fun Tag(word: String, look: BlockLook, tokens: DesignTokens, colors: BlockColors) {
    val shape = tokens.shape(LargestTagRadius)
    val isFilled = look == BlockLook.TAGS_FILLED
    Box(
        Modifier
            .then(
                if (isFilled) {
                    Modifier.part("accent", "radius").background(colors.accent, shape)
                } else {
                    Modifier.part("borderWidth", "radius").outline(tokens, colors.text, shape)
                },
            )
            .padding(horizontal = 12.dp, vertical = 7.dp),
    ) {
        BlockText(
            text = word,
            style = BlockTextStyle.SmallBold,
            color = if (isFilled) colors.onAccent else colors.text,
            colorToken = if (isFilled) "accent" else "text",
        )
    }
}
