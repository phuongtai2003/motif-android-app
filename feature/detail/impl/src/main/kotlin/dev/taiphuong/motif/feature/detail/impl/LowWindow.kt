package dev.taiphuong.motif.feature.detail.impl

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp

internal val LowWindowHeight = 480.dp

@Composable
internal fun isLowWindow(): Boolean = LocalWindowInfo.current.containerDpSize.height < LowWindowHeight

@Composable
internal fun isKeyboardOpenInLowWindow(): Boolean = WindowInsets.isImeVisible && isLowWindow()
