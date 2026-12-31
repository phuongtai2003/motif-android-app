package dev.taiphuong.motif.core.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridLayoutInfo
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.LayoutBoundsHolder
import androidx.compose.ui.layout.onVisibilityChanged
import androidx.compose.ui.unit.IntOffset
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.domain.generation.loadmore.DESIGNS_LEFT_FOR_NEXT_PAGE
import kotlinx.coroutines.flow.first

private const val FOOTER = "footer"
private const val FOOTER_WITHOUT_CELLS = "footer without cells"
private const val FOOTER_COUNT = 1
private const val MILLIS_UNTIL_SEEN = 1_000L
private const val VISIBLE_PART_OF_SEEN = 0.5f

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
    onSeen: ((DesignId) -> Unit)? = null,
    onNearEnd: (() -> Unit)? = null,
) {
    val gapMotion = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
    val fadeMotion = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val showsLoneFooter = footerWithoutCells && cells.wereRead()
    val headerKeys = if (header != null) listOf(HEADER) else emptyList()
    val boundsBetweenBars = remember { LayoutBoundsHolder() }
    val gridState = rememberGridStateAtLastScroll(
        headerKeys + cells.itemSnapshotList.mapIndexed { index, cell -> cell?.id?.value ?: index },
    )
    if (onNearEnd != null) ReportNearEnd(gridState, onNearEnd)
    DesignGridFrame(
        gridState = gridState,
        loadedCells = cells.itemSnapshotList.items,
        onSavedChange = onSavedChange,
        contentPadding = contentPadding,
        modifier = modifier,
        boundsBetweenBars = boundsBetweenBars.takeIf { onSeen != null },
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
                    ).reportSeen(boundsBetweenBars, onSeen?.let { report -> { report(cell.id) } }),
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
private fun ReportNearEnd(gridState: LazyGridState, onNearEnd: () -> Unit) {
    val currentOnNearEnd by rememberUpdatedState(onNearEnd)
    LaunchedEffect(gridState) {
        snapshotFlow { gridState.layoutInfo.isNearEnd() }.first { isNear -> isNear }
        currentOnNearEnd()
    }
}

private fun LazyGridLayoutInfo.isNearEnd(): Boolean {
    val lastVisible = visibleItemsInfo.lastOrNull() ?: return false
    val lastDesign = totalItemsCount - 1 - FOOTER_COUNT
    return lastDesign - lastVisible.index < DESIGNS_LEFT_FOR_NEXT_PAGE
}

private fun Modifier.reportSeen(boundsBetweenBars: LayoutBoundsHolder, onSeen: (() -> Unit)?): Modifier =
    if (onSeen == null) {
        this
    } else {
        onVisibilityChanged(MILLIS_UNTIL_SEEN, VISIBLE_PART_OF_SEEN, boundsBetweenBars) { isVisible ->
            if (isVisible) onSeen()
        }
    }

@Composable
fun LazyPagingItems<DesignCell>.wereRead(): Boolean {
    var wereRead by remember(this) { mutableStateOf(false) }
    if (loadState.refresh is LoadState.NotLoading) wereRead = true
    return wereRead
}
