package dev.taiphuong.motif.feature.onboarding.impl.changetaste

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import dev.taiphuong.motif.domain.taste.model.DesignMaterial
import dev.taiphuong.motif.domain.taste.model.Feel
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.model.TasteChange
import dev.taiphuong.motif.domain.taste.repository.TasteRepository
import dev.taiphuong.motif.domain.taste.repository.TasteSettingsRepository
import dev.taiphuong.motif.domain.taste.repository.TasteWriteResult
import dev.taiphuong.motif.domain.taste.repository.designMaterial
import dev.taiphuong.motif.domain.taste.usecase.ChangeTaste
import dev.taiphuong.motif.feature.onboarding.api.ChangeTasteNavKey
import dev.taiphuong.motif.feature.onboarding.impl.kind
import dev.taiphuong.motif.feature.onboarding.impl.shownTaste
import dev.taiphuong.motif.feature.onboarding.impl.step
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class ChangeTasteViewModel(
    key: ChangeTasteNavKey,
    private val tasteRepository: TasteRepository,
    private val tasteSettingsRepository: TasteSettingsRepository,
    private val templateRepository: TemplateRepository,
    private val changeTaste: ChangeTaste,
) : ViewModel() {
    private val _state = MutableStateFlow(ChangeTasteUiState(key.part))
    val state: StateFlow<ChangeTasteUiState> = _state.asStateFlow()
    private val _effects = Channel<ChangeTasteEffect>(Channel.BUFFERED)
    val effects: Flow<ChangeTasteEffect> = _effects.receiveAsFlow()
    private lateinit var material: DesignMaterial

    init {
        viewModelScope.launch { followPicks() }
    }

    fun onIntent(intent: ChangeTasteIntent) {
        when (intent) {
            is ChangeTasteIntent.Toggle -> toggle(intent.tag)
            is ChangeTasteIntent.ShowFeel -> showFeel(intent.feel)
            ChangeTasteIntent.KeepFeel -> keepFeel()
            ChangeTasteIntent.GoBack -> send(ChangeTasteEffect.GoBack)
        }
    }

    private suspend fun followPicks() {
        material = templateRepository.designMaterial()
        val storedFeel = tasteSettingsRepository.feel()
        tasteRepository.observePicks().collect { picks ->
            _state.update { it.copy(taste = material.shownTaste(picks, it.taste?.feel ?: storedFeel)) }
        }
    }

    private fun toggle(tag: Tag) {
        if (tag.kind != state.value.part.step.kind) return
        viewModelScope.launch {
            if (changeTaste(TasteChange.Toggle(tag)) is TasteWriteResult.Failed) send(ChangeTasteEffect.ShowSaveFailure)
        }
    }

    private fun showFeel(feel: Feel) =
        _state.update { it.copy(taste = it.taste?.run { material.shownTaste(picks, feel) }) }

    private fun keepFeel() {
        val feel = state.value.taste?.feel ?: return
        viewModelScope.launch {
            if (changeTaste(TasteChange.Slide(feel)) is TasteWriteResult.Failed) {
                showFeel(tasteSettingsRepository.feel())
                send(ChangeTasteEffect.ShowSaveFailure)
            }
        }
    }

    private fun send(effect: ChangeTasteEffect) {
        _effects.trySend(effect)
    }
}
