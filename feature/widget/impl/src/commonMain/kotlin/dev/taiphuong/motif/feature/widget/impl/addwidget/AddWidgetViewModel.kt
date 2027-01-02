package dev.taiphuong.motif.feature.widget.impl.addwidget

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.design.blocks.manifestOf
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.resolved
import dev.taiphuong.motif.domain.design.repository.DesignRepository
import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.widget.model.AddWidgetResult
import dev.taiphuong.motif.domain.widget.model.WidgetSetup
import dev.taiphuong.motif.domain.widget.model.today
import dev.taiphuong.motif.domain.widget.usecase.AddWidget
import dev.taiphuong.motif.domain.widget.usecase.KeepWidgetsRight
import dev.taiphuong.motif.feature.widget.api.AddWidgetNavKey
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate

private const val KEY_TEXT = "countdown_text"
private const val KEY_DAY = "countdown_day"
private const val KEY_BY_HAND = "by_hand"

internal class AddWidgetViewModel(
    private val designRepository: DesignRepository,
    private val templateRepository: TemplateRepository,
    private val addWidget: AddWidget,
    private val keepWidgetsRight: KeepWidgetsRight,
    private val savedState: SavedStateHandle,
    private val key: AddWidgetNavKey,
    today: () -> LocalDate = ::today,
    private val drawingScope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main),
) : ViewModel() {
    private val _state = MutableStateFlow(AddWidgetUiState(today = today()))
    val state: StateFlow<AddWidgetUiState> = _state.asStateFlow()

    private val _effects = Channel<AddWidgetEffect>(Channel.BUFFERED)
    val effects: Flow<AddWidgetEffect> = _effects.receiveAsFlow()

    private var drawing: Job? = null

    init {
        viewModelScope.launch { loadDesign() }
    }

    fun onIntent(intent: AddWidgetIntent) {
        when (intent) {
            is AddWidgetIntent.SetText -> setText(intent.text)
            AddWidgetIntent.OpenCalendar -> _state.update { it.copy(isCalendarOpen = true) }
            AddWidgetIntent.DismissCalendar -> _state.update { it.copy(isCalendarOpen = false) }
            is AddWidgetIntent.SetDay -> setDay(intent.day)
            AddWidgetIntent.Add -> submit()
        }
    }

    private suspend fun loadDesign() {
        val recipe = designRepository.observeDesign(key.designId).first()?.recipe
        val manifest = recipe?.let { templateRepository.manifestOf(it) }
        if (recipe == null || manifest == null) return send(AddWidgetEffect.Dismiss)
        val needsDay = recipe.blocks?.widget == WidgetKind.COUNTDOWN
        val isByHand = savedState.get<Boolean>(KEY_BY_HAND) == true
        val savedDay = savedState.get<String>(KEY_DAY)?.let { LocalDate.parse(it) }
        val step = if (needsDay && !isByHand) AddWidgetStep.COUNTDOWN else AddWidgetStep.BY_HAND
        _state.update {
            it.copy(
                recipe = recipe.resolved(manifest),
                step = step,
                text = savedState[KEY_TEXT] ?: recipe.caption().asCountdownText(),
                day = savedDay?.takeIf { day -> day in it.selectableDays },
            )
        }
        if (step == AddWidgetStep.BY_HAND) drawForHomeScreen()
    }

    private fun setText(typed: String) {
        val text = typed.asCountdownText()
        savedState[KEY_TEXT] = text
        _state.update { it.copy(text = text) }
    }

    private fun setDay(day: LocalDate) {
        if (day !in state.value.selectableDays) return
        savedState[KEY_DAY] = day.toString()
        _state.update { it.copy(day = day, isCalendarOpen = false) }
    }

    private fun submit() {
        val recipe = state.value.previewRecipe ?: return
        val day = state.value.day ?: return
        if (!state.value.canAdd) return
        _state.update { it.copy(isAdding = true) }
        viewModelScope.launch {
            val result = addWidget(recipe, WidgetSetup.Countdown(day))
            _state.update { it.copy(isAdding = false) }
            when (result) {
                AddWidgetResult.ASKED -> send(AddWidgetEffect.Dismiss)

                AddWidgetResult.BY_HAND -> {
                    savedState[KEY_BY_HAND] = true
                    _state.update { it.copy(step = AddWidgetStep.BY_HAND) }
                    drawForHomeScreen()
                }

                AddWidgetResult.FAILED, AddWidgetResult.NEEDS_DAY -> send(AddWidgetEffect.ShowFailure)
            }
        }
    }

    private fun drawForHomeScreen() {
        if (drawing?.isActive == true) return
        drawing = drawingScope.launch { keepWidgetsRight() }
    }

    private fun Recipe.caption(): String = blocks?.rows
        ?.flatMap { it.blocks }
        ?.find { it.kind == BlockKind.CAPTION }
        ?.value(0)
        .orEmpty()

    private fun String.asCountdownText(): String =
        replace('\n', ' ').replace('\r', ' ').take(MAX_COUNTDOWN_TEXT).dropLastWhile { it.isHighSurrogate() }

    private fun send(effect: AddWidgetEffect) {
        _effects.trySend(effect)
    }
}
