package dev.taiphuong.motif.feature.onboarding.impl.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.component.Sticker
import dev.taiphuong.motif.core.designsystem.component.StickerShape
import dev.taiphuong.motif.core.designsystem.withPhoneDigits
import dev.taiphuong.motif.domain.taste.model.OnboardingStep
import dev.taiphuong.motif.feature.onboarding.impl.Res
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_step
import org.jetbrains.compose.resources.stringResource

private val stepsWithDot = OnboardingStep.THEMES..OnboardingStep.THIS_OR_THAT
private val DotPlace = 16.dp
private val SmallDot = 8.dp

@Composable
internal fun StepDots(step: OnboardingStep, modifier: Modifier = Modifier) {
    val steps = OnboardingStep.entries.filter { it in stepsWithDot }
    val description = stringResource(
        Res.string.onboarding_step,
        (steps.indexOf(step) + 1).withPhoneDigits(),
        steps.size.withPhoneDigits(),
    )
    Row(
        modifier = modifier.clearAndSetSemantics { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        steps.forEach { dotStep -> StepDot(dotStep, currentStep = step) }
    }
}

@Composable
private fun StepDot(step: OnboardingStep, currentStep: OnboardingStep) {
    val color = MaterialTheme.colorScheme.primary
    Box(modifier = Modifier.size(DotPlace), contentAlignment = Alignment.Center) {
        when {
            step == currentStep -> Sticker(StickerShape.COOKIE, color, Modifier.size(DotPlace))
            step < currentStep -> Box(Modifier.size(SmallDot).background(color, CircleShape))
            else -> Box(Modifier.size(SmallDot).border(1.dp, MaterialTheme.colorScheme.outline, CircleShape))
        }
    }
}
