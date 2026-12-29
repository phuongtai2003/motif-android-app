package dev.taiphuong.motif.feature.settings.impl.aimodels.component

import androidx.compose.runtime.Composable
import dev.taiphuong.motif.feature.settings.impl.aimodels.AiModelsAction

@Composable
internal actual fun withNotificationQuestion(onAction: (AiModelsAction) -> Unit): (AiModelsAction) -> Unit = onAction
