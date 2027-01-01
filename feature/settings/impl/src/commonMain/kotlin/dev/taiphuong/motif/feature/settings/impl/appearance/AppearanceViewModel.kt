package dev.taiphuong.motif.feature.settings.impl.appearance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.taiphuong.motif.domain.settings.AppearanceRepository
import dev.taiphuong.motif.domain.settings.AppearanceSaveResult
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class AppearanceViewModel(
    private val appearanceRepository: AppearanceRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(AppearanceUiState())
    val state: StateFlow<AppearanceUiState> = _state.asStateFlow()
    private val _effects = Channel<AppearanceEffect>(Channel.BUFFERED)
    val effects: Flow<AppearanceEffect> = _effects.receiveAsFlow()

    init {
        viewModelScope.launch {
            appearanceRepository.observeAppearance().collect { appearance ->
                _state.update { it.copy(appearance = appearance) }
            }
        }
    }

    fun onIntent(intent: AppearanceIntent) {
        when (intent) {
            is AppearanceIntent.PickMode -> save { appearanceRepository.setMode(intent.mode) }
            is AppearanceIntent.PickLightTheme -> save { appearanceRepository.setLightTheme(intent.theme) }
            is AppearanceIntent.PickDarkTheme -> save { appearanceRepository.setDarkTheme(intent.theme) }
            is AppearanceIntent.PickIcon -> save { appearanceRepository.setIcon(intent.icon) }
            AppearanceIntent.GoBack -> send(AppearanceEffect.GoBack)
        }
    }

    private fun save(write: suspend () -> AppearanceSaveResult) {
        viewModelScope.launch {
            if (write() == AppearanceSaveResult.Failed) send(AppearanceEffect.ShowSaveFailure)
        }
    }

    private fun send(effect: AppearanceEffect) {
        _effects.trySend(effect)
    }
}
