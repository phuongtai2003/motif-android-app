package dev.taiphuong.motif.core.render.code.compose.reading

import dev.taiphuong.motif.core.render.code.BlockCode
import dev.taiphuong.motif.core.render.code.compose.kotlinText
import dev.taiphuong.motif.core.render.code.compose.linesInColumn
import dev.taiphuong.motif.core.render.code.rowsOfEqualLength
import dev.taiphuong.motif.domain.design.blocks.Block

internal fun tableCode(block: Block, header: String, row: String): BlockCode {
    val rows = block.rowsOfEqualLength().map { cells -> cells.joinToString { kotlinText(it) } }
    val headerRows = if (block.hasHeaderRow) listOf("HeaderRow(${rows.first()})") else emptyList()
    val tableRows = rows.drop(headerRows.size).flatMap { listOf("Line()", "TableRow($it)") }.drop(1)
    return BlockCode(
        calls = linesInColumn(headerRows + tableRows, gap = 0),
        functions = listOfNotNull(header.takeIf { block.hasHeaderRow }, row, line.takeIf { tableRows.size > 1 }),
    )
}

internal val headerWithLine = """
@Composable
private fun HeaderRow(vararg cells: String) {
    Column {
        Row(
            modifier = Modifier.padding(vertical = 9.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            cells.forEachIndexed { column, cell ->
                Text(
                    text = cell,
                    modifier = Modifier.weight(1f),
                    color = QuietText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = if (column > 0 && column == cells.lastIndex) TextAlign.End else TextAlign.Start,
                    lineHeight = 20.sp,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 2,
                )
            }
        }
        Box(Modifier.fillMaxWidth().height(1.5.dp).background(TextColor.copy(alpha = 0.5f)))
    }
}
"""

internal val tableRow = """
@Composable
private fun TableRow(vararg cells: String) {
    Row(
        modifier = Modifier.padding(vertical = 9.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        cells.forEachIndexed { column, cell ->
            Text(
                text = cell,
                modifier = Modifier.weight(1f),
                color = TextColor,
                fontSize = 14.sp,
                fontWeight = if (column == 0) FontWeight.Bold else FontWeight.Normal,
                textAlign = if (column > 0 && column == cells.lastIndex) TextAlign.End else TextAlign.Start,
                lineHeight = 20.sp,
                overflow = TextOverflow.Ellipsis,
                maxLines = 2,
            )
        }
    }
}
"""

internal val filledHeader = """
@Composable
private fun HeaderRow(vararg cells: String) {
    Row(
        modifier = Modifier.background(Primary, HeaderCorners).padding(vertical = 9.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        cells.forEachIndexed { column, cell ->
            Text(
                text = cell,
                modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                color = OnPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                textAlign = if (column > 0 && column == cells.lastIndex) TextAlign.End else TextAlign.Start,
                lineHeight = 20.sp,
                overflow = TextOverflow.Ellipsis,
                maxLines = 2,
            )
        }
    }
}
"""

internal val tableRowWithPadding = """
@Composable
private fun TableRow(vararg cells: String) {
    Row(
        modifier = Modifier.padding(vertical = 9.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        cells.forEachIndexed { column, cell ->
            Text(
                text = cell,
                modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                color = TextColor,
                fontSize = 14.sp,
                fontWeight = if (column == 0) FontWeight.Bold else FontWeight.Normal,
                textAlign = if (column > 0 && column == cells.lastIndex) TextAlign.End else TextAlign.Start,
                lineHeight = 20.sp,
                overflow = TextOverflow.Ellipsis,
                maxLines = 2,
            )
        }
    }
}
"""
