package dev.taiphuong.motif.core.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.taiphuong.motif.core.model.DesignId

internal const val HEADER = "header"

@Composable
fun DesignGrid(
    cells: List<DesignCell>,
    onDesignClick: (DesignId) -> Unit,
    onSavedChange: (DesignId, Boolean) -> Unit,
    onAddToCollection: (DesignId) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    selectedDesign: DesignId? = null,
    onRemoveFromCollection: ((DesignId) -> Unit)? = null,
    header: (@Composable () -> Unit)? = null,
) {
    val headerKeys = if (header != null) listOf(HEADER) else emptyList()
    DesignGridFrame(
        gridState = rememberGridStateAtLastScroll(headerKeys + cells.map { it.id.value }),
        loadedCells = cells,
        onSavedChange = onSavedChange,
        contentPadding = contentPadding,
        modifier = modifier,
    ) { askOrChangeSaved ->
        if (header != null) {
            item(key = HEADER, span = { GridItemSpan(maxLineSpan) }, contentType = HEADER) { header() }
        }
        items(cells, key = { it.id.value }, contentType = { "cell" }) { cell ->
            DesignGridCell(
                cell = cell,
                isSelected = cell.id == selectedDesign,
                onClick = { onDesignClick(cell.id) },
                onSavedChange = { isSaved -> askOrChangeSaved(cell, isSaved) },
                onAddToCollection = { onAddToCollection(cell.id) },
                onRemoveFromCollection = onRemoveFromCollection?.let { remove -> { remove(cell.id) } },
            )
        }
    }
}
