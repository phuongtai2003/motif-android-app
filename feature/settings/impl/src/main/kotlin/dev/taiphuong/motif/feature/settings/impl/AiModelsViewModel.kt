package dev.taiphuong.motif.feature.settings.impl

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.taiphuong.motif.domain.generation.ModelId
import dev.taiphuong.motif.domain.generation.ModelItem
import dev.taiphuong.motif.domain.generation.ModelPickResult
import dev.taiphuong.motif.domain.generation.ModelRepository
import dev.taiphuong.motif.domain.generation.usecase.DeleteModel
import dev.taiphuong.motif.domain.generation.usecase.DownloadModel
import dev.taiphuong.motif.domain.generation.usecase.PickModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
internal class AiModelsViewModel @Inject constructor(
    private val modelRepository: ModelRepository,
    private val downloadModel: DownloadModel,
    private val pickModel: PickModel,
    private val deleteModel: DeleteModel,
) : ViewModel() {
    private val _state = MutableStateFlow(AiModelsUiState())
    val state: StateFlow<AiModelsUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            modelRepository.models.collect { models ->
                _state.update { it.copy(isLoading = false, models = models.recommendedFirst()) }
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
            AiModelsAction.ConfirmMemoryWarning -> confirmMemoryWarning()
            AiModelsAction.DismissMemoryWarning -> dismissMemoryWarning()
            AiModelsAction.DismissPickFailure -> dismissPickFailure()
        }
    }

    private fun download(id: ModelId) {
        viewModelScope.launch {
            val question = loadedModel(id)?.let(::memoryQuestionFor)
            if (question == null) downloadModel(id) else ask(question)
        }
    }

    private suspend fun loadedModel(id: ModelId): ModelItem? = _state.first { !it.isLoading }.findModel(id)

    private fun memoryQuestionFor(item: ModelItem): MemoryQuestion? {
        val phoneMemoryGb = modelRepository.phoneMemoryGb()
        val needsQuestion = item.info.memoryGb > phoneMemoryGb && !item.state.canBeResumed()
        return if (needsQuestion) MemoryQuestion(item.info, phoneMemoryGb) else null
    }

    private fun ask(question: MemoryQuestion) {
        _state.update { it.copy(memoryQuestion = question) }
    }

    private fun confirmMemoryWarning() {
        val model = _state.value.memoryQuestion?.model ?: return
        dismissMemoryWarning()
        viewModelScope.launch { downloadModel(model.id) }
    }

    private fun dismissMemoryWarning() {
        _state.update { it.copy(memoryQuestion = null) }
    }

    private fun stop(id: ModelId) {
        viewModelScope.launch { modelRepository.stop(id) }
    }

    private fun use(id: ModelId) {
        viewModelScope.launch { showIfNotSaved(pickModel(id)) }
    }

    private fun askToDelete(id: ModelId) {
        _state.update { it.copy(deleteQuestion = id) }
    }

    private fun confirmDelete() {
        val id = _state.value.deleteQuestion ?: return
        dismissDelete()
        viewModelScope.launch { deleteModel(id) }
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

private fun List<ModelItem>.recommendedFirst(): List<ModelItem> = sortedByDescending { it.isRecommended }
