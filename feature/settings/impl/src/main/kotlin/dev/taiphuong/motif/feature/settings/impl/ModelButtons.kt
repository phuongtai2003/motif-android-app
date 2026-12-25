package dev.taiphuong.motif.feature.settings.impl

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import dev.taiphuong.motif.domain.generation.ModelItem
import dev.taiphuong.motif.domain.generation.ModelState

@Composable
internal fun ModelButtons(
    item: ModelItem,
    canStartDownload: Boolean,
    onAction: (AiModelsAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val model = item.info
    val startDownload = { onAction(AiModelsAction.Download(model.id)) }
    Row(modifier = modifier, horizontalArrangement = Arrangement.End) {
        when (val state = item.state) {
            is ModelState.NotInstalled -> if (state.savedBytes == 0L) {
                ModelButton(
                    label = R.string.settings_model_download,
                    spokenLabel = R.string.settings_model_download_name,
                    modelName = model.name,
                    onClick = startDownload,
                    enabled = canStartDownload,
                )
            } else {
                ModelButton(
                    label = R.string.settings_model_continue,
                    spokenLabel = R.string.settings_model_continue_name,
                    modelName = model.name,
                    onClick = startDownload,
                    enabled = canStartDownload,
                )
            }

            is ModelState.WaitingForWifi, is ModelState.Downloading, ModelState.Checking ->
                StopButton(model.name) { onAction(AiModelsAction.Stop(model.id)) }

            ModelState.Ready -> if (!item.isPicked) {
                ModelButton(
                    label = R.string.settings_model_use,
                    spokenLabel = R.string.settings_model_use_name,
                    modelName = model.name,
                    onClick = { onAction(AiModelsAction.Use(model.id)) },
                )
            }

            is ModelState.Failed -> ModelButton(
                label = R.string.settings_model_retry,
                spokenLabel = R.string.settings_model_retry_name,
                modelName = model.name,
                onClick = startDownload,
                enabled = canStartDownload,
            )
        }
    }
}

@Composable
private fun ModelButton(
    @StringRes label: Int,
    @StringRes spokenLabel: Int,
    modelName: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
) {
    Button(onClick = onClick, modifier = Modifier.spokenAs(stringResource(spokenLabel, modelName)), enabled = enabled) {
        Text(stringResource(label))
    }
}

@Composable
private fun StopButton(modelName: String, onClick: () -> Unit) {
    val spokenLabel = stringResource(R.string.settings_model_stop_name, modelName)
    FilledTonalButton(onClick = onClick, modifier = Modifier.spokenAs(spokenLabel)) {
        Text(stringResource(R.string.settings_model_stop))
    }
}

private fun Modifier.spokenAs(label: String): Modifier = semantics { contentDescription = label }
