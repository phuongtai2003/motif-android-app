package dev.taiphuong.motif.feature.library.impl

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import dev.taiphuong.motif.core.designsystem.ColorClouds
import dev.taiphuong.motif.core.designsystem.TitleBadge
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.ui.DesignGrid

@Composable
internal fun LibraryScreen(
    state: LibraryUiState,
    selectedDesign: DesignId?,
    onDesignClick: (DesignId) -> Unit,
    onSavedChange: (DesignId, Boolean) -> Unit,
    onAddToCollection: (DesignId) -> Unit,
    onTagSelect: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    Box(modifier) {
        ColorClouds(Modifier.matchParentSize())
        Scaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            topBar = { LibraryTopBar(scrollBehavior) },
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onBackground,
        ) { barPadding ->
            SavedDesigns(
                state = state,
                selectedDesign = selectedDesign,
                onDesignClick = onDesignClick,
                onSavedChange = onSavedChange,
                onAddToCollection = onAddToCollection,
                onTagSelect = onTagSelect,
                barPadding = barPadding,
            )
        }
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
    barPadding: PaddingValues,
) {
    if (state.cells.isEmpty() && !state.isLoading) {
        EmptyState(
            title = stringResource(R.string.library_saved_empty),
            hint = stringResource(R.string.library_saved_empty_hint),
            modifier = Modifier.padding(barPadding),
        )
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
                { TagChips(state.tags, state.selectedTag, onTagSelect) }
            },
        )
    }
}

@Composable
private fun LibraryTopBar(scrollBehavior: TopAppBarScrollBehavior) {
    LargeFlexibleTopAppBar(
        title = { TitleBadge(stringResource(R.string.library_title), Modifier.semantics { heading() }) },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            scrolledContainerColor = Color.Transparent,
        ),
        scrollBehavior = scrollBehavior,
    )
}
