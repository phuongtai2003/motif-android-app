package dev.taiphuong.motif.feature.detail.impl.component

import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.clearAndSetSemantics

internal const val WAITING_ALPHA = 0.38f

@Composable
internal fun WaitingPanels(isWaiting: Boolean, panels: @Composable () -> Unit) {
    Box {
        Box(if (isWaiting) Modifier.outOfReach() else Modifier) { panels() }
        if (isWaiting) Box(Modifier.matchParentSize().pointerInput(Unit) { })
    }
}

private fun Modifier.outOfReach(): Modifier = alpha(WAITING_ALPHA)
    .clearAndSetSemantics { }
    .focusProperties { onEnter = { cancelFocusChange() } }
    .focusGroup()
