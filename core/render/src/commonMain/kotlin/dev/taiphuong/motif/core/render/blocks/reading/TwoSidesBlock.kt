package dev.taiphuong.motif.core.render.blocks.reading

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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

private const val LARGEST_NUMBER = 48f
private const val ROOM_AROUND_NUMBER = 22f

@Composable
internal fun TwoSidesBlock(
    block: Block,
    look: BlockLook,
    width: Dp,
    tokens: DesignTokens,
    colors: BlockColors,
    countLines: CountLines,
) {
    val numberWidth = width.value / 2 - ROOM_AROUND_NUMBER
    val numberSize = listOf(1, 3)
        .minOf { bigValueSize(block.value(it), numberWidth, countLines) }
        .coerceAtMost(LARGEST_NUMBER)
    if (look == BlockLook.TWO_SIDES_FILLED) {
        Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Side(
                name = block.value(0),
                number = block.value(1),
                numberSize = numberSize,
                nameColor = colors.onPrimary,
                numberColor = colors.onPrimary,
                token = "primary",
                modifier = Modifier.weight(1f).filledSide(colors.primary, "primary", tokens, colors),
            )
            Side(
                name = block.value(2),
                number = block.value(3),
                numberSize = numberSize,
                nameColor = colors.onAccent,
                numberColor = colors.onAccent,
                token = "accent",
                modifier = Modifier.weight(1f).filledSide(colors.accent, "accent", tokens, colors),
            )
        }
    } else {
        Row(Modifier.fillMaxSize()) {
            PlainSide(block.value(0), block.value(1), numberSize, colors, Modifier.weight(1f))
            Box(Modifier.width(1.5.dp).fillMaxHeight().background(colors.line))
            PlainSide(block.value(2), block.value(3), numberSize, colors, Modifier.weight(1f))
        }
    }
}

@Composable
private fun Modifier.filledSide(
    color: Color,
    token: String,
    tokens: DesignTokens,
    colors: BlockColors,
): Modifier =
    part(token, "radius", "borderWidth")
        .background(color, tokens.shape())
        .borderOfDesign(tokens, colors.text, tokens.shape())

@Composable
private fun PlainSide(
    name: String,
    number: String,
    numberSize: Float,
    colors: BlockColors,
    modifier: Modifier,
) {
    Side(name, number, numberSize, colors.quiet, colors.text, token = "text", modifier)
}

@Composable
private fun Side(
    name: String,
    number: String,
    numberSize: Float,
    nameColor: Color,
    numberColor: Color,
    token: String,
    modifier: Modifier,
) {
    Column(
        modifier = modifier.fillMaxHeight().padding(horizontal = 8.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BlockText(name, BlockTextStyle.SmallBold, nameColor, colorToken = token)
        BlockText(
            text = number,
            style = BlockTextStyle.Heading.copy(fontSize = numberSize.sp, lineHeight = 56.sp),
            color = numberColor,
            colorToken = token,
        )
    }
}
