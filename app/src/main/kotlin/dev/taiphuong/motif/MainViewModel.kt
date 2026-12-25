package dev.taiphuong.motif

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.taiphuong.motif.domain.generation.ModelSession
import dev.taiphuong.motif.domain.generation.usecase.IsModelChoicePending
import dev.taiphuong.motif.domain.settings.AppearanceRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
internal class MainViewModel @Inject constructor(
    appearanceRepository: AppearanceRepository,
    isModelChoicePending: IsModelChoicePending,
    private val modelSession: ModelSession,
) : ViewModel() {
    private val _state = MutableStateFlow(MainUiState())
    val state: StateFlow<MainUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            appearanceRepository.observeAppearance().collect { appearance ->
                _state.update { it.copy(appearance = appearance) }
            }
        }
        viewModelScope.launch {
            val startScreen = if (isModelChoicePending()) StartScreen.CHOOSE_MODEL else StartScreen.FEED
            _state.update { it.copy(startScreen = startScreen) }
        }
    }

    fun onAppWentToBackground() = modelSession.closeAfterCurrentReply()
}
