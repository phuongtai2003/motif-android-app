package dev.taiphuong.motif.feature.settings.impl.aimodels

import androidx.compose.runtime.Composable

@Composable
internal actual fun withNotificationQuestion(onAction: (AiModelsAction) -> Unit): (AiModelsAction) -> Unit = onAction
