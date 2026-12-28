package dev.taiphuong.motif.core.ui

import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filterNot

@Composable
internal fun rememberGridStateAtLastScroll(itemKeys: List<Any>): LazyGridState {
    val place = rememberSaveable(saver = DesignGridPlaceSaver) { DesignGridPlace(StartOfList) }
    SideEffect { place.followItem(itemKeys) }
    LaunchedEffect(place) { place.keepEndOfEachScroll() }
    LaunchedEffect(place) { place.goBackToLastScrollAtEachNewSize() }
    return place.gridState
}

private data class ScrollPosition(val index: Int, val offset: Int)

private val StartOfList = ScrollPosition(index = 0, offset = 0)

private class DesignGridPlace(start: ScrollPosition) {
    val gridState = LazyGridState(start.index, start.offset)

    private var endOfLastScroll = start
    private var itemKeys = emptyList<Any>()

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

    fun positionToSave(): ScrollPosition =
        if (gridState.isScrollInProgress) currentPosition() else endOfLastScroll

    private fun currentPosition() =
        ScrollPosition(gridState.firstVisibleItemIndex, gridState.firstVisibleItemScrollOffset)
}

private val DesignGridPlaceSaver = listSaver<DesignGridPlace, Int>(
    save = { place -> place.positionToSave().let { listOf(it.index, it.offset) } },
    restore = { (index, offset) -> DesignGridPlace(ScrollPosition(index, offset)) },
)
