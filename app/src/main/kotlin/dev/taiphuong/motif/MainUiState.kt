package dev.taiphuong.motif

import dev.taiphuong.motif.domain.settings.Appearance

internal data class MainUiState(
    val appearance: Appearance? = null,
    val startScreen: StartScreen? = null,
    val hasTryAgainFailed: Boolean = false,
)
