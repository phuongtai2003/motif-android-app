package dev.taiphuong.motif.core.render.blocks.reading

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import dev.taiphuong.motif.core.render.blocks.Emoji
import dev.taiphuong.motif.core.render.blocks.borderOfDesign
import dev.taiphuong.motif.core.render.blocks.shape
import dev.taiphuong.motif.core.render.part
import dev.taiphuong.motif.domain.design.blocks.Block
import dev.taiphuong.motif.domain.design.blocks.BlockLook
import dev.taiphuong.motif.domain.design.blocks.CountLines
import dev.taiphuong.motif.domain.design.blocks.listValueWidth

private val CardPadding = 14.dp

@Composable
internal fun ListBlock(
    block: Block,
    look: BlockLook,
    width: Dp,
    tokens: DesignTokens,
    colors: BlockColors,
    countLines: CountLines,
) {
    val rowWidth = if (look == BlockLook.LIST_CARDS) width - CardPadding * 2 else width
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
        block.lines.forEachIndexed { index, row ->
            if (look == BlockLook.LIST_LINES && index > 0) {
                Box(Modifier.fillMaxWidth().height(1.dp).background(colors.line))
            }
            val value = row.getOrElse(3) { "" }
            ListRow(
                row = row,
                look = look,
                valueWidth = listValueWidth(value, rowWidth.value, countLines).dp,
                tokens = tokens,
                colors = colors,
            )
        }
    }
}

@Composable
private fun ListRow(
    row: List<String>,
    look: BlockLook,
    valueWidth: Dp,
    tokens: DesignTokens,
    colors: BlockColors,
) {
    val isCard = look == BlockLook.LIST_CARDS
    val textColor = if (isCard) colors.textOnFill else colors.text
    Row(
        modifier = Modifier.fillMaxWidth().listRow(look, tokens, colors),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (row.first().isNotEmpty()) {
            RowPicture(row.first(), look, tokens, colors)
            Spacer(Modifier.width(12.dp))
        }
        Column(Modifier.weight(1f)) {
            BlockText(row[1], BlockTextStyle.RowTitle, textColor, mostLines = 2)
            val detail = row.getOrElse(2) { "" }
            if (detail.isNotEmpty()) {
                BlockText(detail, BlockTextStyle.Small, if (isCard) colors.quietOnFill else colors.quiet)
            }
        }
        val value = row.getOrElse(3) { "" }
        if (value.isNotEmpty()) {
            Spacer(Modifier.width(12.dp))
            BlockText(
                text = value,
                style = BlockTextStyle.SmallBold,
                color = textColor,
                modifier = Modifier.width(valueWidth),
                mostLines = 2,
                align = TextAlign.End,
            )
        }
    }
}

@Composable
private fun Modifier.listRow(look: BlockLook, tokens: DesignTokens, colors: BlockColors): Modifier = when (look) {
    BlockLook.LIST_CARDS ->
        part("surface", "surfaceAlpha", "radius", "borderWidth")
            .background(colors.fill, tokens.shape())
            .borderOfDesign(tokens, colors.text, tokens.shape())
            .padding(horizontal = CardPadding, vertical = 12.dp)

    BlockLook.LIST_LINES -> padding(vertical = 10.dp)

    else -> this
}

@Composable
private fun RowPicture(emoji: String, look: BlockLook, tokens: DesignTokens, colors: BlockColors) {
    Box(
        modifier = if (look == BlockLook.LIST_STICKERS) {
            Modifier
                .size(44.dp)
                .part("accent", "radius")
                .background(colors.accent, tokens.shape(largestRadius = 22.dp))
        } else {
            Modifier.size(32.dp, 28.dp)
        },
        contentAlignment = Alignment.Center,
    ) {
        Emoji(emoji, 22.sp)
    }
}
