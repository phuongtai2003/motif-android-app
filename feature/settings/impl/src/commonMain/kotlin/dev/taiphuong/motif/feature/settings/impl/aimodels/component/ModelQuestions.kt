package dev.taiphuong.motif.feature.settings.impl.aimodels.component

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import dev.taiphuong.motif.core.designsystem.button.QuietButton
import dev.taiphuong.motif.core.designsystem.withPhoneDigits
import dev.taiphuong.motif.domain.generation.repository.ModelItem
import dev.taiphuong.motif.feature.settings.impl.Res
import dev.taiphuong.motif.feature.settings.impl.aimodels.AiModelsIntent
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
internal fun ModelQuestions(state: AiModelsUiState, onIntent: (AiModelsIntent) -> Unit) {
    state.deleteQuestion?.let(state::findModel)?.let { DeleteQuestion(it, onIntent) }
    state.memoryQuestion?.let { MemoryWarning(it, onIntent) }
}

@Composable
private fun DeleteQuestion(item: ModelItem, onIntent: (AiModelsIntent) -> Unit) {
    val size = sizeText(item.state.partialBytes() ?: item.info.sizeBytes)
    QuestionDialog(
        title = stringResource(Res.string.settings_model_delete_question, item.info.name),
        text = stringResource(Res.string.settings_model_delete_explanation, size),
        confirmLabel = stringResource(Res.string.settings_model_delete),
        onConfirm = { onIntent(AiModelsIntent.ConfirmDelete) },
        onDismiss = { onIntent(AiModelsIntent.DismissDelete) },
    )
}

@Composable
private fun MemoryWarning(question: MemoryQuestion, onIntent: (AiModelsIntent) -> Unit) {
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
        onConfirm = { onIntent(AiModelsIntent.ConfirmMemoryWarning) },
        onDismiss = { onIntent(AiModelsIntent.DismissMemoryWarning) },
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
    QuietButton(onClick = onClick) { Text(label) }
}
