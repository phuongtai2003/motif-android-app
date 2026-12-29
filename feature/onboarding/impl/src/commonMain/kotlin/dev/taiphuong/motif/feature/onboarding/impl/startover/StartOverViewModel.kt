package dev.taiphuong.motif.feature.onboarding.impl.startover

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import dev.taiphuong.motif.domain.taste.model.DesignMaterial
import dev.taiphuong.motif.domain.taste.model.Feel
import dev.taiphuong.motif.domain.taste.model.OnboardingStep
import dev.taiphuong.motif.domain.taste.model.Picks
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.model.TasteChange
import dev.taiphuong.motif.domain.taste.repository.TasteWriteResult
import dev.taiphuong.motif.domain.taste.repository.designMaterial
import dev.taiphuong.motif.domain.taste.usecase.ChangeTaste
import dev.taiphuong.motif.feature.onboarding.impl.ShownTaste
import dev.taiphuong.motif.feature.onboarding.impl.kind
import dev.taiphuong.motif.feature.onboarding.impl.next
import dev.taiphuong.motif.feature.onboarding.impl.previous
import dev.taiphuong.motif.feature.onboarding.impl.shownTaste
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class StartOverViewModel(
    private val templateRepository: TemplateRepository,
    private val changeTaste: ChangeTaste,
) : ViewModel() {
    private val _state = MutableStateFlow(StartOverUiState())
    val state: StateFlow<StartOverUiState> = _state.asStateFlow()
    private val _effects = Channel<StartOverEffect>(Channel.BUFFERED)
    val effects: Flow<StartOverEffect> = _effects.receiveAsFlow()
    private lateinit var material: DesignMaterial

    init {
        viewModelScope.launch {
            material = templateRepository.designMaterial()
            _state.update { it.copy(taste = material.shownTaste(Picks(), Feel())) }
        }
    }

    fun onIntent(intent: StartOverIntent) {
        if (state.value.isFinishing) return
        when (intent) {
            is StartOverIntent.Toggle -> toggle(intent.tag)
            is StartOverIntent.ShowFeel -> changeShownTaste { material.shownTaste(it.picks, intent.feel) }
            StartOverIntent.Continue -> goOn()
            StartOverIntent.Back -> goBack()
        }
    }

    private fun toggle(tag: Tag) {
        if (tag.kind != state.value.step.kind) return
        changeShownTaste { material.shownTaste(it.picks.toggled(tag), it.feel) }
    }

    private fun changeShownTaste(change: (ShownTaste) -> ShownTaste) =
        _state.update { it.copy(taste = it.taste?.let(change)) }

    private fun goOn() {
        val current = state.value
        if (!current.canContinue) return
        if (current.step == OnboardingStep.FEEL) finish() else show(current.step.next)
    }

    private fun goBack() {
        val step = state.value.step
        if (step == OnboardingStep.THEMES) send(StartOverEffect.GoBack) else show(step.previous)
    }

    private fun show(step: OnboardingStep) = _state.update { it.copy(step = step) }

    private fun finish() {
        val taste = state.value.taste ?: return
        _state.update { it.copy(isFinishing = true) }
        viewModelScope.launch {
            when (changeTaste(TasteChange.StartOver(taste.picks, taste.feel))) {
                TasteWriteResult.Written -> send(StartOverEffect.GoBack)
                TasteWriteResult.Failed -> stayAfterFailure()
            }
        }
    }

    private fun stayAfterFailure() {
        _state.update { it.copy(isFinishing = false) }
        send(StartOverEffect.ShowSaveFailure)
    }

    private fun send(effect: StartOverEffect) {
        _effects.trySend(effect)
    }
}
