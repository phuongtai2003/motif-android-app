package dev.taiphuong.motif.core.render.blocks.reading

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.render.DesignTokens
import dev.taiphuong.motif.core.render.blocks.BlockColors
import dev.taiphuong.motif.core.render.blocks.BlockText
import dev.taiphuong.motif.core.render.blocks.BlockTextStyle
import dev.taiphuong.motif.core.render.blocks.shape
import dev.taiphuong.motif.core.render.part
import dev.taiphuong.motif.domain.design.blocks.Block
import dev.taiphuong.motif.domain.design.blocks.BlockLook

@Composable
internal fun HeadingBlock(block: Block, look: BlockLook, tokens: DesignTokens, colors: BlockColors) {
    when (look) {
        BlockLook.HEADING_MARKER -> MarkedHeading(block.value(0), tokens, colors)

        BlockLook.HEADING_COLORED ->
            BlockText(block.value(0), BlockTextStyle.Heading, colors.strong, mostLines = 3, colorToken = "primary")

        else -> BlockText(block.value(0), BlockTextStyle.Heading, colors.text, mostLines = 3)
    }
}

@Composable
private fun MarkedHeading(text: String, tokens: DesignTokens, colors: BlockColors) {
    Box(
        Modifier
            .part("primary", "radius")
            .background(colors.primary, tokens.shape())
            .padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
        BlockText(text, BlockTextStyle.Heading, colors.onPrimary, mostLines = 2, colorToken = "primary")
    }
}
