package dev.taiphuong.motif.feature.detail.impl.component

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import dev.taiphuong.motif.feature.detail.impl.Res
import dev.taiphuong.motif.feature.detail.impl.detail_discard
import dev.taiphuong.motif.feature.detail.impl.detail_keep_changes
import dev.taiphuong.motif.feature.detail.impl.detail_keep_changes_hint
import dev.taiphuong.motif.feature.detail.impl.detail_save_as_new
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun KeepChangesDialog(onSaveAsNew: () -> Unit, onDiscard: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onSaveAsNew) { Text(stringResource(Res.string.detail_save_as_new)) }
        },
        dismissButton = {
            TextButton(onClick = onDiscard) { Text(stringResource(Res.string.detail_discard)) }
        },
        title = { Text(stringResource(Res.string.detail_keep_changes)) },
        text = { Text(stringResource(Res.string.detail_keep_changes_hint)) },
    )
}
