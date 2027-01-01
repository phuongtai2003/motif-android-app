package dev.taiphuong.motif.feature.practice.impl.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.maxTextLength
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.component.MotifBusyProgressBar
import dev.taiphuong.motif.core.designsystem.withPhoneDigits
import dev.taiphuong.motif.feature.practice.impl.LONGEST_TEXT
import dev.taiphuong.motif.feature.practice.impl.PracticeIntent
import dev.taiphuong.motif.feature.practice.impl.PracticeUiState
import dev.taiphuong.motif.feature.practice.impl.Res
import dev.taiphuong.motif.feature.practice.impl.practice_check
import dev.taiphuong.motif.feature.practice.impl.practice_model_reads
import dev.taiphuong.motif.feature.practice.impl.practice_placeholder
import dev.taiphuong.motif.feature.practice.impl.practice_text_length
import org.jetbrains.compose.resources.stringResource

private const val FEWEST_LINES = 3
private val ButtonRowHeight = 48.dp

@Composable
internal fun GuessBox(
    state: PracticeUiState,
    fillsHeight: Boolean,
    onIntent: (PracticeIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
    ) {
        Column(Modifier.padding(start = 4.dp, end = 4.dp, bottom = 8.dp)) {
            TextField(
                value = state.text,
                onValueChange = { onIntent(PracticeIntent.ChangeText(it)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = fillsHeight)
                    .semantics { maxTextLength = LONGEST_TEXT },
                enabled = state.canType,
                placeholder = { Text(stringResource(Res.string.practice_placeholder)) },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                minLines = if (fillsHeight) 1 else FEWEST_LINES,
                colors = colorsWithoutContainer(),
            )
            if (state.check?.isReadByModel == true) ModelReads() else LengthAndButton(state, onIntent)
        }
    }
}

@Composable
private fun ModelReads() {
    Column(
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(Res.string.practice_model_reads),
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            style = MaterialTheme.typography.titleSmallEmphasized,
        )
        MotifBusyProgressBar(Modifier.fillMaxWidth())
    }
}

@Composable
private fun LengthAndButton(state: PracticeUiState, onIntent: (PracticeIntent) -> Unit) {
    val focusManager = LocalFocusManager.current
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = ButtonRowHeight).padding(start = 16.dp, end = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(
                Res.string.practice_text_length,
                state.text.length.withPhoneDigits(),
                LONGEST_TEXT.withPhoneDigits(),
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelMedium,
        )
        Button(
            onClick = {
                focusManager.clearFocus()
                onIntent(PracticeIntent.Check)
            },
            enabled = state.canCheck,
        ) {
            Text(stringResource(Res.string.practice_check), textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun colorsWithoutContainer(): TextFieldColors = TextFieldDefaults.colors(
    disabledTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
    focusedContainerColor = Color.Transparent,
    unfocusedContainerColor = Color.Transparent,
    disabledContainerColor = Color.Transparent,
    focusedIndicatorColor = Color.Transparent,
    unfocusedIndicatorColor = Color.Transparent,
    disabledIndicatorColor = Color.Transparent,
)
