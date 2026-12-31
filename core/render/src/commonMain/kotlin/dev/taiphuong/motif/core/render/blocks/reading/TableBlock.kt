package dev.taiphuong.motif.core.render.blocks.reading

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.render.DesignTokens
import dev.taiphuong.motif.core.render.blocks.BlockColors
import dev.taiphuong.motif.core.render.blocks.BlockText
import dev.taiphuong.motif.core.render.blocks.BlockTextStyle
import dev.taiphuong.motif.core.render.blocks.shape
import dev.taiphuong.motif.core.render.part
import dev.taiphuong.motif.domain.design.blocks.Block
import dev.taiphuong.motif.domain.design.blocks.BlockLook

private val HeaderRadius = 12.dp

@Composable
internal fun TableBlock(block: Block, look: BlockLook, tokens: DesignTokens, colors: BlockColors) {
    val columnCount = block.lines.maxOf { it.size }
    Column(Modifier.fillMaxSize()) {
        block.lines.forEachIndexed { index, cells ->
            val isHeader = index == 0 && block.hasHeaderRow
            val isFilled = isHeader && look == BlockLook.TABLE_HEADER
            TableRow(
                cells = List(columnCount) { column -> cells.getOrElse(column) { "" } },
                isHeader = isHeader,
                cellPadding = if (look == BlockLook.TABLE_HEADER) 8.dp else 0.dp,
                color = if (isFilled) {
                    colors.onPrimary
                } else if (isHeader) {
                    colors.quiet
                } else {
                    colors.text
                },
                colorToken = if (isFilled) "primary" else "text",
                modifier = if (isFilled) {
                    Modifier
                        .part("primary", "radius")
                        .background(colors.primary, tokens.shape(HeaderRadius, part = 0.5f))
                } else {
                    Modifier
                },
            )
            if (!isFilled && index < block.lines.lastIndex) LineBelowRow(isHeader, colors)
        }
    }
}

@Composable
private fun TableRow(
    cells: List<String>,
    isHeader: Boolean,
    cellPadding: Dp,
    color: Color,
    colorToken: String,
    modifier: Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = 9.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        cells.forEachIndexed { column, cell ->
            val isBold = isHeader || column == 0
            BlockText(
                text = cell,
                style = if (isBold) BlockTextStyle.Cell.copy(fontWeight = FontWeight.Bold) else BlockTextStyle.Cell,
                color = color,
                modifier = Modifier.weight(1f).padding(horizontal = cellPadding),
                mostLines = 2,
                align = if (column > 0 && column == cells.lastIndex) TextAlign.End else TextAlign.Start,
                colorToken = colorToken,
            )
        }
    }
}

@Composable
private fun LineBelowRow(isHeader: Boolean, colors: BlockColors) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(if (isHeader) 1.5.dp else 1.dp)
            .background(if (isHeader) colors.text.copy(alpha = 0.5f) else colors.line),
    )
}
