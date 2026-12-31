package dev.taiphuong.motif.feature.settings.impl.aimodels.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import dev.taiphuong.motif.domain.generation.model.ModelId
import dev.taiphuong.motif.feature.settings.impl.aimodels.AiModelsIntent
import dev.taiphuong.motif.feature.settings.impl.component.rememberNotificationQuestion

@Composable
internal fun withNotificationQuestion(onIntent: (AiModelsIntent) -> Unit): (AiModelsIntent) -> Unit {
    var waitingModelId by rememberSaveable { mutableStateOf<String?>(null) }
    val askAndDownload = rememberNotificationQuestion {
        waitingModelId?.let { onIntent(AiModelsIntent.Download(ModelId(it))) }
        waitingModelId = null
    }
    return { intent ->
        if (intent is AiModelsIntent.Download) {
            waitingModelId = intent.id.value
            askAndDownload()
        } else {
            onIntent(intent)
        }
    }
}
