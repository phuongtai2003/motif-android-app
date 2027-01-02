package dev.taiphuong.motif.feature.library.impl.collection

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.designsystem.button.QuietButton
import dev.taiphuong.motif.core.designsystem.component.ColorClouds
import dev.taiphuong.motif.core.designsystem.component.MessageHost
import dev.taiphuong.motif.core.designsystem.component.showMessage
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.navigation.CollectEffects
import dev.taiphuong.motif.core.navigation.LocalShowsTwoPanes
import dev.taiphuong.motif.core.ui.DesignGrid
import dev.taiphuong.motif.core.ui.SelectFirstDesign
import dev.taiphuong.motif.feature.library.impl.Res
import dev.taiphuong.motif.feature.library.impl.collection.component.CollectionTopBar
import dev.taiphuong.motif.feature.library.impl.component.CollectionNameDialog
import dev.taiphuong.motif.feature.library.impl.component.EmptyState
import dev.taiphuong.motif.feature.library.impl.library_collection_empty
import dev.taiphuong.motif.feature.library.impl.library_collection_empty_hint
import dev.taiphuong.motif.feature.library.impl.library_could_not_delete
import dev.taiphuong.motif.feature.library.impl.library_could_not_remove
import dev.taiphuong.motif.feature.library.impl.library_delete
import dev.taiphuong.motif.feature.library.impl.library_delete_cancel
import dev.taiphuong.motif.feature.library.impl.library_delete_hint
import dev.taiphuong.motif.feature.library.impl.library_delete_title
import dev.taiphuong.motif.feature.library.impl.library_name_save
import dev.taiphuong.motif.feature.library.impl.library_rename_collection
import kotlinx.coroutines.flow.Flow
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun CollectionScreen(
    viewModel: CollectionViewModel,
    openDesign: DesignId?,
    designToShow: DesignId?,
    isOnTop: Boolean,
    onShowDetail: (DesignId) -> Unit,
    onNavigate: (NavKey) -> Unit,
    onGoBack: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val showsTwoPanes = LocalShowsTwoPanes.current
    val snackbarHostState = remember { SnackbarHostState() }
    CollectionEffects(viewModel.effects, snackbarHostState, onShowDetail, onNavigate, onGoBack)
    if (showsTwoPanes && isOnTop) {
        SelectFirstDesign(firstDesign = state.cells.firstOrNull()?.id, onSelect = onShowDetail)
    }
    CollectionContent(
        state = state,
        snackbarHostState = snackbarHostState,
        selectedDesign = openDesign.takeIf { showsTwoPanes },
        designToShow = designToShow,
        onIntent = viewModel::onIntent,
    )
}

@Composable
private fun CollectionEffects(
    effects: Flow<CollectionEffect>,
    snackbarHostState: SnackbarHostState,
    onShowDetail: (DesignId) -> Unit,
    onNavigate: (NavKey) -> Unit,
    onGoBack: () -> Unit,
) {
    val messageTexts = CollectionMessage.entries.associateWith { stringResource(it.text) }
    val snackbarScope = rememberCoroutineScope()
    CollectEffects(effects) { effect ->
        when (effect) {
            is CollectionEffect.ShowDetail -> onShowDetail(effect.id)

            is CollectionEffect.Navigate -> onNavigate(effect.key)

            is CollectionEffect.ShowMessage ->
                snackbarScope.showMessage(snackbarHostState, messageTexts.getValue(effect.message))

            CollectionEffect.GoBack -> onGoBack()
        }
    }
}

private val CollectionMessage.text: StringResource
    get() = when (this) {
        CollectionMessage.COULD_NOT_DELETE -> Res.string.library_could_not_delete
        CollectionMessage.COULD_NOT_REMOVE -> Res.string.library_could_not_remove
    }

@Composable
internal fun CollectionContent(
    state: CollectionUiState,
    snackbarHostState: SnackbarHostState,
    selectedDesign: DesignId?,
    onIntent: (CollectionIntent) -> Unit,
    modifier: Modifier = Modifier,
    designToShow: DesignId? = null,
) {
    var asksToDelete by rememberSaveable { mutableStateOf(false) }
    Box(modifier) {
        ColorClouds(Modifier.matchParentSize())
        Scaffold(
            topBar = {
                CollectionTopBar(
                    name = state.name,
                    onBack = { onIntent(CollectionIntent.GoBack) },
                    onRename = { onIntent(CollectionIntent.StartRename) },
                    onDelete = { asksToDelete = true },
                )
            },
            snackbarHost = { MessageHost(snackbarHostState) },
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onBackground,
        ) { barPadding ->
            CollectionDesigns(state, selectedDesign, designToShow, onIntent, barPadding)
        }
    }
    if (state.isRenaming) {
        CollectionNameDialog(
            title = stringResource(Res.string.library_rename_collection),
            confirmLabel = stringResource(Res.string.library_name_save),
            lastResult = state.lastRenameResult,
            onConfirm = { onIntent(CollectionIntent.Rename(it)) },
            onDismiss = { onIntent(CollectionIntent.DismissRename) },
            firstName = state.name,
        )
    }
    if (asksToDelete && !state.isLoading) {
        DeleteDialog(
            name = state.name,
            onConfirm = {
                asksToDelete = false
                onIntent(CollectionIntent.Delete)
            },
            onDismiss = { asksToDelete = false },
        )
    }
}

@Composable
private fun CollectionDesigns(
    state: CollectionUiState,
    selectedDesign: DesignId?,
    designToShow: DesignId?,
    onIntent: (CollectionIntent) -> Unit,
    barPadding: PaddingValues,
) {
    if (state.cells.isEmpty() && !state.isLoading) {
        EmptyState(
            title = stringResource(Res.string.library_collection_empty),
            hint = stringResource(Res.string.library_collection_empty_hint),
            modifier = Modifier.padding(barPadding),
        )
    } else {
        DesignGrid(
            cells = state.cells,
            onDesignClick = { onIntent(CollectionIntent.OpenDesign(it)) },
            onSavedChange = { id, isSaved -> onIntent(CollectionIntent.SetSaved(id, isSaved)) },
            onAddToCollection = { onIntent(CollectionIntent.AddToCollection(it)) },
            contentPadding = barPadding,
            selectedDesign = selectedDesign,
            designToShow = designToShow,
            onRemoveFromCollection = { id -> onIntent(CollectionIntent.RemoveDesign(id)) },
        )
    }
}

@Composable
private fun DeleteDialog(name: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            QuietButton(onClick = onConfirm) { Text(stringResource(Res.string.library_delete)) }
        },
        dismissButton = {
            QuietButton(onClick = onDismiss) { Text(stringResource(Res.string.library_delete_cancel)) }
        },
        title = { Text(stringResource(Res.string.library_delete_title, name)) },
        text = { Text(stringResource(Res.string.library_delete_hint)) },
    )
}
