package dev.taiphuong.motif.feature.settings.impl.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.taiphuong.motif.domain.generation.nightly.NightlySchedule
import dev.taiphuong.motif.domain.generation.nightly.NightlyScheduleResult
import dev.taiphuong.motif.domain.generation.repository.ModelRepository
import dev.taiphuong.motif.domain.generation.repository.ModelState
import dev.taiphuong.motif.feature.onboarding.api.TastesNavKey
import dev.taiphuong.motif.feature.settings.api.AiModelsNavKey
import dev.taiphuong.motif.feature.settings.api.AppearanceNavKey
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class SettingsViewModel(
    private val nightlySchedule: NightlySchedule,
    private val modelRepository: ModelRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(SettingsUiState())
    val state: StateFlow<SettingsUiState> = _state.asStateFlow()
    private val _effects = Channel<SettingsEffect>(Channel.BUFFERED)
    val effects: Flow<SettingsEffect> = _effects.receiveAsFlow()

    init {
        followNightlySwitch()
    }

    fun onIntent(intent: SettingsIntent) {
        when (intent) {
            SettingsIntent.OpenTastes -> send(SettingsEffect.Navigate(TastesNavKey))
            SettingsIntent.OpenAppearance -> send(SettingsEffect.Navigate(AppearanceNavKey))
            SettingsIntent.OpenAiModels -> send(SettingsEffect.Navigate(AiModelsNavKey))
            is SettingsIntent.TurnNightlyDesigns -> turnNightlyDesigns(intent.isOn)
            SettingsIntent.OpenPhoneSettings -> send(SettingsEffect.OpenPhoneSettings)
            SettingsIntent.GoBack -> send(SettingsEffect.GoBack)
        }
    }

    private fun followNightlySwitch() {
        viewModelScope.launch {
            combine(nightlySchedule.observeIsOn(), modelRepository.models) { isOn, models ->
                val hasModel = models.any { it.state == ModelState.Ready }
                NightlySwitch(isOn = isOn && hasModel, hasModel = hasModel)
            }.collect { nightlySwitch -> _state.update { it.copy(nightlySwitch = nightlySwitch) } }
        }
    }

    private fun turnNightlyDesigns(isOn: Boolean) {
        viewModelScope.launch {
            when (if (isOn) nightlySchedule.turnOn() else nightlySchedule.turnOff()) {
                NightlyScheduleResult.Changed -> Unit
                NightlyScheduleResult.Failed -> send(SettingsEffect.ShowSaveFailure)
                NightlyScheduleResult.NotAllowed -> send(SettingsEffect.ShowNotAllowed)
            }
        }
    }

    private fun send(effect: SettingsEffect) {
        _effects.trySend(effect)
    }
}
