package dev.taiphuong.motif.core.ui

import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filterNot

@Composable
internal fun rememberGridStateAtLastScroll(): LazyGridState {
    val place =
        rememberSaveable(saver = DesignGridPlaceSaver) { DesignGridPlace(ScrollPosition(index = 0, offset = 0)) }
    LaunchedEffect(place) { place.keepEndOfEachScroll() }
    LaunchedEffect(place) { place.goBackToLastScrollAtEachNewSize() }
    return place.gridState
}

private data class ScrollPosition(val index: Int, val offset: Int)

private class DesignGridPlace(start: ScrollPosition) {
    val gridState = LazyGridState(start.index, start.offset)

    private var endOfLastScroll = start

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
