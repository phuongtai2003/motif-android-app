package dev.taiphuong.motif.core.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.grid.GridItemSpan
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first

private const val FOOTER = "footer"
private const val FOOTER_WITHOUT_CELLS = "footer without cells"
private const val MILLIS_UNTIL_ASKED_AGAIN = 50L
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
    designToShow: DesignId? = null,
    ids: List<DesignId> = emptyList(),
    header: (@Composable () -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null,
    footerWithoutCells: Boolean = false,
    onSeen: ((DesignId) -> Unit)? = null,
    onNearEnd: ((lastDesign: DesignId) -> Unit)? = null,
) {
    val gapMotion = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
    val fadeMotion = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val showsLoneFooter = footerWithoutCells && cells.wereRead()
    val headerKeys = if (header != null) listOf(HEADER) else emptyList()
    val boundsBetweenBars = remember { LayoutBoundsHolder() }
    val place = rememberDesignGridPlace(
        headerKeys + cells.itemSnapshotList.mapIndexed { index, cell -> cell?.id?.value ?: index },
    )
    if (onNearEnd != null) ReportNearEnd(place.gridState, headerKeys.size, ids, onNearEnd)
    DesignGridFrame(
        place = place,
        loadedCells = cells.itemSnapshotList.items,
        onDesignClick = onDesignClick,
        onSavedChange = onSavedChange,
        contentPadding = contentPadding,
        selectedDesign = selectedDesign,
        designToShow = designToShow,
        ids = ids,
        modifier = modifier,
        boundsBetweenBars = boundsBetweenBars.takeIf { onSeen != null },
    ) { openWithoutScroll, askOrChangeSaved ->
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
                AskAgainUntilLoaded(cells, index)
                EmptyGridCell()
            } else {
                DesignGridCell(
                    cell = cell,
                    isSelected = cell.id == selectedDesign,
                    onClick = { openWithoutScroll(cell.id) },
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
private fun AskAgainUntilLoaded(cells: LazyPagingItems<DesignCell>, index: Int) {
    LaunchedEffect(cells, index) {
        while (index < cells.itemCount) {
            delay(MILLIS_UNTIL_ASKED_AGAIN)
            if (index < cells.itemCount) cells[index]
        }
    }
}

@Composable
private fun ReportNearEnd(
    gridState: LazyGridState,
    headerCount: Int,
    ids: List<DesignId>,
    onNearEnd: (DesignId) -> Unit,
) {
    val currentOnNearEnd by rememberUpdatedState(onNearEnd)
    LaunchedEffect(gridState, ids) {
        val lastDesign = ids.lastOrNull() ?: return@LaunchedEffect
        snapshotFlow { gridState.layoutInfo.visibleItemsInfo.lastOrNull() }.filterNotNull()
            .first { lastVisible -> ids.lastIndex - (lastVisible.index - headerCount) < DESIGNS_LEFT_FOR_NEXT_PAGE }
        currentOnNearEnd(lastDesign)
    }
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
