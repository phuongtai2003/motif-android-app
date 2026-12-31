package dev.taiphuong.motif.core.render.blocks.reading

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.taiphuong.motif.core.render.blocks.BlockColors
import dev.taiphuong.motif.core.render.blocks.BlockText
import dev.taiphuong.motif.core.render.blocks.BlockTextStyle
import dev.taiphuong.motif.core.render.part
import dev.taiphuong.motif.domain.design.blocks.Block
import dev.taiphuong.motif.domain.design.blocks.BlockLook

private val CapitalsStyle = BlockTextStyle.SmallBold.copy(fontSize = 11.5.sp, letterSpacing = 1.1.sp)

@Composable
internal fun CaptionBlock(block: Block, look: BlockLook, colors: BlockColors) {
    val text = block.value(0)
    when (look) {
        BlockLook.CAPTION_CAPITALS -> BlockText(text.uppercase(), CapitalsStyle, colors.quiet, mostLines = 2)
        BlockLook.CAPTION_CHIP -> CaptionChip(text, colors)
        else -> BlockText(text, BlockTextStyle.Small, colors.quiet, mostLines = 2)
    }
}

@Composable
private fun CaptionChip(text: String, colors: BlockColors) {
    Box(
        Modifier
            .part("accent")
            .background(colors.accent, CircleShape)
            .padding(horizontal = 12.dp, vertical = 5.dp),
    ) {
        BlockText(text, BlockTextStyle.SmallBold, colors.onAccent, colorToken = "accent")
    }
}
