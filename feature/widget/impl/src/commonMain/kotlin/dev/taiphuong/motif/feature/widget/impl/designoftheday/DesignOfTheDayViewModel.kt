package dev.taiphuong.motif.feature.widget.impl.designoftheday

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.taiphuong.motif.domain.widget.model.AddWidgetResult
import dev.taiphuong.motif.domain.widget.model.DayDesign
import dev.taiphuong.motif.domain.widget.usecase.AddWidget
import dev.taiphuong.motif.domain.widget.usecase.FollowSavedDesigns
import dev.taiphuong.motif.domain.widget.usecase.KeepWidgetsRight
import dev.taiphuong.motif.domain.widget.usecase.ObserveDesignsOfTheDay
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val KEY_BY_HAND = "by_hand"

internal class DesignOfTheDayViewModel(
    private val observeDesignsOfTheDay: ObserveDesignsOfTheDay,
    private val addWidget: AddWidget,
    private val keepWidgetsRight: KeepWidgetsRight,
    private val followSavedDesigns: FollowSavedDesigns,
    private val savedState: SavedStateHandle,
    private val drawingScope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main),
) : ViewModel() {
    private val _state = MutableStateFlow(DesignOfTheDayUiState(isByHand = savedState[KEY_BY_HAND] ?: false))
    val state: StateFlow<DesignOfTheDayUiState> = _state.asStateFlow()

    private val _effects = Channel<DesignOfTheDayEffect>(Channel.BUFFERED)
    val effects: Flow<DesignOfTheDayEffect> = _effects.receiveAsFlow()

    init {
        viewModelScope.launch {
            observeDesignsOfTheDay().collect { designs -> _state.update { it.copy(designs = designs) } }
        }
        if (state.value.isByHand) drawForHomeScreen()
    }

    fun onIntent(intent: DesignOfTheDayIntent) {
        when (intent) {
            DesignOfTheDayIntent.Add -> add()
        }
    }

    private fun add() {
        val designs = state.value.designs.orEmpty()
        if (designs.isEmpty() || state.value.isAdding) return
        _state.update { it.copy(isAdding = true) }
        viewModelScope.launch {
            when (addAndCatchUp(designs)) {
                AddWidgetResult.ASKED -> send(DesignOfTheDayEffect.Dismiss)
                AddWidgetResult.BY_HAND -> showStepsByHand()
                AddWidgetResult.FAILED, AddWidgetResult.NEEDS_DAY, AddWidgetResult.NEEDS_CITY -> showFailure()
            }
        }
    }

    private suspend fun addAndCatchUp(designs: List<DayDesign>): AddWidgetResult = try {
        addWidget.addDesignOfTheDay(designs)
    } finally {
        drawingScope.launch { followSavedDesigns.catchUp() }
    }

    private fun showStepsByHand() {
        savedState[KEY_BY_HAND] = true
        _state.update { it.copy(isByHand = true, isAdding = false) }
        drawForHomeScreen()
    }

    private fun showFailure() {
        _state.update { it.copy(isAdding = false) }
        send(DesignOfTheDayEffect.ShowFailure)
    }

    private fun drawForHomeScreen() {
        drawingScope.launch { keepWidgetsRight() }
    }

    private fun send(effect: DesignOfTheDayEffect) {
        _effects.trySend(effect)
    }
}
