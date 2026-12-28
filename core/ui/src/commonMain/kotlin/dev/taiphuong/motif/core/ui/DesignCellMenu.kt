package dev.taiphuong.motif.core.ui

import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource

internal data class CellAction(val label: String, val onPick: () -> Unit)

@Composable
internal fun cellActions(
    isSaved: Boolean,
    onSavedChange: (Boolean) -> Unit,
    onAddToCollection: () -> Unit,
    onRemoveFromCollection: (() -> Unit)?,
): List<CellAction> {
    val saveLabel = stringResource(if (isSaved) R.string.design_grid_remove_from_saved else R.string.design_grid_save)
    val addLabel = stringResource(R.string.design_grid_add_to_collection)
    val removeLabel = stringResource(R.string.design_grid_remove_from_collection)
    return listOfNotNull(
        CellAction(saveLabel) { onSavedChange(!isSaved) },
        CellAction(addLabel, onAddToCollection),
        onRemoveFromCollection?.let { CellAction(removeLabel, it) },
    )
}

@Composable
internal fun DesignCellMenu(isOpen: Boolean, actions: List<CellAction>, onClose: () -> Unit) {
    DropdownMenu(expanded = isOpen, onDismissRequest = onClose) {
        actions.forEach { action ->
            DropdownMenuItem(
                text = { Text(action.label) },
                onClick = {
                    onClose()
                    action.onPick()
                },
            )
        }
    }
}
