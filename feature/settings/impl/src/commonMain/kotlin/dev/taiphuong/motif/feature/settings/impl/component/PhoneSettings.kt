package dev.taiphuong.motif.feature.settings.impl.component

import androidx.compose.runtime.Composable

internal expect val canOpenPhoneSettings: Boolean

@Composable
internal expect fun rememberPhoneSettings(): () -> Unit
