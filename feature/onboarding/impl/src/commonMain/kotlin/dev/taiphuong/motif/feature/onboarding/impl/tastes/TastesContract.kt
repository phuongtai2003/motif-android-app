package dev.taiphuong.motif.feature.onboarding.impl.tastes

import dev.taiphuong.motif.domain.taste.model.Feel
import dev.taiphuong.motif.domain.taste.model.Picks
import dev.taiphuong.motif.feature.onboarding.api.TastePart

internal data class TastesUiState(
    val picks: Picks? = null,
    val feel: Feel = Feel(),
    val question: TasteQuestion? = null,
)

internal enum class TasteQuestion { FILL_AGAIN, START_OVER, RESET }

internal sealed interface TastesIntent {
    data class Change(val part: TastePart) : TastesIntent
    data class Ask(val question: TasteQuestion) : TastesIntent
    data object Dismiss : TastesIntent
    data object Confirm : TastesIntent
    data object GoBack : TastesIntent
}

internal sealed interface TastesEffect {
    data class ShowPart(val part: TastePart) : TastesEffect
    data object ShowStartOver : TastesEffect
    data object ShowFeed : TastesEffect
    data object ShowFillFailure : TastesEffect
    data object ShowResetFailure : TastesEffect
    data object GoBack : TastesEffect
}
