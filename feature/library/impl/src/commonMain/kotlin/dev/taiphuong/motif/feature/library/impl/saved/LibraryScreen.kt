package dev.taiphuong.motif.feature.library.impl.saved

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.designsystem.component.ChoiceChips
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.navigation.CollectEffects
import dev.taiphuong.motif.core.navigation.LocalShowsTwoPanes
import dev.taiphuong.motif.core.ui.DesignGrid
import dev.taiphuong.motif.core.ui.SelectFirstDesign
import dev.taiphuong.motif.feature.library.impl.Res
import dev.taiphuong.motif.feature.library.impl.component.EmptyState
import dev.taiphuong.motif.feature.library.impl.component.LibraryScaffold
import dev.taiphuong.motif.feature.library.impl.component.LibraryView
import dev.taiphuong.motif.feature.library.impl.component.LibraryViewSwitch
import dev.taiphuong.motif.feature.library.impl.library_saved_empty
import dev.taiphuong.motif.feature.library.impl.library_saved_empty_hint
import dev.taiphuong.motif.feature.library.impl.library_tag_all
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun LibraryScreen(
    viewModel: LibraryViewModel,
    openDesign: DesignId?,
    isOnTop: Boolean,
    onShowDetail: (DesignId) -> Unit,
    onNavigate: (NavKey) -> Unit,
    onShowCollections: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val showsTwoPanes = LocalShowsTwoPanes.current
    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            is LibraryEffect.ShowDetail -> onShowDetail(effect.id)
            is LibraryEffect.Navigate -> onNavigate(effect.key)
            LibraryEffect.ShowCollections -> onShowCollections()
        }
    }
    if (showsTwoPanes && isOnTop) {
        SelectFirstDesign(firstDesign = state.cells.firstOrNull()?.id, onSelect = onShowDetail)
    }
    LibraryContent(state, selectedDesign = openDesign.takeIf { showsTwoPanes }, onIntent = viewModel::onIntent)
}

@Composable
internal fun LibraryContent(
    state: LibraryUiState,
    selectedDesign: DesignId?,
    onIntent: (LibraryIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    LibraryScaffold(modifier) { barPadding ->
        SavedDesigns(state, selectedDesign, onIntent, barPadding)
    }
}

@Composable
private fun SavedDesigns(
    state: LibraryUiState,
    selectedDesign: DesignId?,
    onIntent: (LibraryIntent) -> Unit,
    barPadding: PaddingValues,
) {
    val onShowCollections = { onIntent(LibraryIntent.ShowCollections) }
    if (state.cells.isEmpty() && !state.isLoading) {
        Column(Modifier.padding(barPadding)) {
            LibraryViewSwitch(LibraryView.SAVED, onShowCollections, Modifier.padding(16.dp))
            EmptyState(
                title = stringResource(Res.string.library_saved_empty),
                hint = stringResource(Res.string.library_saved_empty_hint),
            )
        }
    } else {
        DesignGrid(
            cells = state.cells,
            onDesignClick = { onIntent(LibraryIntent.OpenDesign(it)) },
            onSavedChange = { id, isSaved -> onIntent(LibraryIntent.SetSaved(id, isSaved)) },
            onAddToCollection = { onIntent(LibraryIntent.AddToCollection(it)) },
            contentPadding = barPadding,
            selectedDesign = selectedDesign,
            header = if (state.isLoading) {
                null
            } else {
                { SavedHeader(state, { onIntent(LibraryIntent.SelectTag(it)) }, onShowCollections) }
            },
        )
    }
}

@Composable
private fun SavedHeader(state: LibraryUiState, onTagSelect: (String?) -> Unit, onShowCollections: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        LibraryViewSwitch(LibraryView.SAVED, onShowCollections)
        ChoiceChips(
            choices = listOf(null) + state.tags,
            selectedChoice = state.selectedTag,
            onSelect = onTagSelect,
            label = { tag -> tag ?: stringResource(Res.string.library_tag_all) },
        )
    }
}
