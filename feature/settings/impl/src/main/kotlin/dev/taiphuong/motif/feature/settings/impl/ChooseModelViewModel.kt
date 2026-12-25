package dev.taiphuong.motif.feature.settings.impl

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.taiphuong.motif.domain.generation.ModelRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
internal class ChooseModelViewModel @Inject constructor(private val modelRepository: ModelRepository) : ViewModel() {
    private val _state = MutableStateFlow(ChooseModelUiState())
    val state: StateFlow<ChooseModelUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            modelRepository.isModelChoiceAnswered.collect { isAnswered ->
                _state.update { it.copy(isAnswered = isAnswered) }
            }
        }
    }

    fun leave() {
        viewModelScope.launch {
            modelRepository.answerModelChoice()
            _state.update { it.copy(hasLeft = true) }
        }
    }
}
