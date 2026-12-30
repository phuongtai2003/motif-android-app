package dev.taiphuong.motif.feature.onboarding.impl.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.domain.taste.model.Feel
import dev.taiphuong.motif.domain.taste.model.OnboardingStep
import dev.taiphuong.motif.domain.taste.model.Picks
import dev.taiphuong.motif.domain.taste.model.TagKind
import dev.taiphuong.motif.feature.onboarding.impl.Res
import dev.taiphuong.motif.feature.onboarding.impl.kind
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_balanced
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_taste_airy
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_taste_calm
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_taste_compact
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_taste_energetic
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_taste_sharp
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_taste_soft
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_taste_themes
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_three_words
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_two_words
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private const val LOW_FEEL = 0.35f
private const val HIGH_FEEL = 0.65f
private val PillHeight = 36.dp

@Composable
internal fun TasteLine(picks: Picks, feel: Feel, onChange: (OnboardingStep) -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    FlowRow(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TastePill(feelSummary(feel), colors.tertiaryContainer) { onChange(OnboardingStep.FEEL) }
        TastePill(namesOf(TagKind.STYLE, picks), colors.secondaryContainer) { onChange(OnboardingStep.STYLES) }
        TastePill(namesOf(TagKind.TONE, picks), colors.primaryContainer) { onChange(OnboardingStep.TONES) }
        TastePill(
            text = stringResource(Res.string.onboarding_taste_themes, namesOf(TagKind.THEME, picks)),
            color = colors.surfaceContainerHighest,
        ) {
            onChange(OnboardingStep.THEMES)
        }
    }
}

@Composable
private fun TastePill(text: String, color: Color, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.semantics { role = Role.Button },
        shape = MaterialTheme.shapes.large,
        color = color,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Box(modifier = Modifier.heightIn(min = PillHeight), contentAlignment = Alignment.Center) {
            Text(
                text = text,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

@Composable
private fun namesOf(kind: TagKind, picks: Picks): String =
    picks.namesOf(kind).map { stringResource(kind.displayNames.getValue(it)) }.joinToString()

@Composable
internal fun feelSummary(feel: Feel): String {
    val words = listOfNotNull(
        feel.energy.wordOf(Res.string.onboarding_taste_calm, Res.string.onboarding_taste_energetic),
        feel.sharpness.wordOf(Res.string.onboarding_taste_soft, Res.string.onboarding_taste_sharp),
        feel.density.wordOf(Res.string.onboarding_taste_airy, Res.string.onboarding_taste_compact),
    ).map { stringResource(it) }
    val summary = when (words.size) {
        0 -> stringResource(Res.string.onboarding_balanced)
        1 -> words.single()
        2 -> stringResource(Res.string.onboarding_two_words, words[0], words[1])
        else -> stringResource(Res.string.onboarding_three_words, words[0], words[1], words[2])
    }
    return summary.replaceFirstChar(Char::uppercase)
}

private fun Float.wordOf(low: StringResource, high: StringResource): StringResource? = when {
    this < LOW_FEEL -> low
    this > HIGH_FEEL -> high
    else -> null
}
