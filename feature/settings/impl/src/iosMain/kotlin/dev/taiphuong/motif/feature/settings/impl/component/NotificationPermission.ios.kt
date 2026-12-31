package dev.taiphuong.motif.feature.settings.impl.component

import androidx.compose.runtime.Composable

@Composable
internal actual fun rememberNotificationQuestion(onAnswered: () -> Unit): () -> Unit = onAnswered
