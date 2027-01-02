package dev.taiphuong.motif.shared.start

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.taiphuong.motif.domain.design.repository.DesignRepository
import dev.taiphuong.motif.domain.design.repository.DesignStorage
import dev.taiphuong.motif.domain.design.repository.DesignStorageState
import dev.taiphuong.motif.domain.generation.engine.ModelSession
import dev.taiphuong.motif.domain.generation.repository.ModelRepository
import dev.taiphuong.motif.domain.generation.usecase.IsModelChoicePending
import dev.taiphuong.motif.domain.settings.AppearanceRepository
import dev.taiphuong.motif.domain.taste.model.OnboardingStep
import dev.taiphuong.motif.domain.taste.repository.TasteSettingsRepository
import dev.taiphuong.motif.domain.taste.usecase.StartNewDay
import dev.taiphuong.motif.domain.widget.usecase.FollowSavedDesigns
import dev.taiphuong.motif.domain.widget.usecase.KeepWidgetsRight
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MainViewModel(
    appearanceRepository: AppearanceRepository,
    private val designStorage: DesignStorage,
    private val tasteSettingsRepository: TasteSettingsRepository,
    private val isModelChoicePending: IsModelChoicePending,
    private val modelRepository: ModelRepository,
    private val modelSession: Lazy<ModelSession>,
    private val designRepository: Lazy<DesignRepository>,
    private val startNewDay: Lazy<StartNewDay>,
    private val keepWidgetsRight: Lazy<KeepWidgetsRight>,
    private val followSavedDesigns: Lazy<FollowSavedDesigns>,
) : ViewModel() {
    private val _state = MutableStateFlow(MainUiState())
    val state: StateFlow<MainUiState> = _state.asStateFlow()

    private var storageRequest: Job? = null
    private var deletion: Job? = null
    private var entering: Job? = null
    private var wasLeft = false

    init {
        viewModelScope.launch {
            appearanceRepository.observeAppearance().collect { appearance ->
                _state.update { it.copy(appearance = appearance) }
            }
        }
        viewModelScope.launch {
            showStartScreen(designStorage.open())
            modelRepository.resumeDownloads()
        }
        viewModelScope.launch {
            state.first { it.isStorageOpen() }
            followSavedDesigns.value()
        }
    }

    fun onIntent(intent: MainIntent) {
        when (intent) {
            MainIntent.FirstFrameShown -> deleteOldDesigns()
            MainIntent.TryAgain -> tryAgain()
            MainIntent.StartFresh -> startFresh()
            MainIntent.EnterApp -> enterApp()
            MainIntent.LeaveApp -> leaveApp()
        }
    }

    private fun enterApp() {
        val comesBack = wasLeft
        wasLeft = false
        entering = viewModelScope.launch {
            val startScreen = state.first { it.startScreen != null }.startScreen
            if (comesBack) startNewDayBefore(startScreen)
            ensureActive()
            modelSession.value.enterApp()
            if (state.value.isStorageOpen()) followSavedDesigns.value.catchUp()
            keepWidgetsRight.value()
        }
    }

    private fun leaveApp() {
        entering?.cancel()
        wasLeft = true
        if (state.value.startScreen != null) modelSession.value.leaveApp()
    }

    private fun deleteOldDesigns() {
        if (!state.value.isStorageOpen() || deletion != null) return
        deletion = viewModelScope.launch { designRepository.value.deleteOldDesigns() }
    }

    private fun MainUiState.isStorageOpen(): Boolean = when (startScreen) {
        null, StartScreen.DATABASE_ERROR -> false
        StartScreen.ONBOARDING, StartScreen.CHOOSE_MODEL, StartScreen.FEED -> true
    }

    private fun tryAgain() {
        if (!canRequestStorage()) return
        storageRequest = viewModelScope.launch {
            val storageState = designStorage.open()
            _state.update { it.copy(hasTryAgainFailed = storageState == DesignStorageState.Unreadable) }
            showStartScreen(storageState)
        }
    }

    private fun startFresh() {
        if (!canRequestStorage()) return
        storageRequest = viewModelScope.launch {
            followSavedDesigns.value.forgetDesigns()
            viewModelScope.launch { keepWidgetsRight.value() }
            showStartScreen(designStorage.startFresh())
        }
    }

    private fun canRequestStorage(): Boolean =
        state.value.startScreen == StartScreen.DATABASE_ERROR && storageRequest?.isActive != true

    private suspend fun showStartScreen(storageState: DesignStorageState) {
        val startScreen = startScreenFor(storageState)
        startNewDayBefore(startScreen)
        _state.update { it.copy(startScreen = startScreen) }
        if (startScreen == StartScreen.ONBOARDING) moveOnAfterOnboarding(storageState)
    }

    private fun moveOnAfterOnboarding(storageState: DesignStorageState) = viewModelScope.launch {
        tasteSettingsRepository.observeStep().first { it == OnboardingStep.DONE }
        showStartScreen(storageState)
    }

    private suspend fun startNewDayBefore(startScreen: StartScreen?) {
        when (startScreen) {
            null, StartScreen.DATABASE_ERROR, StartScreen.ONBOARDING -> Unit
            StartScreen.CHOOSE_MODEL, StartScreen.FEED -> startNewDay.value()
        }
    }

    private suspend fun startScreenFor(storageState: DesignStorageState): StartScreen = when {
        storageState == DesignStorageState.Unreadable -> StartScreen.DATABASE_ERROR
        tasteSettingsRepository.observeStep().first() != OnboardingStep.DONE -> StartScreen.ONBOARDING
        isModelChoicePending() -> StartScreen.CHOOSE_MODEL
        else -> StartScreen.FEED
    }
}
