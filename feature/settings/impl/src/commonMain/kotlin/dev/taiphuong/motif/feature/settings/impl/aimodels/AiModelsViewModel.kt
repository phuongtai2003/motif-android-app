package dev.taiphuong.motif.feature.settings.impl.aimodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.taiphuong.motif.domain.generation.model.ModelId
import dev.taiphuong.motif.domain.generation.repository.ModelItem
import dev.taiphuong.motif.domain.generation.repository.ModelPickResult
import dev.taiphuong.motif.domain.generation.repository.ModelRepository
import dev.taiphuong.motif.domain.generation.usecase.DeleteModel
import dev.taiphuong.motif.domain.generation.usecase.DownloadModel
import dev.taiphuong.motif.domain.generation.usecase.PickModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class AiModelsViewModel(
    private val modelRepository: ModelRepository,
    private val downloadModel: DownloadModel,
    private val pickModel: PickModel,
    private val deleteModel: DeleteModel,
) : ViewModel() {
    private val _state = MutableStateFlow(AiModelsUiState())
    val state: StateFlow<AiModelsUiState> = _state.asStateFlow()
    private val _effects = Channel<AiModelsEffect>(Channel.BUFFERED)
    val effects: Flow<AiModelsEffect> = _effects.receiveAsFlow()

    init {
        viewModelScope.launch {
            modelRepository.models.collect { models ->
                _state.update { it.copy(isLoading = false, models = models.recommendedFirst()) }
            }
        }
    }

    fun onIntent(intent: AiModelsIntent) {
        when (intent) {
            is AiModelsIntent.Download -> download(intent.id)
            is AiModelsIntent.Stop -> stop(intent.id)
            is AiModelsIntent.Use -> use(intent.id)
            is AiModelsIntent.AskToDelete -> askToDelete(intent.id)
            AiModelsIntent.ConfirmDelete -> confirmDelete()
            AiModelsIntent.DismissDelete -> dismissDelete()
            AiModelsIntent.ConfirmMemoryWarning -> confirmMemoryWarning()
            AiModelsIntent.DismissMemoryWarning -> dismissMemoryWarning()
            AiModelsIntent.GoBack -> send(AiModelsEffect.GoBack)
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

    private fun send(effect: AiModelsEffect) {
        _effects.trySend(effect)
    }

    private fun showIfNotSaved(result: ModelPickResult) {
        if (result == ModelPickResult.NotSaved) send(AiModelsEffect.ShowPickFailure)
    }
}

private fun List<ModelItem>.recommendedFirst(): List<ModelItem> = sortedByDescending { it.isRecommended }
