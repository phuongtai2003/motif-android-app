package dev.taiphuong.motif.core.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import dev.taiphuong.motif.core.model.DesignId

private const val FOOTER = "footer"
private const val FOOTER_WITHOUT_CELLS = "footer without cells"

@Composable
fun PagedDesignGrid(
    cells: LazyPagingItems<DesignCell>,
    onDesignClick: (DesignId) -> Unit,
    onSavedChange: (DesignId, Boolean) -> Unit,
    onAddToCollection: (DesignId) -> Unit,
    onNotForMe: ((DesignId) -> Unit)?,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    selectedDesign: DesignId? = null,
    header: (@Composable () -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null,
    footerWithoutCells: Boolean = false,
) {
    val gapMotion = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
    val fadeMotion = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val showsLoneFooter = footerWithoutCells && cells.wereRead()
    val headerKeys = if (header != null) listOf(HEADER) else emptyList()
    DesignGridFrame(
        itemKeys = headerKeys + cells.itemSnapshotList.mapIndexed { index, cell -> cell?.id?.value ?: index },
        loadedCells = cells.itemSnapshotList.items,
        onSavedChange = onSavedChange,
        contentPadding = contentPadding,
        modifier = modifier,
    ) { askOrChangeSaved ->
        if (header != null) {
            item(key = HEADER, span = { GridItemSpan(maxLineSpan) }, contentType = HEADER) { header() }
        }
        items(
            count = cells.itemCount,
            key = cells.itemKey { it.id.value },
            contentType = cells.itemContentType { "cell" },
        ) { index ->
            val cell = cells[index]
            if (cell == null) {
                EmptyGridCell()
            } else {
                DesignGridCell(
                    cell = cell,
                    isSelected = cell.id == selectedDesign,
                    onClick = { onDesignClick(cell.id) },
                    onSavedChange = { isSaved -> askOrChangeSaved(cell, isSaved) },
                    onAddToCollection = { onAddToCollection(cell.id) },
                    onRemoveFromCollection = null,
                    onNotForMe = onNotForMe?.let { hide -> { hide(cell.id) } },
                    modifier = Modifier.animateItem(
                        fadeInSpec = null,
                        placementSpec = gapMotion,
                        fadeOutSpec = fadeMotion,
                    ),
                )
            }
        }
        val hasCells = cells.itemCount > 0
        if (footer != null && (hasCells || showsLoneFooter)) {
            val key = if (hasCells) FOOTER else FOOTER_WITHOUT_CELLS
            item(key = key, span = { GridItemSpan(maxLineSpan) }, contentType = FOOTER) { footer() }
        }
    }
}

@Composable
fun LazyPagingItems<DesignCell>.wereRead(): Boolean {
    var wereRead by remember(this) { mutableStateOf(false) }
    if (loadState.refresh is LoadState.NotLoading) wereRead = true
    return wereRead
}
