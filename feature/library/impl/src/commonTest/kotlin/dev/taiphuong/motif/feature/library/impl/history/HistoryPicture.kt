package dev.taiphuong.motif.feature.library.impl.history

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.paging.LoadState
import androidx.paging.LoadStates
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.ui.DesignCell
import dev.taiphuong.motif.feature.library.impl.saved.tenSavedDesigns
import kotlinx.coroutines.flow.MutableStateFlow

private val everythingRead = LoadState.NotLoading(endOfPaginationReached = true)

internal val nothingSeen = emptyList<DesignCell>()

internal val tenSeenDesigns = tenSavedDesigns.cells.mapIndexed { index, cell -> cell.copy(isSaved = index == 1) }

@Composable
internal fun HistoryPicture(
    cells: List<DesignCell>,
    darkTheme: Boolean,
    modifier: Modifier = Modifier,
    selectedDesign: DesignId? = null,
) {
    val pages = remember(cells) {
        MutableStateFlow(PagingData.from(cells, LoadStates(everythingRead, everythingRead, everythingRead)))
    }
    MotifTheme(darkTheme = darkTheme) {
        HistoryContent(pages.collectAsLazyPagingItems(), selectedDesign, onIntent = {}, modifier = modifier)
    }
}
