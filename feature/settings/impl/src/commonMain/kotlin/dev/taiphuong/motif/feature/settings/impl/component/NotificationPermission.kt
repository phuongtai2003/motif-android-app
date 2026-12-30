package dev.taiphuong.motif.feature.settings.impl.component

import androidx.compose.runtime.Composable

@Composable
internal expect fun rememberNotificationQuestion(onAnswered: () -> Unit): () -> Unit
