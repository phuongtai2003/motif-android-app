package dev.taiphuong.motif.feature.settings.impl.appearance

import dev.taiphuong.motif.domain.settings.Appearance

internal data class AppearanceUiState(val appearance: Appearance? = null, val showsSaveFailure: Boolean = false)
