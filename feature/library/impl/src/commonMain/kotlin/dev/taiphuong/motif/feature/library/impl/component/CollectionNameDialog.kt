package dev.taiphuong.motif.feature.library.impl.component

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.maxTextLength
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.button.QuietButton
import dev.taiphuong.motif.core.designsystem.withPhoneDigits
import dev.taiphuong.motif.domain.design.repository.CollectionWriteResult
import dev.taiphuong.motif.domain.design.rule.COLLECTION_NAME_MAX_LENGTH
import dev.taiphuong.motif.domain.design.rule.CollectionNameProblem
import dev.taiphuong.motif.feature.library.impl.Res
import dev.taiphuong.motif.feature.library.impl.library_name
import dev.taiphuong.motif.feature.library.impl.library_name_cancel
import dev.taiphuong.motif.feature.library.impl.library_name_empty
import dev.taiphuong.motif.feature.library.impl.library_name_invisible
import dev.taiphuong.motif.feature.library.impl.library_name_length
import dev.taiphuong.motif.feature.library.impl.library_name_not_saved
import dev.taiphuong.motif.feature.library.impl.library_name_taken
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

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
    val confirm = {
        val currentName = typedName ?: firstName
        if (currentName.isNotBlank()) onConfirm(currentName)
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            QuietButton(onClick = confirm, enabled = name.isNotBlank()) { Text(confirmLabel) }
        },
        dismissButton = {
            QuietButton(onClick = onDismiss) { Text(stringResource(Res.string.library_name_cancel)) }
        },
        title = { Text(title) },
        text = {
            NameField(
                name = name,
                error = lastResult?.nameError()?.let { stringResource(it) },
                onNameChange = { if (it.length <= COLLECTION_NAME_MAX_LENGTH) typedName = it },
                onDone = confirm,
            )
        },
    )
}

@Composable
private fun NameField(name: String, error: String?, onNameChange: (String) -> Unit, onDone: () -> Unit) {
    OutlinedTextField(
        value = name,
        onValueChange = onNameChange,
        label = { Text(stringResource(Res.string.library_name)) },
        isError = error != null,
        supportingText = {
            Row {
                Text(text = error.orEmpty(), modifier = Modifier.weight(1f).clearAndSetSemantics {})
                Text(
                    stringResource(
                        Res.string.library_name_length,
                        name.length.withPhoneDigits(),
                        COLLECTION_NAME_MAX_LENGTH.withPhoneDigits(),
                    ),
                )
            }
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Sentences,
            imeAction = ImeAction.Done,
        ),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
        modifier = Modifier.width(NameFieldWidth).semantics {
            maxTextLength = COLLECTION_NAME_MAX_LENGTH
            if (error != null) error(error)
        },
    )
}

private fun CollectionWriteResult.nameError(): StringResource? = when (this) {
    is CollectionWriteResult.Written -> null

    is CollectionWriteResult.NameRefused -> when (problem) {
        CollectionNameProblem.EMPTY -> Res.string.library_name_empty
        CollectionNameProblem.INVISIBLE_CHARACTER -> Res.string.library_name_invisible
        CollectionNameProblem.TAKEN -> Res.string.library_name_taken
        CollectionNameProblem.TOO_LONG -> Res.string.library_name_not_saved
    }

    CollectionWriteResult.Failed -> Res.string.library_name_not_saved
}
