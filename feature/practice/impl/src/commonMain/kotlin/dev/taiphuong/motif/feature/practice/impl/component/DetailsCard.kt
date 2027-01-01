package dev.taiphuong.motif.feature.practice.impl.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.MotifIcons
import dev.taiphuong.motif.domain.design.prompt.PromptDetail
import dev.taiphuong.motif.domain.practice.model.GuessResult
import dev.taiphuong.motif.feature.practice.impl.Res
import dev.taiphuong.motif.feature.practice.impl.practice_detail_left_out
import dev.taiphuong.motif.feature.practice.impl.practice_detail_named
import dev.taiphuong.motif.feature.practice.impl.practice_left_out
import dev.taiphuong.motif.feature.practice.impl.practice_named
import dev.taiphuong.motif.feature.practice.impl.practice_your_words
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private val ChipGap = 6.dp

@Composable
internal fun DetailsCard(result: GuessResult) {
    ResultCard {
        if (result.found.isNotEmpty()) {
            GroupTitle(stringResource(Res.string.practice_named))
            DetailGroup(result.found) { NamedDetail(it.text) }
        }
        if (result.missed.isNotEmpty()) {
            val gapToGroupAbove = if (result.found.isEmpty()) 0.dp else ChipGap
            GroupTitle(stringResource(Res.string.practice_left_out), Modifier.padding(top = gapToGroupAbove))
            DetailGroup(result.missed) { MissedDetail(it.text) }
        }
    }
}

@Composable
internal fun WordsCard(guess: String) {
    ResultCard {
        GroupTitle(stringResource(Res.string.practice_your_words))
        Text(
            text = guess,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun GroupTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier.semantics { heading() },
        style = MaterialTheme.typography.titleSmallEmphasized,
    )
}

@Composable
private fun DetailGroup(details: List<PromptDetail>, chip: @Composable (PromptDetail) -> Unit) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(ChipGap),
        verticalArrangement = Arrangement.spacedBy(ChipGap),
    ) {
        details.forEach { chip(it) }
    }
}

@Composable
private fun NamedDetail(text: String) {
    val description = stringResource(Res.string.practice_detail_named, text)
    val color = MaterialTheme.colorScheme.onPrimaryContainer
    Row(
        modifier = Modifier
            .clearAndSetSemantics { contentDescription = description }
            .background(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.shapes.small)
            .padding(horizontal = 8.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(MotifIcons.Check), contentDescription = null, Modifier.size(16.dp), tint = color)
        Text(text, color = color, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun MissedDetail(text: String) {
    val description = stringResource(Res.string.practice_detail_left_out, text)
    Text(
        text = text,
        modifier = Modifier
            .clearAndSetSemantics { contentDescription = description }
            .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.small)
            .padding(horizontal = 8.dp, vertical = 5.dp),
        color = MaterialTheme.colorScheme.onSurface,
        style = MaterialTheme.typography.labelLarge,
    )
}
