package dev.taiphuong.motif.feature.detail.impl.component

import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalWindowInfo
import dev.taiphuong.motif.core.designsystem.isKeyboardOpen

@Composable
internal fun Modifier.staysAboveKeyboard(bringIntoView: BringIntoViewRequester): Modifier {
    var hasFocus by remember { mutableStateOf(false) }
    val isTyping = hasFocus && isKeyboardOpen()
    val belongsAtTop = isTyping && isLowWindow()
    val windowHeight = LocalWindowInfo.current.containerSize.height
    LaunchedEffect(isTyping, belongsAtTop) {
        when {
            belongsAtTop -> bringIntoView.bringToTop(windowHeight)
            isTyping -> bringIntoView.bringIntoView()
        }
    }
    return onFocusChanged { hasFocus = it.hasFocus }.bringIntoViewRequester(bringIntoView)
}

private suspend fun BringIntoViewRequester.bringToTop(windowHeight: Int) {
    bringIntoView()
    val areaTallerThanPanels = Rect(Offset.Zero, Size(width = 1f, height = windowHeight.toFloat()))
    bringIntoView(areaTallerThanPanels)
}
