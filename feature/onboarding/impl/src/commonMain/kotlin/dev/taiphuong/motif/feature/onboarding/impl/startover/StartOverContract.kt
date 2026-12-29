package dev.taiphuong.motif.feature.onboarding.impl.startover

import dev.taiphuong.motif.domain.taste.model.Feel
import dev.taiphuong.motif.domain.taste.model.OnboardingStep
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.feature.onboarding.impl.ShownTaste
import dev.taiphuong.motif.feature.onboarding.impl.kind

internal data class StartOverUiState(
    val step: OnboardingStep = OnboardingStep.THEMES,
    val taste: ShownTaste? = null,
    val isFinishing: Boolean = false,
) {
    val canContinue: Boolean
        get() = taste != null && !isFinishing && step.kind?.let { taste.picks.namesOf(it).isNotEmpty() } ?: true
}

internal sealed interface StartOverIntent {
    data class Toggle(val tag: Tag) : StartOverIntent
    data class ShowFeel(val feel: Feel) : StartOverIntent
    data object Continue : StartOverIntent
    data object Back : StartOverIntent
}

internal sealed interface StartOverEffect {
    data object ShowSaveFailure : StartOverEffect
    data object GoBack : StartOverEffect
}
