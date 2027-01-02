package dev.taiphuong.motif.feature.library.impl.history

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import dev.taiphuong.motif.core.designsystem.button.MainButton
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.navigation.CollectEffects
import dev.taiphuong.motif.core.navigation.LocalShowsTwoPanes
import dev.taiphuong.motif.core.ui.DesignCell
import dev.taiphuong.motif.core.ui.PagedDesignGrid
import dev.taiphuong.motif.core.ui.SelectFirstDesign
import dev.taiphuong.motif.core.ui.wereRead
import dev.taiphuong.motif.feature.library.impl.Res
import dev.taiphuong.motif.feature.library.impl.component.EmptyState
import dev.taiphuong.motif.feature.library.impl.component.LibraryScaffold
import dev.taiphuong.motif.feature.library.impl.component.LibraryView
import dev.taiphuong.motif.feature.library.impl.component.LibraryViewSwitch
import dev.taiphuong.motif.feature.library.impl.library_history_empty
import dev.taiphuong.motif.feature.library.impl.library_history_empty_hint
import dev.taiphuong.motif.feature.library.impl.library_history_failed
import dev.taiphuong.motif.feature.library.impl.library_history_try_again
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun HistoryScreen(
    viewModel: HistoryViewModel,
    openDesign: DesignId?,
    designToShow: DesignId?,
    isOnTop: Boolean,
    onShowDetail: (DesignId) -> Unit,
    onNavigate: (NavKey) -> Unit,
    onShowView: (NavKey) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val cells = state.cells.collectAsLazyPagingItems()
    val showsTwoPanes = LocalShowsTwoPanes.current
    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            is HistoryEffect.ShowDetail -> onShowDetail(effect.id)
            is HistoryEffect.Navigate -> onNavigate(effect.key)
            is HistoryEffect.ShowView -> onShowView(effect.key)
        }
    }
    if (showsTwoPanes && isOnTop) {
        SelectFirstDesign(firstDesign = cells.firstLoadedDesign(), onSelect = onShowDetail)
    }
    HistoryContent(
        cells = cells,
        ids = state.ids,
        selectedDesign = openDesign.takeIf { showsTwoPanes },
        designToShow = designToShow,
        onIntent = viewModel::onIntent,
    )
}

@Composable
internal fun HistoryContent(
    cells: LazyPagingItems<DesignCell>,
    selectedDesign: DesignId?,
    onIntent: (HistoryIntent) -> Unit,
    modifier: Modifier = Modifier,
    designToShow: DesignId? = null,
    ids: List<DesignId> = emptyList(),
) {
    LibraryScaffold(modifier) { barPadding ->
        SeenDesigns(cells, ids, selectedDesign, designToShow, onIntent, barPadding)
    }
}

@Composable
private fun SeenDesigns(
    cells: LazyPagingItems<DesignCell>,
    ids: List<DesignId>,
    selectedDesign: DesignId?,
    designToShow: DesignId?,
    onIntent: (HistoryIntent) -> Unit,
    barPadding: PaddingValues,
) {
    val hasError = cells.loadState.hasError
    val hasCells = cells.itemCount > 0
    val wereRead = cells.wereRead()
    val isLoading = cells.loadState.refresh is LoadState.Loading && !hasCells && !wereRead
    val onShowView = { key: NavKey -> onIntent(HistoryIntent.ShowView(key)) }
    if (!hasError && (hasCells || isLoading)) {
        PagedDesignGrid(
            cells = cells,
            onDesignClick = { onIntent(HistoryIntent.OpenDesign(it)) },
            onSavedChange = { id, isSaved -> onIntent(HistoryIntent.SetSaved(id, isSaved)) },
            onAddToCollection = { onIntent(HistoryIntent.AddToCollection(it)) },
            onNotForMe = null,
            contentPadding = barPadding,
            selectedDesign = selectedDesign,
            designToShow = designToShow,
            ids = ids,
            header = if (isLoading) null else ({ LibraryViewSwitch(LibraryView.HISTORY, onShowView) }),
        )
    } else {
        Column(Modifier.padding(barPadding)) {
            LibraryViewSwitch(LibraryView.HISTORY, onShowView, Modifier.padding(16.dp))
            if (hasError) LoadFailure(cells::retry) else NothingSeen()
        }
    }
}

@Composable
private fun NothingSeen() {
    EmptyState(
        title = stringResource(Res.string.library_history_empty),
        hint = stringResource(Res.string.library_history_empty_hint),
    )
}

@Composable
private fun LoadFailure(onRetry: () -> Unit) {
    EmptyState(title = stringResource(Res.string.library_history_failed), hint = null) {
        MainButton(onClick = onRetry) { Text(stringResource(Res.string.library_history_try_again)) }
    }
}

private fun LazyPagingItems<DesignCell>.firstLoadedDesign(): DesignId? = if (itemCount > 0) peek(0)?.id else null
