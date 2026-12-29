package dev.taiphuong.motif.core.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import dev.taiphuong.motif.core.model.DesignId

private const val FOOTER = "footer"

@Composable
fun PagedDesignGrid(
    cells: LazyPagingItems<DesignCell>,
    onDesignClick: (DesignId) -> Unit,
    onSavedChange: (DesignId, Boolean) -> Unit,
    onAddToCollection: (DesignId) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    selectedDesign: DesignId? = null,
    footer: (@Composable () -> Unit)? = null,
) {
    val fadeInSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    DesignGridFrame(
        itemKeys = cells.itemSnapshotList.mapIndexed { index, cell -> cell?.id?.value ?: index },
        loadedCells = cells.itemSnapshotList.items,
        onSavedChange = onSavedChange,
        contentPadding = contentPadding,
        modifier = modifier,
    ) { askOrChangeSaved ->
        items(
            count = cells.itemCount,
            key = cells.itemKey { it.id.value },
            contentType = cells.itemContentType { "cell" },
        ) { index ->
            val cell = cells[index]
            val fadeIn = Modifier.animateItem(fadeInSpec, placementSpec = null, fadeOutSpec = null)
            if (cell == null) {
                EmptyGridCell(fadeIn)
            } else {
                DesignGridCell(
                    cell = cell,
                    isSelected = cell.id == selectedDesign,
                    onClick = { onDesignClick(cell.id) },
                    onSavedChange = { isSaved -> askOrChangeSaved(cell, isSaved) },
                    onAddToCollection = { onAddToCollection(cell.id) },
                    onRemoveFromCollection = null,
                    modifier = fadeIn,
                )
            }
        }
        if (footer != null && cells.itemCount > 0) {
            item(key = FOOTER, span = { GridItemSpan(maxLineSpan) }, contentType = FOOTER) { footer() }
        }
    }
}
