package dev.taiphuong.motif.feature.onboarding.impl

import dev.taiphuong.motif.domain.taste.model.OnboardingStep
import dev.taiphuong.motif.domain.taste.model.Picks
import dev.taiphuong.motif.domain.taste.model.TagKind

internal val stepsOfPicks = OnboardingStep.THEMES..OnboardingStep.FEEL

internal val OnboardingStep.kind: TagKind?
    get() = when (this) {
        OnboardingStep.THEMES -> TagKind.THEME

        OnboardingStep.STYLES -> TagKind.STYLE

        OnboardingStep.TONES -> TagKind.TONE

        OnboardingStep.WELCOME, OnboardingStep.FEEL, OnboardingStep.THIS_OR_THAT, OnboardingStep.YOUR_TASTE,
        OnboardingStep.DONE,
        -> null
    }

internal val OnboardingStep.next: OnboardingStep get() = OnboardingStep.entries[ordinal + 1]

internal val OnboardingStep.previous: OnboardingStep get() = OnboardingStep.entries[ordinal - 1]

internal fun OnboardingStep.orStepOfMissingPick(picks: Picks): OnboardingStep = OnboardingStep.entries
    .takeWhile { it < this }
    .firstOrNull { step -> step.kind?.let(picks::namesOf)?.isEmpty() == true }
    ?: this
