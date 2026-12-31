package dev.taiphuong.motif.core.ui

import androidx.compose.foundation.lazy.grid.LazyGridItemInfo
import androidx.compose.foundation.lazy.grid.LazyGridLayoutInfo
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import dev.taiphuong.motif.core.model.DesignId
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filterNot
import kotlinx.coroutines.flow.first

@Composable
fun rememberGridStateAtLastScroll(itemKeys: List<Any>): LazyGridState = rememberDesignGridPlace(itemKeys).gridState

@Composable
internal fun rememberDesignGridPlace(itemKeys: List<Any>): DesignGridPlace {
    val place = rememberSaveable(saver = DesignGridPlaceSaver) { DesignGridPlace(StartOfList, lastShownDesign = null) }
    SideEffect { place.followItem(itemKeys) }
    LaunchedEffect(place) { place.keepEndOfEachScroll() }
    LaunchedEffect(place) { place.goBackToLastScrollAtEachNewSize() }
    return place
}

@Composable
internal fun ShowDesignOnce(
    place: DesignGridPlace,
    designToShow: DesignId?,
    ids: List<DesignId>,
    hasSelection: Boolean,
) {
    val currentIds by rememberUpdatedState(ids)
    LaunchedEffect(place, designToShow, hasSelection) {
        val wasOpenedInThisGrid = place.hadNoSelection && hasSelection
        place.hadNoSelection = !hasSelection
        when {
            designToShow == null -> Unit
            wasOpenedInThisGrid -> place.lastShownDesign = designToShow
            else -> place.showOnce(designToShow, { currentIds }, isAnimated = hasSelection)
        }
    }
}

internal data class ScrollPosition(val index: Int, val offset: Int)

private val StartOfList = ScrollPosition(index = 0, offset = 0)

internal class DesignGridPlace(start: ScrollPosition, var lastShownDesign: DesignId?) {
    val gridState = LazyGridState(start.index, start.offset)
    var hadNoSelection = false

    private var endOfLastScroll = start
    private var itemKeys by mutableStateOf(emptyList<Any>())

    fun followItem(newItemKeys: List<Any>) {
        if (newItemKeys == itemKeys) return
        val newIndex = newItemKeys.indexOf(itemKeys.getOrNull(endOfLastScroll.index))
        endOfLastScroll = when {
            newItemKeys.isEmpty() -> StartOfList
            newIndex >= 0 -> endOfLastScroll.copy(index = newIndex)
            else -> endOfLastScroll.copy(index = endOfLastScroll.index.coerceAtMost(newItemKeys.lastIndex))
        }
        itemKeys = newItemKeys
    }

    suspend fun keepEndOfEachScroll() {
        snapshotFlow { gridState.isScrollInProgress }
            .drop(1)
            .filterNot { isScrolling -> isScrolling }
            .collect { endOfLastScroll = currentPosition() }
    }

    suspend fun goBackToLastScrollAtEachNewSize() {
        snapshotFlow { gridState.layoutInfo.viewportSize }
            .drop(1)
            .filterNot { gridState.isScrollInProgress }
            .collect { gridState.scrollToItem(endOfLastScroll.index, endOfLastScroll.offset) }
    }

    suspend fun showOnce(design: DesignId, ids: () -> List<DesignId>, isAnimated: Boolean) {
        if (design == lastShownDesign) return
        snapshotFlow { hasLayoutFor(design, ids()) }.first { it }
        lastShownDesign = design
        scrollTo(indexOf(design, ids()), isAnimated)
        snapshotFlow { hasLoadedVisibleItems() }.first { it }
        scrollTo(itemKeys.indexOf(design.value), isAnimated)
    }

    fun positionToSave(): ScrollPosition =
        if (gridState.isScrollInProgress) currentPosition() else endOfLastScroll

    private fun hasLayoutFor(design: DesignId, ids: List<DesignId>): Boolean {
        val layout = gridState.layoutInfo
        return ids.isNotEmpty() && layout.visibleItemsInfo.isNotEmpty() &&
            indexOf(design, ids) < layout.totalItemsCount
    }

    private fun indexOf(design: DesignId, ids: List<DesignId>): Int {
        val indexOfLoaded = itemKeys.indexOf(design.value)
        if (indexOfLoaded >= 0) return indexOfLoaded
        val indexInList = ids.indexOf(design)
        val itemsBefore = if (itemKeys.firstOrNull() == HEADER) 1 else 0
        return if (indexInList >= 0) indexInList + itemsBefore else -1
    }

    private fun hasLoadedVisibleItems(): Boolean =
        gridState.layoutInfo.visibleItemsInfo.none { itemKeys.getOrNull(it.index) is Int }

    private suspend fun scrollTo(index: Int, isAnimated: Boolean) {
        if (index < 0 || isFullyVisible(index)) return
        endOfLastScroll = ScrollPosition(index, offset = 0)
        if (isAnimated) gridState.animateScrollToItem(index) else gridState.scrollToItem(index)
        endOfLastScroll = currentPosition()
    }

    private fun isFullyVisible(index: Int): Boolean {
        val item = gridState.layoutInfo.visibleItemsInfo.find { it.index == index } ?: return false
        return item.offset.y >= 0 && item.bottom() <= gridState.layoutInfo.endOfContent()
    }

    private fun LazyGridItemInfo.bottom() = offset.y + size.height

    private fun LazyGridLayoutInfo.endOfContent() = viewportEndOffset - afterContentPadding

    private fun currentPosition() =
        ScrollPosition(gridState.firstVisibleItemIndex, gridState.firstVisibleItemScrollOffset)
}

private val DesignGridPlaceSaver = listSaver<DesignGridPlace, Long?>(
    save = { place ->
        val position = place.positionToSave()
        listOf(position.index.toLong(), position.offset.toLong(), place.lastShownDesign?.value)
    },
    restore = { (index, offset, lastShownDesign) ->
        DesignGridPlace(
            start = ScrollPosition(checkNotNull(index).toInt(), checkNotNull(offset).toInt()),
            lastShownDesign = lastShownDesign?.let(::DesignId),
        )
    },
)
