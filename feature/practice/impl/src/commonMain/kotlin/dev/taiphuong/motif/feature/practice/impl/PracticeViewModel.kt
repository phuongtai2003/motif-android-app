package dev.taiphuong.motif.feature.practice.impl

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.taiphuong.motif.core.designsystem.text.fittedInto
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.repository.DesignRepository
import dev.taiphuong.motif.domain.generation.repository.ModelRepository
import dev.taiphuong.motif.domain.generation.repository.canArrange
import dev.taiphuong.motif.domain.practice.usecase.CheckGuess
import dev.taiphuong.motif.domain.practice.usecase.FindPracticeDesign
import dev.taiphuong.motif.domain.practice.usecase.PickPracticeDesign
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal const val LONGEST_TEXT = 300
private const val SAVED_DESIGN = "design"
private const val SAVED_TEXT = "text"

internal class PracticeViewModel(
    private val savedState: SavedStateHandle,
    private val designRepository: DesignRepository,
    private val modelRepository: ModelRepository,
    private val findPracticeDesign: FindPracticeDesign,
    private val pickPracticeDesign: PickPracticeDesign,
    private val checkGuess: CheckGuess,
) : ViewModel() {
    private val _state = MutableStateFlow(PracticeUiState())
    val state: StateFlow<PracticeUiState> = _state.asStateFlow()
    private val _effects = Channel<PracticeEffect>(Channel.BUFFERED)
    val effects: Flow<PracticeEffect> = _effects.receiveAsFlow()
    private var checkJob: Job? = null

    init {
        viewModelScope.launch {
            restoreDesign()
            if (state.value.design == null) pickDesign()
            waitForFirstDesign()
        }
    }

    fun onIntent(intent: PracticeIntent) {
        when (intent) {
            is PracticeIntent.ChangeText -> changeText(intent.text)
            PracticeIntent.Check -> startCheck()
            PracticeIntent.ShowAnotherDesign -> showAnotherDesign()
            PracticeIntent.ShowPrompt -> showPrompt()
        }
    }

    private fun changeText(text: String) {
        if (!state.value.canType) return
        _state.update { it.copy(text = text.fittedInto(it.text, LONGEST_TEXT)) }
        savedState[SAVED_TEXT] = state.value.text
    }

    private fun startCheck() {
        val current = state.value
        val design = current.design
        if (design == null || !current.canCheck) return
        saveDesign(null)
        _state.update { it.copy(check = RunningCheck()) }
        checkJob = viewModelScope.launch { check(current.text, design) }
    }

    private suspend fun check(text: String, design: Design) {
        val isReadByModel = modelRepository.canArrange()
        _state.update { it.copy(check = RunningCheck(isReadByModel)) }
        val checked = checkGuess(text, design)
        currentCoroutineContext().ensureActive()
        _state.update { it.copy(check = null, checked = checked) }
        if (!checked.isStored) _effects.trySend(PracticeEffect.GuessNotStored)
    }

    private fun showAnotherDesign() {
        if (state.value.isLoading) return
        checkJob?.cancel()
        _state.update { it.copy(check = null, isLoading = true) }
        viewModelScope.launch { pickDesign() }
    }

    private fun showPrompt() {
        val current = state.value
        if (current.design != null && current.checked != null) {
            _effects.trySend(PracticeEffect.ShowPrompt(current.design.id))
        }
    }

    private suspend fun restoreDesign() {
        val id = savedState.get<Long>(SAVED_DESIGN) ?: return
        val design = findPracticeDesign(DesignId(id)) ?: return
        val text = savedState.get<String>(SAVED_TEXT).orEmpty()
        _state.update { PracticeUiState(design, text, isLoading = false) }
    }

    private suspend fun pickDesign() {
        val design = pickPracticeDesign(other = state.value.design?.id)
        saveDesign(design?.id)
        _state.update { PracticeUiState(design, isLoading = false) }
    }

    private suspend fun waitForFirstDesign() {
        designRepository.observeFirstOfFeed(type = null).filterNotNull().collect {
            if (state.value.design == null) pickDesign()
        }
    }

    private fun saveDesign(id: DesignId?) {
        savedState[SAVED_DESIGN] = id?.value
        savedState[SAVED_TEXT] = ""
    }
}
