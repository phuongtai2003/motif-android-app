package dev.taiphuong.motif.shared.start

import dev.taiphuong.motif.domain.settings.Appearance

data class MainUiState(
    val appearance: Appearance? = null,
    val startScreen: StartScreen? = null,
    val hasTryAgainFailed: Boolean = false,
)

sealed interface MainIntent {
    data object FirstFrameShown : MainIntent

    data object TryAgain : MainIntent

    data object StartFresh : MainIntent

    data object EnterApp : MainIntent

    data object LeaveApp : MainIntent
}
