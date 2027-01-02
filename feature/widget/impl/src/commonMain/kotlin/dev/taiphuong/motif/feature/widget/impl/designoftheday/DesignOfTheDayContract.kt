package dev.taiphuong.motif.feature.widget.impl.designoftheday

import dev.taiphuong.motif.domain.widget.model.DayDesign

internal data class DesignOfTheDayUiState(
    val designs: List<DayDesign>? = null,
    val isByHand: Boolean = false,
    val isAdding: Boolean = false,
)

internal sealed interface DesignOfTheDayIntent {
    data object Add : DesignOfTheDayIntent
}

internal sealed interface DesignOfTheDayEffect {
    data object Dismiss : DesignOfTheDayEffect

    data object ShowFailure : DesignOfTheDayEffect
}
