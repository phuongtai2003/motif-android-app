package dev.taiphuong.motif.feature.library.impl.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.maxTextLength
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.domain.design.COLLECTION_NAME_MAX_LENGTH
import dev.taiphuong.motif.domain.design.CollectionNameProblem
import dev.taiphuong.motif.domain.design.CollectionWriteResult
import dev.taiphuong.motif.feature.library.impl.R

private val NameFieldWidth = 272.dp

@Composable
internal fun CollectionNameDialog(
    title: String,
    confirmLabel: String,
    lastResult: CollectionWriteResult?,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
    firstName: String = "",
) {
    var typedName by rememberSaveable { mutableStateOf<String?>(null) }
    val name = typedName ?: firstName
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = { onConfirm(name) }, enabled = name.isNotBlank()) { Text(confirmLabel) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.library_name_cancel)) }
        },
        title = { Text(title) },
        text = {
            NameField(
                name = name,
                error = lastResult?.nameError()?.let { stringResource(it) },
                onNameChange = { if (it.length <= COLLECTION_NAME_MAX_LENGTH) typedName = it },
            )
        },
    )
}

@Composable
private fun NameField(name: String, error: String?, onNameChange: (String) -> Unit) {
    OutlinedTextField(
        value = name,
        onValueChange = onNameChange,
        label = { Text(stringResource(R.string.library_name)) },
        isError = error != null,
        supportingText = {
            Row {
                Text(text = error.orEmpty(), modifier = Modifier.weight(1f).clearAndSetSemantics {})
                Text(stringResource(R.string.library_name_length, name.length, COLLECTION_NAME_MAX_LENGTH))
            }
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Sentences,
            imeAction = ImeAction.Done,
        ),
        modifier = Modifier.width(NameFieldWidth).semantics {
            maxTextLength = COLLECTION_NAME_MAX_LENGTH
            if (error != null) error(error)
        },
    )
}

@StringRes
private fun CollectionWriteResult.nameError(): Int? = when (this) {
    is CollectionWriteResult.Written -> null

    is CollectionWriteResult.NameRefused -> when (problem) {
        CollectionNameProblem.EMPTY -> R.string.library_name_empty
        CollectionNameProblem.INVISIBLE_CHARACTER -> R.string.library_name_invisible
        CollectionNameProblem.TAKEN -> R.string.library_name_taken
        CollectionNameProblem.TOO_LONG -> R.string.library_name_not_saved
    }

    CollectionWriteResult.Failed -> R.string.library_name_not_saved
}
