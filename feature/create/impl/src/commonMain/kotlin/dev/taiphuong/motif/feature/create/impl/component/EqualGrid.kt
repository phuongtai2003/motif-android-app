package dev.taiphuong.motif.feature.create.impl.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private const val COLUMNS_OF_NARROW_GRID = 2

@Composable
internal fun EqualGrid(
    columns: Int,
    gap: Dp,
    modifier: Modifier = Modifier,
    narrowestCell: Dp = 0.dp,
    stretchedCell: Dp = 0.dp,
    content: @Composable () -> Unit,
) {
    Layout(content, modifier) { cells, constraints ->
        val gapWidth = gap.roundToPx()
        val widthWith = { count: Int -> (constraints.maxWidth - gapWidth * (count - 1)) / count }
        val shownColumns = if (widthWith(columns) < narrowestCell.roundToPx()) COLUMNS_OF_NARROW_GRID else columns
        val width = widthWith(shownColumns)
        val rows = (cells.size + shownColumns - 1) / shownColumns
        val neededHeight = cells.maxOf { it.maxIntrinsicHeight(width) }
        val freeHeight = if (constraints.hasBoundedHeight) (constraints.maxHeight - gapWidth * (rows - 1)) / rows else 0
        val height = maxOf(neededHeight, minOf(freeHeight, stretchedCell.roundToPx()))
        val placeables = cells.map { it.measure(Constraints.fixed(width, height)) }
        layout(constraints.maxWidth, height * rows + gapWidth * (rows - 1)) {
            placeables.forEachIndexed { index, cell ->
                cell.placeRelative(
                    (width + gapWidth) * (index % shownColumns),
                    (height + gapWidth) * (index / shownColumns),
                )
            }
        }
    }
}
