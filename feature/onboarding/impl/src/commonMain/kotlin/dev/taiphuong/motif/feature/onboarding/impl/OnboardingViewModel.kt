package dev.taiphuong.motif.feature.onboarding.impl

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import dev.taiphuong.motif.domain.generation.usecase.IsModelChoicePending
import dev.taiphuong.motif.domain.taste.model.DesignMaterial
import dev.taiphuong.motif.domain.taste.model.Feel
import dev.taiphuong.motif.domain.taste.model.OnboardingStep
import dev.taiphuong.motif.domain.taste.model.PairAnswer
import dev.taiphuong.motif.domain.taste.model.PairSide
import dev.taiphuong.motif.domain.taste.model.Picks
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.repository.TasteRepository
import dev.taiphuong.motif.domain.taste.repository.TasteSettingsRepository
import dev.taiphuong.motif.domain.taste.repository.TasteWriteResult
import dev.taiphuong.motif.domain.taste.repository.designMaterial
import dev.taiphuong.motif.domain.taste.rule.sampleDesign
import dev.taiphuong.motif.domain.taste.rule.tastePairs
import dev.taiphuong.motif.domain.taste.rule.welcomeDesign
import dev.taiphuong.motif.domain.taste.usecase.MakeTasteDesigns
import dev.taiphuong.motif.domain.taste.usecase.StartFeedAgain
import kotlin.random.Random
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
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

private const val ANSWER_MILLIS = 300L

private data class TasteOfDesigns(val tags: Set<Tag>, val feel: Feel, val answers: List<PairAnswer>)

internal class OnboardingViewModel(
    private val tasteRepository: TasteRepository,
    private val tasteSettingsRepository: TasteSettingsRepository,
    private val templateRepository: TemplateRepository,
    private val makeTasteDesigns: MakeTasteDesigns,
    private val startFeedAgain: StartFeedAgain,
    private val isModelChoicePending: IsModelChoicePending,
) : ViewModel() {
    private val _state = MutableStateFlow(OnboardingUiState())
    val state: StateFlow<OnboardingUiState> = _state.asStateFlow()
    private val _effects = Channel<OnboardingEffect>(Channel.BUFFERED)
    val effects: Flow<OnboardingEffect> = _effects.receiveAsFlow()
    private val writesInOrder = Mutex()
    private lateinit var material: DesignMaterial
    private var answerMark: Job? = null
    private var lastAnswers = emptyList<PairAnswer>()
    private var tasteOfDesigns: TasteOfDesigns? = null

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
            OnboardingIntent.Continue -> if (step in stepsOfPicks && state.value.canContinue) goOn(step.next)
            OnboardingIntent.Back -> if (step != OnboardingStep.WELCOME) goOn(step.previous)
            is OnboardingIntent.ShowFeel -> showFeel(intent.feel)
            OnboardingIntent.KeepFeel -> keepFeel()
            is OnboardingIntent.Answer -> if (step == OnboardingStep.THIS_OR_THAT) answer(intent.side)
            OnboardingIntent.SkipRound -> if (step == OnboardingStep.THIS_OR_THAT) endRound()
            is OnboardingIntent.Change -> if (step == OnboardingStep.YOUR_TASTE) change(intent.step)
            OnboardingIntent.Finish -> if (step == OnboardingStep.YOUR_TASTE) fillFeedAndFinish()
        }
    }

    private suspend fun showStoredTaste(storedStep: OnboardingStep) {
        material = templateRepository.designMaterial()
        val picks = tasteRepository.picks() ?: Picks()
        val feel = tasteSettingsRepository.feel()
        _state.update {
            it.copy(options = material.tasteOptions(), welcomeDesign = welcomeDesign(material))
                .withTaste(picks, feel)
        }
        show(storedStep.orStepOfMissingPick(picks))
    }

    private fun goOn(neighbor: OnboardingStep) {
        if (state.value.isChangingTaste) returnToYourTaste() else goTo(neighbor)
    }

    private fun returnToYourTaste() {
        val hasMissingPick =
            OnboardingStep.YOUR_TASTE.orStepOfMissingPick(state.value.picks) != OnboardingStep.YOUR_TASTE
        if (hasMissingPick) return
        _state.update { it.copy(isChangingTaste = false) }
        goTo(OnboardingStep.YOUR_TASTE)
    }

    private fun change(step: OnboardingStep) {
        if (step !in stepsOfPicks) return
        _state.update { it.copy(isChangingTaste = true) }
        goTo(step)
    }

    private fun goTo(wantedStep: OnboardingStep) {
        val step = wantedStep.orStepOfMissingPick(state.value.picks)
        write { tasteSettingsRepository.setStep(step) }
        show(step)
    }

    private fun show(step: OnboardingStep) {
        answerMark?.cancel()
        _state.update { it.copy(step = step) }
        when (step) {
            OnboardingStep.THIS_OR_THAT -> startRound()
            OnboardingStep.YOUR_TASTE -> showDesignsOfTaste()
            else -> Unit
        }
    }

    private fun startRound() = _state.update {
        it.copy(round = ThisOrThatRound(tastePairs(material, it.picks, it.feel, Random.Default)))
    }

    private fun answer(side: PairSide) {
        val round = state.value.round ?: return
        val isOfCurrentPair = side == round.currentPair.first || side == round.currentPair.second
        if (round.isShowingAnswer || !isOfCurrentPair) return
        val answeredRound = round.copy(answers = round.answers + side.answer, isShowingAnswer = true)
        _state.update { it.copy(round = answeredRound) }
        answerMark = viewModelScope.launch {
            delay(ANSWER_MILLIS)
            if (answeredRound.isComplete) endRound() else showNextPair(answeredRound)
        }
    }

    private fun showNextPair(round: ThisOrThatRound) =
        _state.update { it.copy(round = round.copy(isShowingAnswer = false)) }

    private fun endRound() {
        val answers = state.value.round?.answers.orEmpty()
        write { storeAnswers(answers) }
        goTo(OnboardingStep.YOUR_TASTE)
    }

    private suspend fun storeAnswers(answers: List<PairAnswer>) {
        val tags = answers.filterIsInstance<PairAnswer.OfTag>().map { it.tag }
        val feelChange = answers.filterIsInstance<PairAnswer.OfFeel>().lastOrNull()?.change
        val results = listOf(
            tasteRepository.replaceAnswers(tags),
            tasteSettingsRepository.setFeelChange(feelChange),
        )
        if (TasteWriteResult.Failed in results) send(OnboardingEffect.ShowSaveFailure)
        lastAnswers = answers
        showFeel(tasteSettingsRepository.feel())
    }

    private fun showDesignsOfTaste() = write {
        val current = state.value
        val taste = TasteOfDesigns(current.picks.tags.toSet(), current.feel, lastAnswers)
        if (current.step == OnboardingStep.YOUR_TASTE && taste != tasteOfDesigns) {
            _state.update { it.copy(tasteDesigns = emptyList()) }
            val designs = makeTasteDesigns(current.picks)
            _state.update { it.copy(tasteDesigns = designs) }
            tasteOfDesigns = taste
        }
    }

    private fun fillFeedAndFinish() {
        if (state.value.tasteDesigns.isEmpty()) return
        _state.update { it.copy(isFinishing = true) }
        write {
            if (tasteSettingsRepository.setWantsFreshFeed(true) is TasteWriteResult.Written) {
                startFeedAgain(state.value.tasteDesigns)
                finish()
            } else {
                stayAfterFailure()
            }
        }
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
