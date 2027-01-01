package dev.taiphuong.motif.core.render.code.swiftui.reading

import dev.taiphuong.motif.core.render.code.BlockCode
import dev.taiphuong.motif.core.render.code.rowsOfEqualLength
import dev.taiphuong.motif.core.render.code.swiftui.linesInStack
import dev.taiphuong.motif.core.render.code.swiftui.swiftArray
import dev.taiphuong.motif.domain.design.blocks.Block

private const val CELL_PADDING = """
                    .padding(.horizontal, 8)"""
private const val WEIGHT_OF_CELL = "column == 0 ? .bold : .regular"

internal fun tableCode(block: Block, header: String, row: String): BlockCode {
    val rows = block.rowsOfEqualLength().map { "cells: ${swiftArray(it)}" }
    val headerRows = if (block.hasHeaderRow) listOf("HeaderRow(${rows.first()})") else emptyList()
    val cellRows = rows.drop(headerRows.size).flatMap { listOf("Line()", "CellRow($it)") }.drop(1)
    return BlockCode(
        calls = linesInStack(headerRows + cellRows, gap = 0),
        functions = listOfNotNull(header.takeIf { block.hasHeaderRow }, row, line.takeIf { cellRows.size > 1 }),
    )
}

internal val tableRow = row("CellRow", color = "textColor", weight = WEIGHT_OF_CELL)

internal val tableRowWithPadding =
    row("CellRow", color = "textColor", weight = WEIGHT_OF_CELL, cellPadding = CELL_PADDING)

internal val filledHeader = row(
    name = "HeaderRow",
    color = "onPrimary",
    weight = ".bold",
    cellPadding = CELL_PADDING,
    rowModifiers = """
        .background(primary, in: headerCorners)""",
)

internal val headerWithLine = row(
    name = "HeaderRow",
    color = "quietText",
    weight = ".bold",
    rowModifiers = """
        .padding(.bottom, 1.5)
        .overlay(alignment: .bottom) { textColor.opacity(0.5).frame(height: 1.5) }""",
)

private fun row(
    name: String,
    color: String,
    weight: String,
    cellPadding: String = "",
    rowModifiers: String = "",
): String = """
private struct $name: View {
    let cells: [String]

    var body: some View {
        HStack(alignment: .top, spacing: 8) {
            ForEach(cells.indices, id: \.self) { column in
                let isAtEnd = column > 0 && column == cells.count - 1
                Text(cells[column])
                    .style(size: 14, weight: $weight, lineHeight: 20)
                    .foregroundStyle($color)
                    .multilineTextAlignment(isAtEnd ? .trailing : .leading)
                    .lineLimit(2)$cellPadding
                    .frame(maxWidth: .infinity, alignment: isAtEnd ? .trailing : .leading)
            }
        }
        .padding(.vertical, 9)$rowModifiers
    }
}
"""
