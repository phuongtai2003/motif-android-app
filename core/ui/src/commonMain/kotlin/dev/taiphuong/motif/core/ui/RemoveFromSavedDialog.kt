package dev.taiphuong.motif.core.ui

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource

@Composable
fun RemoveFromSavedDialog(collectionCount: Int, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(stringResource(R.string.remove_from_saved_confirm)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.remove_from_saved_cancel)) }
        },
        title = { Text(stringResource(R.string.remove_from_saved_title)) },
        text = {
            Text(pluralStringResource(R.plurals.remove_from_saved_collections, collectionCount, collectionCount))
        },
    )
}
