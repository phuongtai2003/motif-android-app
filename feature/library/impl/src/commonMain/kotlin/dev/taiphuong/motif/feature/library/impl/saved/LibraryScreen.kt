package dev.taiphuong.motif.feature.library.impl.saved

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.designsystem.MotifIcons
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
import dev.taiphuong.motif.feature.library.impl.library_design_of_the_day
import dev.taiphuong.motif.feature.library.impl.library_saved_empty
import dev.taiphuong.motif.feature.library.impl.library_saved_empty_hint
import dev.taiphuong.motif.feature.library.impl.library_tag_all
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun LibraryScreen(
    viewModel: LibraryViewModel,
    openDesign: DesignId?,
    designToShow: DesignId?,
    isOnTop: Boolean,
    onShowDetail: (DesignId, String?) -> Unit,
    onNavigate: (NavKey) -> Unit,
    onShowView: (NavKey) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val showsTwoPanes = LocalShowsTwoPanes.current
    val showDetail = { id: DesignId -> onShowDetail(id, state.selectedTag) }
    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            is LibraryEffect.ShowDetail -> showDetail(effect.id)
            is LibraryEffect.Navigate -> onNavigate(effect.key)
            is LibraryEffect.ShowView -> onShowView(effect.key)
        }
    }
    if (showsTwoPanes && isOnTop) {
        SelectFirstDesign(firstDesign = state.cells.firstOrNull()?.id, onSelect = showDetail)
    }
    LibraryContent(
        state = state,
        selectedDesign = openDesign.takeIf { showsTwoPanes },
        designToShow = designToShow,
        onIntent = viewModel::onIntent,
    )
}

@Composable
internal fun LibraryContent(
    state: LibraryUiState,
    selectedDesign: DesignId?,
    onIntent: (LibraryIntent) -> Unit,
    modifier: Modifier = Modifier,
    designToShow: DesignId? = null,
) {
    LibraryScaffold(
        modifier = modifier,
        actions = {
            if (state.showsDesignOfTheDay) {
                DesignOfTheDayButton(onClick = { onIntent(LibraryIntent.OpenDesignOfTheDay) })
            }
        },
    ) { barPadding ->
        SavedDesigns(state, selectedDesign, designToShow, onIntent, barPadding)
    }
}

@Composable
private fun DesignOfTheDayButton(onClick: () -> Unit) {
    FilledTonalIconButton(onClick = onClick, modifier = Modifier.padding(end = 12.dp)) {
        Icon(
            painter = painterResource(MotifIcons.AddToHomeScreen),
            contentDescription = stringResource(Res.string.library_design_of_the_day),
        )
    }
}

@Composable
private fun SavedDesigns(
    state: LibraryUiState,
    selectedDesign: DesignId?,
    designToShow: DesignId?,
    onIntent: (LibraryIntent) -> Unit,
    barPadding: PaddingValues,
) {
    val onShowView = { key: NavKey -> onIntent(LibraryIntent.ShowView(key)) }
    if (state.cells.isEmpty() && !state.isLoading) {
        Column(Modifier.padding(barPadding)) {
            LibraryViewSwitch(LibraryView.SAVED, onShowView, Modifier.padding(16.dp))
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
            designToShow = designToShow,
            header = if (state.isLoading) {
                null
            } else {
                { SavedHeader(state, { onIntent(LibraryIntent.SelectTag(it)) }, onShowView) }
            },
        )
    }
}

@Composable
private fun SavedHeader(state: LibraryUiState, onTagSelect: (String?) -> Unit, onShowView: (NavKey) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        LibraryViewSwitch(LibraryView.SAVED, onShowView)
        ChoiceChips(
            choices = listOf(null) + state.tags,
            selectedChoice = state.selectedTag,
            onSelect = onTagSelect,
            label = { tag -> tag ?: stringResource(Res.string.library_tag_all) },
        )
    }
}
