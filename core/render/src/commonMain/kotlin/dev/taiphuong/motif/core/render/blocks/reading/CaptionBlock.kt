package dev.taiphuong.motif.core.render.blocks.reading

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.taiphuong.motif.core.render.blocks.BlockColors
import dev.taiphuong.motif.core.render.blocks.BlockText
import dev.taiphuong.motif.core.render.blocks.BlockTextStyle
import dev.taiphuong.motif.core.render.part
import dev.taiphuong.motif.domain.design.blocks.Block
import dev.taiphuong.motif.domain.design.blocks.BlockLook

internal val CapitalsStyle = BlockTextStyle.SmallBold.copy(fontSize = 11.5.sp, letterSpacing = 1.1.sp)
internal val ChipPadding = 12.dp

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
internal fun CaptionChip(text: String, colors: BlockColors, style: TextStyle = BlockTextStyle.SmallBold) {
    Box(
        Modifier
            .part("accent")
            .background(colors.accent, CircleShape)
            .padding(horizontal = ChipPadding, vertical = 5.dp),
    ) {
        BlockText(text, style, colors.onAccent, colorToken = "accent")
    }
}
