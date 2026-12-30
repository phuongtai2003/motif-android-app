package dev.taiphuong.motif.feature.onboarding.impl.component

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

@Composable
internal fun StepTitle(title: String, help: String?, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = title,
            modifier = Modifier.focusedHeading(),
            style = MaterialTheme.typography.titleLargeEmphasized,
        )
        if (help != null) {
            Text(
                text = help,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
internal fun Modifier.focusedHeading(): Modifier {
    val focusRequester = remember { FocusRequester() }
    var hadFocus by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(focusRequester) {
        if (!hadFocus) focusRequester.requestFocus()
        hadFocus = true
    }
    return focusRequester(focusRequester).focusable().semantics { heading() }
}
