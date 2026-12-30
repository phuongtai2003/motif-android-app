package dev.taiphuong.motif.feature.onboarding.impl.tastes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.taiphuong.motif.domain.taste.model.TasteChange
import dev.taiphuong.motif.domain.taste.repository.TasteRepository
import dev.taiphuong.motif.domain.taste.repository.TasteSettingsRepository
import dev.taiphuong.motif.domain.taste.repository.TasteWriteResult
import dev.taiphuong.motif.domain.taste.usecase.ChangeTaste
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class TastesViewModel(
    private val tasteRepository: TasteRepository,
    private val tasteSettingsRepository: TasteSettingsRepository,
    private val changeTaste: ChangeTaste,
) : ViewModel() {
    private val _state = MutableStateFlow(TastesUiState())
    val state: StateFlow<TastesUiState> = _state.asStateFlow()
    private val _effects = Channel<TastesEffect>(Channel.BUFFERED)
    val effects: Flow<TastesEffect> = _effects.receiveAsFlow()

    init {
        viewModelScope.launch {
            combine(tasteRepository.observePicks(), tasteSettingsRepository.observeFeel(), ::Pair)
                .collect { (picks, feel) -> _state.update { it.copy(picks = picks, feel = feel) } }
        }
    }

    fun onIntent(intent: TastesIntent) {
        when (intent) {
            is TastesIntent.Change -> send(TastesEffect.ShowPart(intent.part))
            is TastesIntent.Ask -> _state.update { it.copy(question = intent.question) }
            TastesIntent.Dismiss -> closeQuestion()
            TastesIntent.Confirm -> confirm()
            TastesIntent.GoBack -> send(TastesEffect.GoBack)
        }
    }

    private fun confirm() {
        val question = state.value.question ?: return
        closeQuestion()
        when (question) {
            TasteQuestion.FILL_AGAIN -> fillFeedAgain()
            TasteQuestion.START_OVER -> send(TastesEffect.ShowStartOver)
            TasteQuestion.RESET -> reset()
        }
    }

    private fun closeQuestion() = _state.update { it.copy(question = null) }

    private fun fillFeedAgain() {
        viewModelScope.launch {
            when (tasteSettingsRepository.setWantsFreshFeed(true)) {
                TasteWriteResult.Written -> send(TastesEffect.ShowFeed)
                TasteWriteResult.Failed -> send(TastesEffect.ShowFillFailure)
            }
        }
    }

    private fun reset() {
        viewModelScope.launch {
            if (changeTaste(TasteChange.Reset) is TasteWriteResult.Failed) send(TastesEffect.ShowResetFailure)
        }
    }

    private fun send(effect: TastesEffect) {
        _effects.trySend(effect)
    }
}
