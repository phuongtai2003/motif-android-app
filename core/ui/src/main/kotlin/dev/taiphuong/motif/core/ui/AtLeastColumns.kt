package dev.taiphuong.motif.core.ui

import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class AtLeastColumns(
    private val minCellSize: Dp = 180.dp,
    private val minColumns: Int = 2,
) : GridCells {
    override fun Density.calculateCrossAxisCellSizes(availableSize: Int, spacing: Int): List<Int> {
        val fittingColumns = (availableSize + spacing) / (minCellSize.roundToPx() + spacing)
        val columns = maxOf(fittingColumns, minColumns)
        val widthWithoutSpaces = availableSize - spacing * (columns - 1)
        val columnsWithOneMorePixel = widthWithoutSpaces % columns
        return List(columns) { column ->
            widthWithoutSpaces / columns + if (column < columnsWithOneMorePixel) 1 else 0
        }
    }
}
