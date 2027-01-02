package dev.taiphuong.motif.feature.practice.impl.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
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
import dev.taiphuong.motif.core.designsystem.button.MainButton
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
    isLow: Boolean,
    onIntent: (PracticeIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isReadByModel = state.check?.isReadByModel == true
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
    ) {
        Row(Modifier.padding(start = 4.dp, end = 4.dp, bottom = 8.dp)) {
            Column(Modifier.weight(1f)) {
                GuessField(state, isLow, onIntent, Modifier.weight(1f, fill = isLow))
                if (isReadByModel) {
                    ModelReads()
                } else if (!isLow) {
                    LengthBesideButton(state, onIntent)
                }
            }
            if (isLow && !isReadByModel) LengthOverButton(state, onIntent)
        }
    }
}

@Composable
private fun GuessField(
    state: PracticeUiState,
    isLow: Boolean,
    onIntent: (PracticeIntent) -> Unit,
    modifier: Modifier,
) {
    TextField(
        value = state.text,
        onValueChange = { onIntent(PracticeIntent.ChangeText(it)) },
        modifier = modifier.fillMaxWidth().semantics { maxTextLength = LONGEST_TEXT },
        enabled = state.canType,
        placeholder = { Text(stringResource(Res.string.practice_placeholder)) },
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        minLines = if (isLow) 1 else FEWEST_LINES,
        colors = colorsWithoutContainer(),
    )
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
private fun LengthBesideButton(state: PracticeUiState, onIntent: (PracticeIntent) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = ButtonRowHeight).padding(start = 16.dp, end = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TextLength(state.text)
        CheckButton(state.canCheck, onIntent)
    }
}

@Composable
private fun LengthOverButton(state: PracticeUiState, onIntent: (PracticeIntent) -> Unit) {
    Column(
        modifier = Modifier.fillMaxHeight().padding(top = 16.dp, end = 8.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        TextLength(state.text)
        CheckButton(state.canCheck, onIntent)
    }
}

@Composable
private fun TextLength(text: String) {
    Text(
        text = stringResource(
            Res.string.practice_text_length,
            text.length.withPhoneDigits(),
            LONGEST_TEXT.withPhoneDigits(),
        ),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.labelMedium,
    )
}

@Composable
private fun CheckButton(canCheck: Boolean, onIntent: (PracticeIntent) -> Unit) {
    val focusManager = LocalFocusManager.current
    MainButton(
        onClick = {
            focusManager.clearFocus()
            onIntent(PracticeIntent.Check)
        },
        enabled = canCheck,
    ) {
        Text(stringResource(Res.string.practice_check), textAlign = TextAlign.Center)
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
