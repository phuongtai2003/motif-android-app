package dev.taiphuong.motif.feature.settings.impl

import dev.taiphuong.motif.domain.settings.Appearance

internal data class AppearanceUiState(val appearance: Appearance? = null, val showsSaveFailure: Boolean = false)
