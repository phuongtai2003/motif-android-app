package dev.taiphuong.motif.feature.settings.impl

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import dev.taiphuong.motif.domain.generation.ModelInfo

@Composable
internal fun ModelQuestions(state: AiModelsUiState, onAction: (AiModelsAction) -> Unit) {
    state.deleteQuestion?.let { DeleteQuestion(it, onAction) }
}

@Composable
private fun DeleteQuestion(model: ModelInfo, onAction: (AiModelsAction) -> Unit) {
    val size = LocalResources.current.sizeText(model.sizeBytes)
    QuestionDialog(
        title = stringResource(R.string.settings_model_delete_question, model.name),
        text = stringResource(R.string.settings_model_delete_explanation, size),
        confirmLabel = stringResource(R.string.settings_model_delete),
        onConfirm = { onAction(AiModelsAction.ConfirmDelete) },
        onDismiss = { onAction(AiModelsAction.DismissDelete) },
    )
}

@Composable
private fun QuestionDialog(
    title: String,
    text: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { DialogButton(confirmLabel, onConfirm) },
        dismissButton = { DialogButton(stringResource(R.string.settings_model_cancel), onDismiss) },
        title = { Text(title) },
        text = { Text(text) },
    )
}

@Composable
private fun DialogButton(label: String, onClick: () -> Unit) {
    TextButton(onClick = onClick) { Text(label) }
}
