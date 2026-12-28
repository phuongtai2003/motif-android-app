package dev.taiphuong.motif.feature.detail.impl.component

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity

@Composable
internal actual fun isKeyboardOpen(): Boolean = WindowInsets.ime.getBottom(LocalDensity.current) > 0
