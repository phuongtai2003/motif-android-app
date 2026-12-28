package dev.taiphuong.motif.feature.detail.impl.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp

internal val LowWindowHeight = 480.dp

@Composable
internal fun isLowWindow(): Boolean = LocalWindowInfo.current.containerDpSize.height < LowWindowHeight

@Composable
internal fun isKeyboardOpenInLowWindow(): Boolean = isKeyboardOpen() && isLowWindow()
