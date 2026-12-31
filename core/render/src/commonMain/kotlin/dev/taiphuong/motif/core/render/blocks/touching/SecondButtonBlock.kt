package dev.taiphuong.motif.core.render.blocks.touching

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.taiphuong.motif.core.render.DesignTokens
import dev.taiphuong.motif.core.render.blocks.BlockColors
import dev.taiphuong.motif.core.render.blocks.BlockText
import dev.taiphuong.motif.core.render.blocks.BlockTextStyle
import dev.taiphuong.motif.core.render.blocks.borderOfDesign
import dev.taiphuong.motif.core.render.blocks.pressable
import dev.taiphuong.motif.core.render.blocks.shape
import dev.taiphuong.motif.core.render.part
import dev.taiphuong.motif.domain.design.blocks.Block
import dev.taiphuong.motif.domain.design.blocks.BlockLook

private val LargestRadius = 29.dp
private val SecondButtonStyle = BlockTextStyle.Button.copy(fontSize = 15.sp)

@Composable
internal fun SecondButtonBlock(block: Block, look: BlockLook, tokens: DesignTokens, colors: BlockColors) {
    val shape = tokens.shape(LargestRadius)
    val isSoft = look == BlockLook.SECOND_BUTTON_SOFT
    Box(
        modifier = Modifier
            .fillMaxSize()
            .pressable(tokens)
            .then(
                if (isSoft) {
                    Modifier
                        .part("surface", "surfaceAlpha", "radius", "borderWidth")
                        .background(colors.fill, shape)
                        .borderOfDesign(tokens, colors.text, shape)
                } else {
                    Modifier
                },
            )
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        BlockText(
            text = block.value(0),
            style = if (isSoft) {
                SecondButtonStyle
            } else {
                SecondButtonStyle.copy(textDecoration = TextDecoration.Underline)
            },
            color = if (isSoft) colors.textOnFill else colors.text,
        )
    }
}
