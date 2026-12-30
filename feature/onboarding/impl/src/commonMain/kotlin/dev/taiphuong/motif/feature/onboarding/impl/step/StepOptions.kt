package dev.taiphuong.motif.feature.onboarding.impl.step

import androidx.compose.runtime.Composable
import dev.taiphuong.motif.domain.taste.model.Feel
import dev.taiphuong.motif.domain.taste.model.OnboardingStep
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.feature.onboarding.impl.ShownTaste

@Composable
internal fun StepOptions(
    step: OnboardingStep,
    taste: ShownTaste,
    onToggle: (Tag) -> Unit,
    onFeelChange: (Feel) -> Unit,
    onFeelKept: () -> Unit,
    keepsLastPick: Boolean = false,
) {
    when (step) {
        OnboardingStep.THEMES -> ThemesStep(taste.options.themes, taste.picks, keepsLastPick, onToggle)

        OnboardingStep.STYLES ->
            StylesStep(taste.options.styles, taste.styleSamples, taste.picks, keepsLastPick, onToggle)

        OnboardingStep.TONES -> TonesStep(taste.options.tones, taste.picks, keepsLastPick, onToggle)

        OnboardingStep.FEEL -> FeelStep(taste.feel, taste.sample, onFeelChange, onFeelKept)

        OnboardingStep.WELCOME, OnboardingStep.THIS_OR_THAT, OnboardingStep.YOUR_TASTE, OnboardingStep.DONE -> Unit
    }
}
