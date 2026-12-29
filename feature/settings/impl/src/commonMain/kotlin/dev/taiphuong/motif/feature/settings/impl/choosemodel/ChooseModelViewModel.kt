package dev.taiphuong.motif.feature.settings.impl.choosemodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.taiphuong.motif.domain.generation.repository.ModelRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class ChooseModelViewModel(private val modelRepository: ModelRepository) : ViewModel() {
    private val _state = MutableStateFlow(ChooseModelUiState())
    val state: StateFlow<ChooseModelUiState> = _state.asStateFlow()
    private val _effects = Channel<ChooseModelEffect>(Channel.BUFFERED)
    val effects: Flow<ChooseModelEffect> = _effects.receiveAsFlow()
    private var leaving: Job? = null

    init {
        viewModelScope.launch {
            modelRepository.isModelChoiceAnswered.collect { isAnswered ->
                _state.update { it.copy(isAnswered = isAnswered) }
            }
        }
    }

    fun onIntent(intent: ChooseModelIntent) {
        when (intent) {
            ChooseModelIntent.Leave -> leave()
        }
    }

    private fun leave() {
        if (leaving != null) return
        leaving = viewModelScope.launch {
            modelRepository.answerModelChoice()
            _effects.trySend(ChooseModelEffect.OpenFeed)
        }
    }
}
