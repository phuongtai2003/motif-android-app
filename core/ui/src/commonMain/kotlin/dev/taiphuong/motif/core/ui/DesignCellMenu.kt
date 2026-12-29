package dev.taiphuong.motif.core.ui

import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.stringResource

internal data class CellAction(val label: String, val onPick: () -> Unit)

@Composable
internal fun cellActions(
    isSaved: Boolean,
    onSavedChange: (Boolean) -> Unit,
    onAddToCollection: () -> Unit,
    onRemoveFromCollection: (() -> Unit)?,
    onNotForMe: (() -> Unit)?,
): List<CellAction> {
    val saveLabel =
        stringResource(if (isSaved) Res.string.design_grid_remove_from_saved else Res.string.design_grid_save)
    val addLabel = stringResource(Res.string.design_grid_add_to_collection)
    val notForMeLabel = stringResource(Res.string.design_grid_not_for_me)
    val removeLabel = stringResource(Res.string.design_grid_remove_from_collection)
    return listOfNotNull(
        CellAction(saveLabel) { onSavedChange(!isSaved) },
        CellAction(addLabel, onAddToCollection),
        onNotForMe?.takeIf { !isSaved }?.let { CellAction(notForMeLabel, it) },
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
