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
    designToShow: DesignId? = null,
    onRemoveFromCollection: ((DesignId) -> Unit)? = null,
    header: (@Composable () -> Unit)? = null,
) {
    val headerKeys = if (header != null) listOf(HEADER) else emptyList()
    DesignGridFrame(
        place = rememberDesignGridPlace(headerKeys + cells.map { it.id.value }),
        loadedCells = cells,
        onDesignClick = onDesignClick,
        onSavedChange = onSavedChange,
        contentPadding = contentPadding,
        selectedDesign = selectedDesign,
        designToShow = designToShow,
        ids = cells.map { it.id },
        modifier = modifier,
    ) { openWithoutScroll, askOrChangeSaved ->
        if (header != null) {
            item(key = HEADER, span = { GridItemSpan(maxLineSpan) }, contentType = HEADER) { header() }
        }
        items(cells, key = { it.id.value }, contentType = { "cell" }) { cell ->
            DesignGridCell(
                cell = cell,
                isSelected = cell.id == selectedDesign,
                onClick = { openWithoutScroll(cell.id) },
                onSavedChange = { isSaved -> askOrChangeSaved(cell, isSaved) },
                onAddToCollection = { onAddToCollection(cell.id) },
                onRemoveFromCollection = onRemoveFromCollection?.let { remove -> { remove(cell.id) } },
            )
        }
    }
}
