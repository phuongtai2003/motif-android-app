package dev.taiphuong.motif.feature.library.impl.collection

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import dev.taiphuong.motif.core.designsystem.component.ColorClouds
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.ui.DesignGrid
import dev.taiphuong.motif.feature.library.impl.Res
import dev.taiphuong.motif.feature.library.impl.collection.component.CollectionMessageSnackbar
import dev.taiphuong.motif.feature.library.impl.collection.component.CollectionTopBar
import dev.taiphuong.motif.feature.library.impl.component.CollectionNameDialog
import dev.taiphuong.motif.feature.library.impl.component.EmptyState
import dev.taiphuong.motif.feature.library.impl.library_collection_empty
import dev.taiphuong.motif.feature.library.impl.library_collection_empty_hint
import dev.taiphuong.motif.feature.library.impl.library_delete
import dev.taiphuong.motif.feature.library.impl.library_delete_cancel
import dev.taiphuong.motif.feature.library.impl.library_delete_hint
import dev.taiphuong.motif.feature.library.impl.library_delete_title
import dev.taiphuong.motif.feature.library.impl.library_name_save
import dev.taiphuong.motif.feature.library.impl.library_rename_collection
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun CollectionScreen(
    state: CollectionUiState,
    selectedDesign: DesignId?,
    onBack: () -> Unit,
    onDesignClick: (DesignId) -> Unit,
    onAddToCollection: (DesignId) -> Unit,
    onAction: (CollectionAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    var asksToDelete by rememberSaveable { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    CollectionMessageSnackbar(
        message = state.message,
        snackbarHostState = snackbarHostState,
        onMessageDismiss = { onAction(CollectionAction.DismissMessage) },
    )
    Box(modifier) {
        ColorClouds(Modifier.matchParentSize())
        Scaffold(
            topBar = {
                CollectionTopBar(
                    name = state.name,
                    onBack = onBack,
                    onRename = { onAction(CollectionAction.StartRename) },
                    onDelete = { asksToDelete = true },
                )
            },
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onBackground,
        ) { barPadding ->
            CollectionDesigns(state, selectedDesign, onDesignClick, onAddToCollection, onAction, barPadding)
        }
    }
    if (state.isRenaming) {
        CollectionNameDialog(
            title = stringResource(Res.string.library_rename_collection),
            confirmLabel = stringResource(Res.string.library_name_save),
            lastResult = state.lastRenameResult,
            onConfirm = { onAction(CollectionAction.Rename(it)) },
            onDismiss = { onAction(CollectionAction.DismissRename) },
            firstName = state.name,
        )
    }
    if (asksToDelete && !state.isLoading) {
        DeleteDialog(
            name = state.name,
            onConfirm = {
                asksToDelete = false
                onAction(CollectionAction.Delete)
            },
            onDismiss = { asksToDelete = false },
        )
    }
}

@Composable
private fun CollectionDesigns(
    state: CollectionUiState,
    selectedDesign: DesignId?,
    onDesignClick: (DesignId) -> Unit,
    onAddToCollection: (DesignId) -> Unit,
    onAction: (CollectionAction) -> Unit,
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
            onDesignClick = onDesignClick,
            onSavedChange = { id, isSaved -> onAction(CollectionAction.SetSaved(id, isSaved)) },
            onAddToCollection = onAddToCollection,
            contentPadding = barPadding,
            selectedDesign = selectedDesign,
            onRemoveFromCollection = { id -> onAction(CollectionAction.RemoveDesign(id)) },
        )
    }
}

@Composable
private fun DeleteDialog(name: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(stringResource(Res.string.library_delete)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(Res.string.library_delete_cancel)) }
        },
        title = { Text(stringResource(Res.string.library_delete_title, name)) },
        text = { Text(stringResource(Res.string.library_delete_hint)) },
    )
}
