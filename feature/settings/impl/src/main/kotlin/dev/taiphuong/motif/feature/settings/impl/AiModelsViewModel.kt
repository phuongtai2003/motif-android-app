package dev.taiphuong.motif.feature.settings.impl

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.taiphuong.motif.domain.generation.ModelId
import dev.taiphuong.motif.domain.generation.ModelPickResult
import dev.taiphuong.motif.domain.generation.ModelRepository
import dev.taiphuong.motif.domain.generation.usecase.DeleteModel
import dev.taiphuong.motif.domain.generation.usecase.PickModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
internal class AiModelsViewModel @Inject constructor(
    private val modelRepository: ModelRepository,
    private val pickModel: PickModel,
    private val deleteModel: DeleteModel,
) : ViewModel() {
    private val _state = MutableStateFlow(AiModelsUiState())
    val state: StateFlow<AiModelsUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            modelRepository.models.collect { models ->
                _state.update { it.copy(isLoading = false, models = models) }
            }
        }
    }

    fun onAction(action: AiModelsAction) {
        when (action) {
            is AiModelsAction.Download -> download(action.id)
            is AiModelsAction.Stop -> stop(action.id)
            is AiModelsAction.Use -> use(action.id)
            is AiModelsAction.AskToDelete -> askToDelete(action.id)
            AiModelsAction.ConfirmDelete -> confirmDelete()
            AiModelsAction.DismissDelete -> dismissDelete()
            AiModelsAction.DismissPickFailure -> dismissPickFailure()
        }
    }

    private fun download(id: ModelId) {
        viewModelScope.launch { modelRepository.download(id) }
    }

    private fun stop(id: ModelId) {
        viewModelScope.launch { modelRepository.stop(id) }
    }

    private fun use(id: ModelId) {
        viewModelScope.launch { showIfNotSaved(pickModel(id)) }
    }

    private fun askToDelete(id: ModelId) {
        _state.update { it.copy(deleteQuestion = it.findModel(id)?.info) }
    }

    private fun confirmDelete() {
        val model = _state.value.deleteQuestion ?: return
        dismissDelete()
        viewModelScope.launch { deleteModel(model.id) }
    }

    private fun dismissDelete() {
        _state.update { it.copy(deleteQuestion = null) }
    }

    private fun dismissPickFailure() {
        _state.update { it.copy(showsPickFailure = false) }
    }

    private fun showIfNotSaved(result: ModelPickResult) {
        if (result == ModelPickResult.NotSaved) _state.update { it.copy(showsPickFailure = true) }
    }
}
