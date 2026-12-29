package dev.taiphuong.motif.feature.settings.impl.aimodels.component

import androidx.compose.runtime.Composable
import dev.taiphuong.motif.feature.settings.impl.aimodels.AiModelsIntent

@Composable
internal actual fun withNotificationQuestion(onIntent: (AiModelsIntent) -> Unit): (AiModelsIntent) -> Unit = onIntent
