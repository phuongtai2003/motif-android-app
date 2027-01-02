package dev.taiphuong.motif.feature.settings.impl.aimodels.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import dev.taiphuong.motif.core.designsystem.button.MainButton
import dev.taiphuong.motif.core.designsystem.button.QuietButton
import dev.taiphuong.motif.domain.generation.model.ModelInfo
import dev.taiphuong.motif.domain.generation.repository.ModelItem
import dev.taiphuong.motif.domain.generation.repository.ModelState
import dev.taiphuong.motif.feature.settings.impl.Res
import dev.taiphuong.motif.feature.settings.impl.aimodels.AiModelsIntent
import dev.taiphuong.motif.feature.settings.impl.aimodels.canBeDeleted
import dev.taiphuong.motif.feature.settings.impl.settings_model_continue
import dev.taiphuong.motif.feature.settings.impl.settings_model_continue_name
import dev.taiphuong.motif.feature.settings.impl.settings_model_delete
import dev.taiphuong.motif.feature.settings.impl.settings_model_delete_name
import dev.taiphuong.motif.feature.settings.impl.settings_model_download
import dev.taiphuong.motif.feature.settings.impl.settings_model_download_name
import dev.taiphuong.motif.feature.settings.impl.settings_model_retry
import dev.taiphuong.motif.feature.settings.impl.settings_model_retry_name
import dev.taiphuong.motif.feature.settings.impl.settings_model_stop
import dev.taiphuong.motif.feature.settings.impl.settings_model_stop_name
import dev.taiphuong.motif.feature.settings.impl.settings_model_use
import dev.taiphuong.motif.feature.settings.impl.settings_model_use_name
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ModelButtons(
    item: ModelItem,
    canStartDownload: Boolean,
    onIntent: (AiModelsIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.End) {
        if (item.state.canBeDeleted()) DeleteButton(item.info, onIntent)
        ButtonsOfState(item, canStartDownload, onIntent)
    }
}

@Composable
private fun ButtonsOfState(item: ModelItem, canStartDownload: Boolean, onIntent: (AiModelsIntent) -> Unit) {
    val model = item.info
    when (val state = item.state) {
        is ModelState.NotInstalled ->
            DownloadOrContinueButton(model, state.savedBytes, canStartDownload, onIntent)

        is ModelState.WaitingForWifi, is ModelState.Downloading, ModelState.Checking -> StopButton(model, onIntent)

        ModelState.Ready -> if (!item.isPicked) UseButton(model, onIntent)

        is ModelState.Failed -> RetryButton(model, canStartDownload, onIntent)
    }
}

@Composable
private fun DownloadOrContinueButton(
    model: ModelInfo,
    savedBytes: Long,
    enabled: Boolean,
    onIntent: (AiModelsIntent) -> Unit,
) {
    val isPaused = savedBytes > 0
    ModelButton(
        label = if (isPaused) Res.string.settings_model_continue else Res.string.settings_model_download,
        spokenLabel = if (isPaused) {
            Res.string.settings_model_continue_name
        } else {
            Res.string.settings_model_download_name
        },
        modelName = model.name,
        onClick = { onIntent(AiModelsIntent.Download(model.id)) },
        enabled = enabled,
    )
}

@Composable
private fun RetryButton(model: ModelInfo, enabled: Boolean, onIntent: (AiModelsIntent) -> Unit) {
    ModelButton(
        label = Res.string.settings_model_retry,
        spokenLabel = Res.string.settings_model_retry_name,
        modelName = model.name,
        onClick = { onIntent(AiModelsIntent.Download(model.id)) },
        enabled = enabled,
    )
}

@Composable
private fun StopButton(model: ModelInfo, onIntent: (AiModelsIntent) -> Unit) {
    ModelButton(
        label = Res.string.settings_model_stop,
        spokenLabel = Res.string.settings_model_stop_name,
        modelName = model.name,
        onClick = { onIntent(AiModelsIntent.Stop(model.id)) },
        colors = ButtonDefaults.filledTonalButtonColors(),
    )
}

@Composable
private fun UseButton(model: ModelInfo, onIntent: (AiModelsIntent) -> Unit) {
    ModelButton(
        label = Res.string.settings_model_use,
        spokenLabel = Res.string.settings_model_use_name,
        modelName = model.name,
        onClick = { onIntent(AiModelsIntent.Use(model.id)) },
    )
}

@Composable
private fun DeleteButton(model: ModelInfo, onIntent: (AiModelsIntent) -> Unit) {
    QuietButton(onClick = { onIntent(AiModelsIntent.AskToDelete(model.id)) }) {
        ButtonLabel(Res.string.settings_model_delete, Res.string.settings_model_delete_name, model.name)
    }
}

@Composable
private fun ModelButton(
    label: StringResource,
    spokenLabel: StringResource,
    modelName: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    colors: ButtonColors = ButtonDefaults.buttonColors(),
) {
    MainButton(onClick = onClick, enabled = enabled, colors = colors) {
        ButtonLabel(label, spokenLabel, modelName)
    }
}

@Composable
private fun ButtonLabel(label: StringResource, spokenLabel: StringResource, modelName: String) {
    val spokenText = stringResource(spokenLabel, modelName)
    Text(text = stringResource(label), modifier = Modifier.semantics { contentDescription = spokenText })
}
