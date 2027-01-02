package dev.taiphuong.motif.feature.create.impl.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.maxTextLength
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.button.MainButton
import dev.taiphuong.motif.core.designsystem.withPhoneDigits
import dev.taiphuong.motif.feature.create.impl.CreateIntent
import dev.taiphuong.motif.feature.create.impl.CreateUiState
import dev.taiphuong.motif.feature.create.impl.LONGEST_TEXT
import dev.taiphuong.motif.feature.create.impl.Res
import dev.taiphuong.motif.feature.create.impl.create_make
import dev.taiphuong.motif.feature.create.impl.create_make_again
import dev.taiphuong.motif.feature.create.impl.create_placeholder
import dev.taiphuong.motif.feature.create.impl.create_placeholder_every_type
import dev.taiphuong.motif.feature.create.impl.create_text_box
import dev.taiphuong.motif.feature.create.impl.create_text_length
import org.jetbrains.compose.resources.stringResource

private const val FEWEST_LINES = 3
private val ButtonRowHeight = 48.dp

@Composable
internal fun RequestBox(
    state: CreateUiState,
    fillsHeight: Boolean,
    isKeyboardOpen: Boolean,
    onIntent: (CreateIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val label = stringResource(Res.string.create_text_box)
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
    ) {
        Column(Modifier.padding(start = 4.dp, end = 4.dp, bottom = 8.dp)) {
            TextField(
                value = state.text,
                onValueChange = { onIntent(CreateIntent.ChangeText(it)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = fillsHeight)
                    .semantics {
                        maxTextLength = LONGEST_TEXT
                        if (state.hasModel == null) contentDescription = label
                    },
                enabled = !state.isRunning,
                placeholder = { Placeholder(state) },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                minLines = if (fillsHeight) 1 else FEWEST_LINES,
                colors = colorsWithoutContainer(),
            )
            LengthAndButton(state, isKeyboardOpen, onIntent)
        }
    }
}

@Composable
private fun Placeholder(state: CreateUiState) {
    when {
        state.hasModel == null -> Unit
        state.canArrange -> Text(stringResource(Res.string.create_placeholder_every_type))
        else -> Text(stringResource(Res.string.create_placeholder))
    }
}

@Composable
private fun LengthAndButton(state: CreateUiState, isKeyboardOpen: Boolean, onIntent: (CreateIntent) -> Unit) {
    val focusManager = LocalFocusManager.current
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = ButtonRowHeight).padding(start = 16.dp, end = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (!state.isRunning) TextLength(state.text.length)
        if (state.textBoxMakes(isKeyboardOpen)) {
            val makeLabel = if (state.doneRequest == null) Res.string.create_make else Res.string.create_make_again
            MainButton(
                onClick = {
                    focusManager.clearFocus()
                    onIntent(CreateIntent.Make)
                },
                enabled = state.canMake,
            ) {
                Text(stringResource(makeLabel))
            }
        }
    }
}

@Composable
private fun TextLength(length: Int) {
    Text(
        text = stringResource(
            Res.string.create_text_length,
            length.withPhoneDigits(),
            LONGEST_TEXT.withPhoneDigits(),
        ),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.labelMedium,
    )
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
