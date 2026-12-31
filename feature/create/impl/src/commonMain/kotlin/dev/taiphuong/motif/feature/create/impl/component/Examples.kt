package dev.taiphuong.motif.feature.create.impl.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.feature.create.impl.CreateIntent
import dev.taiphuong.motif.feature.create.impl.CreateUiState
import dev.taiphuong.motif.feature.create.impl.Res
import dev.taiphuong.motif.feature.create.impl.create_example_game
import dev.taiphuong.motif.feature.create.impl.create_example_login
import dev.taiphuong.motif.feature.create.impl.create_example_music
import dev.taiphuong.motif.feature.create.impl.create_example_plants
import dev.taiphuong.motif.feature.create.impl.create_example_weather
import dev.taiphuong.motif.feature.create.impl.create_examples
import org.jetbrains.compose.resources.stringResource

private const val CHIP_OPACITY = 0.5f

private val examplesOfEveryType =
    listOf(Res.string.create_example_login, Res.string.create_example_game, Res.string.create_example_weather)

private val examplesOfCardsAndButtons =
    listOf(Res.string.create_example_music, Res.string.create_example_game, Res.string.create_example_plants)

@Composable
internal fun Examples(state: CreateUiState, onIntent: (CreateIntent) -> Unit, modifier: Modifier = Modifier) {
    val isModelKnown = state.hasModel != null
    val colors = MaterialTheme.colorScheme
    Column(if (isModelKnown) modifier else modifier.alpha(0f).clearAndSetSemantics {}) {
        Text(
            text = stringResource(Res.string.create_examples),
            color = colors.onSurfaceVariant,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(start = 4.dp),
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val examples = if (state.canArrange) examplesOfEveryType else examplesOfCardsAndButtons
            examples.map { stringResource(it) }.forEach { example ->
                SuggestionChip(
                    onClick = { onIntent(CreateIntent.ChangeText(example)) },
                    label = { Text(example) },
                    enabled = isModelKnown,
                    colors = SuggestionChipDefaults.suggestionChipColors(
                        containerColor = colors.surface.copy(alpha = CHIP_OPACITY),
                        labelColor = colors.onSurfaceVariant,
                    ),
                )
            }
        }
    }
}
