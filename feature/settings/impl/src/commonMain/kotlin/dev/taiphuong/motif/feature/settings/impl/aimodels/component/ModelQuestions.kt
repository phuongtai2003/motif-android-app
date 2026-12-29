package dev.taiphuong.motif.feature.settings.impl.aimodels.component

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import dev.taiphuong.motif.core.designsystem.withPhoneDigits
import dev.taiphuong.motif.domain.generation.repository.ModelItem
import dev.taiphuong.motif.feature.settings.impl.Res
import dev.taiphuong.motif.feature.settings.impl.aimodels.AiModelsAction
import dev.taiphuong.motif.feature.settings.impl.aimodels.AiModelsUiState
import dev.taiphuong.motif.feature.settings.impl.aimodels.MemoryQuestion
import dev.taiphuong.motif.feature.settings.impl.aimodels.partialBytes
import dev.taiphuong.motif.feature.settings.impl.settings_model_cancel
import dev.taiphuong.motif.feature.settings.impl.settings_model_delete
import dev.taiphuong.motif.feature.settings.impl.settings_model_delete_explanation
import dev.taiphuong.motif.feature.settings.impl.settings_model_delete_question
import dev.taiphuong.motif.feature.settings.impl.settings_model_download_anyway
import dev.taiphuong.motif.feature.settings.impl.settings_model_memory_explanation
import dev.taiphuong.motif.feature.settings.impl.settings_model_memory_question
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ModelQuestions(state: AiModelsUiState, onAction: (AiModelsAction) -> Unit) {
    state.deleteQuestion?.let(state::findModel)?.let { DeleteQuestion(it, onAction) }
    state.memoryQuestion?.let { MemoryWarning(it, onAction) }
}

@Composable
private fun DeleteQuestion(item: ModelItem, onAction: (AiModelsAction) -> Unit) {
    val size = sizeText(item.state.partialBytes() ?: item.info.sizeBytes)
    QuestionDialog(
        title = stringResource(Res.string.settings_model_delete_question, item.info.name),
        text = stringResource(Res.string.settings_model_delete_explanation, size),
        confirmLabel = stringResource(Res.string.settings_model_delete),
        onConfirm = { onAction(AiModelsAction.ConfirmDelete) },
        onDismiss = { onAction(AiModelsAction.DismissDelete) },
    )
}

@Composable
private fun MemoryWarning(question: MemoryQuestion, onAction: (AiModelsAction) -> Unit) {
    val model = question.model
    QuestionDialog(
        title = stringResource(Res.string.settings_model_memory_question),
        text = stringResource(
            Res.string.settings_model_memory_explanation,
            model.name,
            model.memoryGb.withPhoneDigits(),
            question.phoneMemoryGb.withPhoneDigits(),
        ),
        confirmLabel = stringResource(Res.string.settings_model_download_anyway),
        onConfirm = { onAction(AiModelsAction.ConfirmMemoryWarning) },
        onDismiss = { onAction(AiModelsAction.DismissMemoryWarning) },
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
        dismissButton = { DialogButton(stringResource(Res.string.settings_model_cancel), onDismiss) },
        title = { Text(title) },
        text = { Text(text) },
    )
}

@Composable
private fun DialogButton(label: String, onClick: () -> Unit) {
    TextButton(onClick = onClick) { Text(label) }
}
