package dev.taiphuong.motif.feature.settings.impl.aimodels

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import dev.taiphuong.motif.domain.generation.ModelInfo
import dev.taiphuong.motif.domain.generation.ModelItem
import dev.taiphuong.motif.domain.generation.ModelState
import dev.taiphuong.motif.feature.settings.impl.R

@Composable
internal fun ModelButtons(
    item: ModelItem,
    canStartDownload: Boolean,
    onAction: (AiModelsAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.End) {
        if (item.state.canBeDeleted()) DeleteButton(item.info, onAction)
        ButtonsOfState(item, canStartDownload, onAction)
    }
}

@Composable
private fun ButtonsOfState(item: ModelItem, canStartDownload: Boolean, onAction: (AiModelsAction) -> Unit) {
    val model = item.info
    when (val state = item.state) {
        is ModelState.NotInstalled ->
            DownloadOrContinueButton(model, state.savedBytes, canStartDownload, onAction)

        is ModelState.WaitingForWifi, is ModelState.Downloading, ModelState.Checking -> StopButton(model, onAction)

        ModelState.Ready -> if (!item.isPicked) UseButton(model, onAction)

        is ModelState.Failed -> RetryButton(model, canStartDownload, onAction)
    }
}

@Composable
private fun DownloadOrContinueButton(
    model: ModelInfo,
    savedBytes: Long,
    enabled: Boolean,
    onAction: (AiModelsAction) -> Unit,
) {
    val isPaused = savedBytes > 0
    ModelButton(
        label = if (isPaused) R.string.settings_model_continue else R.string.settings_model_download,
        spokenLabel = if (isPaused) R.string.settings_model_continue_name else R.string.settings_model_download_name,
        modelName = model.name,
        onClick = { onAction(AiModelsAction.Download(model.id)) },
        enabled = enabled,
    )
}

@Composable
private fun RetryButton(model: ModelInfo, enabled: Boolean, onAction: (AiModelsAction) -> Unit) {
    ModelButton(
        label = R.string.settings_model_retry,
        spokenLabel = R.string.settings_model_retry_name,
        modelName = model.name,
        onClick = { onAction(AiModelsAction.Download(model.id)) },
        enabled = enabled,
    )
}

@Composable
private fun StopButton(model: ModelInfo, onAction: (AiModelsAction) -> Unit) {
    ModelButton(
        label = R.string.settings_model_stop,
        spokenLabel = R.string.settings_model_stop_name,
        modelName = model.name,
        onClick = { onAction(AiModelsAction.Stop(model.id)) },
        colors = ButtonDefaults.filledTonalButtonColors(),
    )
}

@Composable
private fun UseButton(model: ModelInfo, onAction: (AiModelsAction) -> Unit) {
    ModelButton(
        label = R.string.settings_model_use,
        spokenLabel = R.string.settings_model_use_name,
        modelName = model.name,
        onClick = { onAction(AiModelsAction.Use(model.id)) },
    )
}

@Composable
private fun DeleteButton(model: ModelInfo, onAction: (AiModelsAction) -> Unit) {
    TextButton(onClick = { onAction(AiModelsAction.AskToDelete(model.id)) }) {
        ButtonLabel(R.string.settings_model_delete, R.string.settings_model_delete_name, model.name)
    }
}

@Composable
private fun ModelButton(
    @StringRes label: Int,
    @StringRes spokenLabel: Int,
    modelName: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    colors: ButtonColors = ButtonDefaults.buttonColors(),
) {
    Button(onClick = onClick, enabled = enabled, colors = colors) {
        ButtonLabel(label, spokenLabel, modelName)
    }
}

@Composable
private fun ButtonLabel(@StringRes label: Int, @StringRes spokenLabel: Int, modelName: String) {
    val spokenText = stringResource(spokenLabel, modelName)
    Text(text = stringResource(label), modifier = Modifier.semantics { contentDescription = spokenText })
}
