package dev.taiphuong.motif.feature.settings.impl.choosemodel

internal data class ChooseModelUiState(val isAnswered: Boolean = false)

internal sealed interface ChooseModelIntent {
    data object Leave : ChooseModelIntent
}

internal sealed interface ChooseModelEffect {
    data object OpenFeed : ChooseModelEffect
}
