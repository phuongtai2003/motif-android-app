package dev.taiphuong.motif.feature.practice.impl.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.component.TitleBadge
import dev.taiphuong.motif.core.designsystem.isKeyboardOpen
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.feature.practice.impl.PracticeIntent
import dev.taiphuong.motif.feature.practice.impl.PracticeUiState
import dev.taiphuong.motif.feature.practice.impl.Res
import dev.taiphuong.motif.feature.practice.impl.practice_another_design
import dev.taiphuong.motif.feature.practice.impl.practice_title
import org.jetbrains.compose.resources.stringResource

private val LowHeight = 400.dp
private val ColumnGap = 16.dp
private val PartGap = 12.dp

@Composable
internal fun GuessParts(
    design: Design,
    state: PracticeUiState,
    hasTwoColumns: Boolean,
    onIntent: (PracticeIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isKeyboardOpen = isKeyboardOpen()
    BoxWithConstraints(modifier) {
        val isLow = isKeyboardOpen && maxHeight < LowHeight
        if (hasTwoColumns) {
            Row(horizontalArrangement = Arrangement.spacedBy(ColumnGap)) {
                WholeDesign(design.recipe, Modifier.weight(1f).fillMaxHeight())
                Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(PartGap)) {
                    if (!isLow) TitleRow(onIntent)
                    GuessBox(state, fillsHeight = isLow, onIntent)
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(PartGap)) {
                if (!isLow) TitleRow(onIntent)
                WholeDesign(design.recipe, Modifier.weight(1f).fillMaxWidth())
                GuessBox(
                    state,
                    fillsHeight = false,
                    onIntent,
                    Modifier.heightIn(
                        max =
                            this@BoxWithConstraints.maxHeight / 2,
                    ),
                )
            }
        }
    }
}

@Composable
private fun TitleRow(onIntent: (PracticeIntent) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TitleBadge(stringResource(Res.string.practice_title))
        TextButton(
            onClick = { onIntent(PracticeIntent.ShowAnotherDesign) },
            modifier = Modifier.weight(1f, fill = false),
        ) {
            Text(stringResource(Res.string.practice_another_design), textAlign = TextAlign.Center)
        }
    }
}
