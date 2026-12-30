package dev.taiphuong.motif.feature.onboarding.impl

import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.taste.model.Feel
import dev.taiphuong.motif.domain.taste.model.OnboardingStep
import dev.taiphuong.motif.domain.taste.model.PairAnswer
import dev.taiphuong.motif.domain.taste.model.PairSide
import dev.taiphuong.motif.domain.taste.model.Picks
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.model.TastePair

internal data class OnboardingUiState(
    val step: OnboardingStep? = null,
    val isChangingTaste: Boolean = false,
    val taste: ShownTaste = ShownTaste(),
    val welcomeDesign: Recipe? = null,
    val round: ThisOrThatRound? = null,
    val tasteDesigns: List<Recipe> = emptyList(),
    val isFinishing: Boolean = false,
) {
    val picks: Picks get() = taste.picks
    val feel: Feel get() = taste.feel
    val canContinue: Boolean
        get() = step != null && !isFinishing && step.kind?.let { picks.namesOf(it).isNotEmpty() } ?: true
}

internal data class ThisOrThatRound(
    val pairs: List<TastePair>,
    val answers: List<PairAnswer> = emptyList(),
    val isShowingAnswer: Boolean = false,
) {
    val isComplete: Boolean get() = answers.size == pairs.size
    val shownAnswer: PairAnswer? get() = answers.lastOrNull().takeIf { isShowingAnswer }
    val currentIndex: Int get() = if (isShowingAnswer) answers.lastIndex else answers.size
    val currentPair: TastePair get() = pairs[currentIndex]
}

internal sealed interface OnboardingIntent {
    data object Start : OnboardingIntent
    data object SkipAll : OnboardingIntent
    data class Toggle(val tag: Tag) : OnboardingIntent
    data object Continue : OnboardingIntent
    data object Back : OnboardingIntent
    data class ShowFeel(val feel: Feel) : OnboardingIntent
    data object KeepFeel : OnboardingIntent
    data class Answer(val side: PairSide) : OnboardingIntent
    data object SkipRound : OnboardingIntent
    data class Change(val step: OnboardingStep) : OnboardingIntent
    data object Finish : OnboardingIntent
}

internal sealed interface OnboardingEffect {
    data object ShowSaveFailure : OnboardingEffect
    data object ShowFeed : OnboardingEffect
    data object ShowChooseModel : OnboardingEffect
}
