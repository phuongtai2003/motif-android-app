package dev.taiphuong.motif.feature.settings.impl.component

import androidx.compose.runtime.Composable

internal actual val canOpenPhoneSettings: Boolean = false

@Composable
internal actual fun rememberPhoneSettings(): () -> Unit = {}
