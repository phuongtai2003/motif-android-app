package dev.taiphuong.motif.core.ui

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import dev.taiphuong.motif.core.designsystem.withPhoneDigits
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun RemoveFromSavedDialog(collectionCount: Int, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(stringResource(Res.string.remove_from_saved_confirm)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(Res.string.remove_from_saved_cancel)) }
        },
        title = { Text(stringResource(Res.string.remove_from_saved_title)) },
        text = {
            Text(
                pluralStringResource(
                    Res.plurals.remove_from_saved_collections,
                    collectionCount,
                    collectionCount.withPhoneDigits(),
                ),
            )
        },
    )
}
