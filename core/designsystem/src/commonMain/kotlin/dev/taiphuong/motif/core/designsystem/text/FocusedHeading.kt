package dev.taiphuong.motif.core.designsystem.text

import androidx.compose.foundation.focusable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics

@Composable
fun Modifier.focusedHeading(
    hadFocus: MutableState<Boolean> = rememberSaveable { mutableStateOf(false) },
): Modifier {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(focusRequester) {
        if (!hadFocus.value) focusRequester.requestFocus()
        hadFocus.value = true
    }
    return focusRequester(focusRequester).focusable().semantics { heading() }
}
