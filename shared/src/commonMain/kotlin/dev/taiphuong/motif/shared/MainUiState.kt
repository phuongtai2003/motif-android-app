package dev.taiphuong.motif.shared

import dev.taiphuong.motif.domain.settings.Appearance

data class MainUiState(
    val appearance: Appearance? = null,
    val startScreen: StartScreen? = null,
    val hasTryAgainFailed: Boolean = false,
)
