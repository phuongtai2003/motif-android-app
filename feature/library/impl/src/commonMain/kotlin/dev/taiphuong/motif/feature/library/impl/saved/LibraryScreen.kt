package dev.taiphuong.motif.feature.library.impl.saved

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.component.ChoiceChips
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.ui.DesignGrid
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
    state: LibraryUiState,
    selectedDesign: DesignId?,
    onDesignClick: (DesignId) -> Unit,
    onSavedChange: (DesignId, Boolean) -> Unit,
    onAddToCollection: (DesignId) -> Unit,
    onTagSelect: (String?) -> Unit,
    onShowCollections: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LibraryScaffold(modifier) { barPadding ->
        SavedDesigns(
            state = state,
            selectedDesign = selectedDesign,
            onDesignClick = onDesignClick,
            onSavedChange = onSavedChange,
            onAddToCollection = onAddToCollection,
            onTagSelect = onTagSelect,
            onShowCollections = onShowCollections,
            barPadding = barPadding,
        )
    }
}

@Composable
private fun SavedDesigns(
    state: LibraryUiState,
    selectedDesign: DesignId?,
    onDesignClick: (DesignId) -> Unit,
    onSavedChange: (DesignId, Boolean) -> Unit,
    onAddToCollection: (DesignId) -> Unit,
    onTagSelect: (String?) -> Unit,
    onShowCollections: () -> Unit,
    barPadding: PaddingValues,
) {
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
            onDesignClick = onDesignClick,
            onSavedChange = onSavedChange,
            onAddToCollection = onAddToCollection,
            contentPadding = barPadding,
            selectedDesign = selectedDesign,
            header = if (state.isLoading) {
                null
            } else {
                { SavedHeader(state, onTagSelect, onShowCollections) }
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
