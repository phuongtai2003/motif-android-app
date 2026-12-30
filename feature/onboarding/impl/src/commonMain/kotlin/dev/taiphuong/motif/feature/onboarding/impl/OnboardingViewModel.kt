package dev.taiphuong.motif.feature.onboarding.impl

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import dev.taiphuong.motif.domain.generation.usecase.IsModelChoicePending
import dev.taiphuong.motif.domain.taste.model.DesignMaterial
import dev.taiphuong.motif.domain.taste.model.Feel
import dev.taiphuong.motif.domain.taste.model.OnboardingStep
import dev.taiphuong.motif.domain.taste.model.Picks
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.repository.TasteRepository
import dev.taiphuong.motif.domain.taste.repository.TasteSettingsRepository
import dev.taiphuong.motif.domain.taste.repository.TasteWriteResult
import dev.taiphuong.motif.domain.taste.repository.designMaterial
import dev.taiphuong.motif.domain.taste.rule.sampleDesign
import dev.taiphuong.motif.domain.taste.rule.welcomeDesign
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal class OnboardingViewModel(
    private val tasteRepository: TasteRepository,
    private val tasteSettingsRepository: TasteSettingsRepository,
    private val templateRepository: TemplateRepository,
    private val isModelChoicePending: IsModelChoicePending,
) : ViewModel() {
    private val _state = MutableStateFlow(OnboardingUiState())
    val state: StateFlow<OnboardingUiState> = _state.asStateFlow()
    private val _effects = Channel<OnboardingEffect>(Channel.BUFFERED)
    val effects: Flow<OnboardingEffect> = _effects.receiveAsFlow()
    private val writesInOrder = Mutex()
    private lateinit var material: DesignMaterial

    init {
        viewModelScope.launch {
            val storedStep = tasteSettingsRepository.observeStep().first()
            if (storedStep == OnboardingStep.DONE) leave() else showStoredTaste(storedStep)
        }
    }

    fun onIntent(intent: OnboardingIntent) {
        val step = state.value.step
        if (step == null || state.value.isFinishing) return
        when (intent) {
            OnboardingIntent.Start -> if (step == OnboardingStep.WELCOME) goTo(OnboardingStep.THEMES)
            OnboardingIntent.SkipAll -> if (step == OnboardingStep.WELCOME) skipAll()
            is OnboardingIntent.Toggle -> if (step.kind == intent.tag.kind) toggle(intent.tag)
            OnboardingIntent.Continue -> if (state.value.canContinue) goTo(step.next)
            OnboardingIntent.Back -> if (step != OnboardingStep.WELCOME) goTo(step.previous)
            is OnboardingIntent.ShowFeel -> showFeel(intent.feel)
            OnboardingIntent.KeepFeel -> keepFeel()
        }
    }

    private suspend fun showStoredTaste(storedStep: OnboardingStep) {
        material = templateRepository.designMaterial()
        val picks = tasteRepository.picks() ?: Picks()
        val feel = tasteSettingsRepository.feel()
        _state.update {
            it.copy(options = material.tasteOptions(), welcomeDesign = welcomeDesign(material))
                .withTaste(picks, feel)
                .copy(step = storedStep.orStepOfMissingPick(picks))
        }
    }

    private fun goTo(wantedStep: OnboardingStep) {
        val step = wantedStep.orStepOfMissingPick(state.value.picks)
        _state.update { it.copy(step = step) }
        write { tasteSettingsRepository.setStep(step) }
    }

    private fun toggle(tag: Tag) {
        val picksBefore = state.value.picks
        val picks = picksBefore.toggled(tag)
        if (picks == picksBefore) return
        showPicks(picks)
        write {
            val isPicked = tag in picks.tags
            val hasNoRoom = isPicked && state.value.picks.namesOf(tag.kind).size > tag.kind.mostPicks
            if (hasNoRoom || tasteRepository.setPicked(tag, isPicked) is TasteWriteResult.Failed) {
                showPicks(state.value.picks.withPlaceOf(tag, picksBefore))
                send(OnboardingEffect.ShowSaveFailure)
            }
        }
    }

    private fun showPicks(picks: Picks) = _state.update { it.withTaste(picks, it.feel) }

    private fun showFeel(feel: Feel) = _state.update { it.withTaste(it.picks, feel) }

    private fun keepFeel() {
        val feel = state.value.feel
        write {
            if (tasteSettingsRepository.setFeel(feel) is TasteWriteResult.Failed) {
                showFeel(tasteSettingsRepository.feel())
                send(OnboardingEffect.ShowSaveFailure)
            }
        }
    }

    private fun skipAll() {
        _state.update { it.copy(isFinishing = true) }
        write {
            if (forgetTaste()) finish() else stayAfterFailure()
        }
    }

    private suspend fun forgetTaste(): Boolean {
        val isForgotten = tasteRepository.removePicks() is TasteWriteResult.Written &&
            tasteSettingsRepository.setFeel(Feel()) is TasteWriteResult.Written &&
            tasteSettingsRepository.setWantsFreshFeed(false) is TasteWriteResult.Written
        if (isForgotten) _state.update { it.withTaste(Picks(), Feel()) }
        return isForgotten
    }

    private suspend fun finish() = when (tasteSettingsRepository.setStep(OnboardingStep.DONE)) {
        TasteWriteResult.Written -> leave()
        TasteWriteResult.Failed -> stayAfterFailure()
    }

    private fun stayAfterFailure() {
        _state.update { it.copy(isFinishing = false) }
        send(OnboardingEffect.ShowSaveFailure)
    }

    private suspend fun leave() =
        send(if (isModelChoicePending()) OnboardingEffect.ShowChooseModel else OnboardingEffect.ShowFeed)

    private fun send(effect: OnboardingEffect) {
        _effects.trySend(effect)
    }

    private fun write(change: suspend () -> Unit) {
        viewModelScope.launch { writesInOrder.withLock { change() } }
    }

    private fun OnboardingUiState.withTaste(picks: Picks, feel: Feel) = copy(
        picks = picks,
        feel = feel,
        sample = sampleDesign(material, picks, feel),
        styleSamples = material.styleSamples(picks, feel),
    )
}

private fun Picks.withPlaceOf(tag: Tag, picksBefore: Picks): Picks {
    val otherTags = tags - tag
    val place = picksBefore.tags.indexOf(tag)
    if (place < 0) return Picks(otherTags)
    return Picks(otherTags.take(place) + tag + otherTags.drop(place))
}
