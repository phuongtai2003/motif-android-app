package dev.taiphuong.motif.feature.settings.impl

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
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
    Row(modifier = modifier, horizontalArrangement = Arrangement.End) {
        when {
            item.state == ModelState.NotInstalled() -> ModelButton(
                label = stringResource(R.string.settings_model_download),
                spokenLabel = stringResource(R.string.settings_model_download_name, model.name),
                enabled = canStartDownload,
                onClick = { onAction(AiModelsAction.Download(model.id)) },
            )

            item.state == ModelState.Ready && !item.isPicked -> ModelButton(
                label = stringResource(R.string.settings_model_use),
                spokenLabel = stringResource(R.string.settings_model_use_name, model.name),
                onClick = { onAction(AiModelsAction.Use(model.id)) },
            )
        }
    }
}

@Composable
private fun ModelButton(label: String, spokenLabel: String, onClick: () -> Unit, enabled: Boolean = true) {
    Button(
        onClick = onClick,
        modifier = Modifier.semantics { contentDescription = spokenLabel },
        enabled = enabled,
    ) {
        Text(label)
    }
}
