package dev.taiphuong.motif.core.designsystem.component

import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.clearAndSetSemantics

@Composable
fun DisplayOnly(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(modifier) {
        Box(Modifier.clearAndSetSemantics { }.refuseFocus()) { content() }
        TouchShield(Modifier.matchParentSize())
    }
}

@Composable
private fun TouchShield(modifier: Modifier) {
    Box(modifier.pointerInput(Unit) { })
}

private fun Modifier.refuseFocus(): Modifier =
    focusProperties { onEnter = { cancelFocusChange() } }.focusGroup()
