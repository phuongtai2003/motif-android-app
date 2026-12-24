package dev.taiphuong.motif.feature.settings.impl

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.taiphuong.motif.core.model.ColorTheme
import dev.taiphuong.motif.core.model.ThemeMode
import dev.taiphuong.motif.domain.settings.AppearanceRepository
import dev.taiphuong.motif.domain.settings.AppearanceSaveResult
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
internal class AppearanceViewModel @Inject constructor(
    private val appearanceRepository: AppearanceRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(AppearanceUiState())
    val state: StateFlow<AppearanceUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            appearanceRepository.observeAppearance().collect { appearance ->
                _state.update { it.copy(appearance = appearance) }
            }
        }
    }

    fun setMode(mode: ThemeMode) {
        viewModelScope.launch { showIfFailed(appearanceRepository.setMode(mode)) }
    }

    fun setLightTheme(theme: ColorTheme) {
        viewModelScope.launch { showIfFailed(appearanceRepository.setLightTheme(theme)) }
    }

    fun setDarkTheme(theme: ColorTheme) {
        viewModelScope.launch { showIfFailed(appearanceRepository.setDarkTheme(theme)) }
    }

    fun dismissSaveFailure() {
        _state.update { it.copy(showsSaveFailure = false) }
    }

    private fun showIfFailed(result: AppearanceSaveResult) {
        if (result == AppearanceSaveResult.Failed) _state.update { it.copy(showsSaveFailure = true) }
    }
}
