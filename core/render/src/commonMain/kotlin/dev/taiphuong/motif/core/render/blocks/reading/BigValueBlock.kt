package dev.taiphuong.motif.core.render.blocks.reading

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.taiphuong.motif.core.render.DesignTokens
import dev.taiphuong.motif.core.render.blocks.BlockColors
import dev.taiphuong.motif.core.render.blocks.BlockText
import dev.taiphuong.motif.core.render.blocks.BlockTextStyle
import dev.taiphuong.motif.core.render.blocks.borderOfDesign
import dev.taiphuong.motif.core.render.blocks.shape
import dev.taiphuong.motif.core.render.part
import dev.taiphuong.motif.domain.design.blocks.Block
import dev.taiphuong.motif.domain.design.blocks.BlockLook
import dev.taiphuong.motif.domain.design.blocks.CountLines
import dev.taiphuong.motif.domain.design.blocks.bigValueSize

private const val LINE_HEIGHT = 1.18f
private const val LETTER_SPACING = -1 / 45f
private val FilledPadding = 20.dp

@Composable
internal fun BigValueBlock(
    block: Block,
    look: BlockLook,
    width: Dp,
    isCentered: Boolean,
    tokens: DesignTokens,
    colors: BlockColors,
    countLines: CountLines,
) {
    val isFilled = look == BlockLook.BIG_VALUE_FILLED
    val shape = tokens.shape(largestRadius = tokens.radius)
    val textWidth = if (isFilled) width - FilledPadding * 2 else width
    val size = bigValueSize(block.value(0), textWidth.value, countLines)
    Column(
        modifier = if (isFilled) {
            Modifier
                .fillMaxWidth()
                .part("primary", "radius", "borderWidth")
                .background(colors.primary, shape)
                .borderOfDesign(tokens, colors.text, shape)
                .padding(horizontal = FilledPadding, vertical = 18.dp)
        } else {
            Modifier.fillMaxWidth()
        },
        horizontalAlignment = if (isCentered) Alignment.CenterHorizontally else Alignment.Start,
    ) {
        BigNumber(block.value(0), size, look, colors)
        Caption(block.value(1), isCentered, isFilled, colors)
    }
}

@Composable
private fun BigNumber(value: String, size: Float, look: BlockLook, colors: BlockColors) {
    BlockText(
        text = value,
        style = BlockTextStyle.Heading.copy(
            fontSize = size.sp,
            lineHeight = (size * LINE_HEIGHT).sp,
            letterSpacing = (size * LETTER_SPACING).sp,
        ),
        color = when (look) {
            BlockLook.BIG_VALUE_FILLED -> colors.onPrimary
            BlockLook.BIG_VALUE_COLORED -> colors.strong
            else -> colors.text
        },
        colorToken = if (look == BlockLook.BIG_VALUE_PLAIN) "text" else "primary",
    )
}

@Composable
private fun Caption(text: String, isCentered: Boolean, isFilled: Boolean, colors: BlockColors) {
    if (text.isEmpty()) return
    BlockText(
        text = text,
        style = BlockTextStyle.Small,
        color = if (isFilled) colors.onPrimary else colors.quiet,
        modifier = Modifier.padding(top = 4.dp),
        mostLines = 2,
        align = if (isCentered) TextAlign.Center else TextAlign.Start,
        colorToken = if (isFilled) "primary" else "text",
    )
}
