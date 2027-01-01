package dev.taiphuong.motif.feature.practice.impl.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.component.TitleBadge
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.practice.model.CheckedGuess
import dev.taiphuong.motif.feature.practice.impl.PracticeIntent
import dev.taiphuong.motif.feature.practice.impl.Res
import dev.taiphuong.motif.feature.practice.impl.practice_full_prompt
import dev.taiphuong.motif.feature.practice.impl.practice_next_design
import dev.taiphuong.motif.feature.practice.impl.practice_title
import org.jetbrains.compose.resources.stringResource

private val ScreenPadding = 16.dp
private val PartGap = 12.dp

@Composable
internal fun ResultParts(
    design: Design,
    checked: CheckedGuess,
    guess: String,
    hasTwoColumns: Boolean,
    onIntent: (PracticeIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (hasTwoColumns) {
        Row(modifier, horizontalArrangement = Arrangement.spacedBy(ScreenPadding)) {
            Column(Modifier.weight(1f)) {
                ScrollingParts(Modifier.weight(1f, fill = false).padding(top = ScreenPadding)) {
                    TitleBadge(stringResource(Res.string.practice_title))
                    ScoreCard(design, checked)
                }
                ResultButtons(onIntent, Modifier.padding(top = PartGap, bottom = ScreenPadding))
            }
            ScrollingParts(Modifier.weight(1f).padding(vertical = ScreenPadding)) {
                DetailsCard(checked.result)
                WordsCard(guess)
            }
        }
    } else {
        ScrollingParts(modifier.padding(top = ScreenPadding)) {
            TitleBadge(stringResource(Res.string.practice_title))
            ScoreCard(design, checked)
            DetailsCard(checked.result)
            WordsCard(guess)
        }
    }
}

@Composable
private fun ScrollingParts(modifier: Modifier, parts: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(PartGap),
        content = parts,
    )
}

@Composable
internal fun ResultButtons(onIntent: (PracticeIntent) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilledTonalButton({ onIntent(PracticeIntent.ShowPrompt) }, Modifier.weight(1f)) {
            Text(stringResource(Res.string.practice_full_prompt), textAlign = TextAlign.Center)
        }
        Button({ onIntent(PracticeIntent.ShowAnotherDesign) }, Modifier.weight(1f)) {
            Text(stringResource(Res.string.practice_next_design), textAlign = TextAlign.Center)
        }
    }
}

@Composable
internal fun ResultCard(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp), content = content)
    }
}
