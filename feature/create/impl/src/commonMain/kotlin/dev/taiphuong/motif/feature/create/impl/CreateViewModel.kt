package dev.taiphuong.motif.feature.create.impl

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.taiphuong.motif.core.designsystem.text.fittedInto
import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.ui.DesignCell
import dev.taiphuong.motif.core.ui.toCells
import dev.taiphuong.motif.domain.design.model.DesignWishes
import dev.taiphuong.motif.domain.design.repository.DesignRepository
import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import dev.taiphuong.motif.domain.generation.model.CreateDesignResult
import dev.taiphuong.motif.domain.generation.model.ReadRequestResult
import dev.taiphuong.motif.domain.generation.repository.ModelRepository
import dev.taiphuong.motif.domain.generation.repository.ModelState
import dev.taiphuong.motif.domain.generation.repository.canArrange
import dev.taiphuong.motif.domain.generation.usecase.CreateDesign
import dev.taiphuong.motif.domain.generation.usecase.ReadDesignRequest
import dev.taiphuong.motif.domain.taste.model.DesignMaterial
import dev.taiphuong.motif.domain.taste.repository.designMaterial
import dev.taiphuong.motif.feature.settings.api.AiModelsNavKey
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.withIndex
import kotlinx.coroutines.launch

internal const val LONGEST_TEXT = 300

internal class CreateViewModel(
    private val designRepository: DesignRepository,
    private val templateRepository: TemplateRepository,
    private val modelRepository: ModelRepository,
    private val readDesignRequest: ReadDesignRequest,
    private val createDesign: CreateDesign,
) : ViewModel() {
    private val _state = MutableStateFlow(CreateUiState())
    val state: StateFlow<CreateUiState> = _state.asStateFlow()
    private val _effects = Channel<CreateEffect>(Channel.BUFFERED)
    val effects: Flow<CreateEffect> = _effects.receiveAsFlow()
    private var requestJob: Job? = null
    private var material: DesignMaterial? = null

    init {
        viewModelScope.launch { followModels() }
    }

    fun onIntent(intent: CreateIntent) {
        when (intent) {
            is CreateIntent.ChangeText -> changeText(intent.text)
            is CreateIntent.OpenChooser -> openChooser(intent.wish)
            CreateIntent.CloseChooser -> _state.update { it.copy(openTile = null) }
            is CreateIntent.Pick -> pick(intent.choice)
            CreateIntent.Make -> startRequest()
            is CreateIntent.MakeAs -> makeAs(intent.type)
            CreateIntent.Cancel -> cancelRequest()
            CreateIntent.OpenDesign -> openDesign()
            CreateIntent.DismissBanner -> dismissBanner()
            CreateIntent.OpenModels -> send(CreateEffect.Navigate(AiModelsNavKey))
        }
    }

    private fun send(effect: CreateEffect) {
        _effects.trySend(effect)
    }

    private suspend fun followModels() {
        modelRepository.models.collect { models ->
            val hasModel = models.any { it.state == ModelState.Ready }
            val canArrange = models.canArrange()
            _state.update { if (hasModel) it.withModel(canArrange) else it.copy(hasModel = false, canArrange = false) }
        }
    }

    private fun changeText(text: String) {
        _state.update { if (it.isRunning) it else it.withText(text.fittedInto(it.text, LONGEST_TEXT)) }
    }

    private fun openChooser(wish: Wish) {
        _state.update { if (it.canChangeTiles && it.chooser == null) it.copy(openTile = wish) else it }
    }

    private fun pick(choice: Choice) {
        val material = material ?: return
        _state.update { if (it.chooser == choice.wish) it.withPick(choice, material) else it }
    }

    private fun makeAs(type: ComponentType) {
        val material = material ?: return
        if (!state.value.canChangeTiles) return
        _state.update { it.withPick(Choice.Type(type), material) }
        startRequest()
    }

    private fun startRequest() {
        val current = state.value
        if (!current.canMake) return
        val found = current.shownRequest?.found
        requestJob?.cancel()
        _state.update {
            it.copy(
                request = if (found == null) CreateRequest.Reading(it.text) else CreateRequest.Making(found),
                openTile = null,
            )
        }
        requestJob = viewModelScope.launch {
            if (found == null) read(current.text) else make(found)
        }
    }

    private fun cancelRequest() {
        val request = state.value.request
        if (!state.value.isRunning) return
        _state.update { it.copy(request = request?.withoutResult()) }
        requestJob?.cancel()
    }

    private fun openDesign() {
        val request = state.value.shownRequest
        if (request is CreateRequest.Done) send(CreateEffect.ShowDetail(request.design.id))
    }

    private fun dismissBanner() {
        _state.update { current ->
            current.doneRequest?.let { current.copy(request = it.copy(isDismissed = true)) } ?: current
        }
    }

    private suspend fun read(text: String) {
        when (val result = readDesignRequest(text, modelRepository.canArrange())) {
            is ReadRequestResult.Failed ->
                show(CreateRequest.Failed(text, found = null, CreateProblem.Model(result.reason)))

            is ReadRequestResult.Read -> {
                val material = templateRepository.designMaterial()
                this.material = material
                val found = material.foundWishes(text, result.wishes)
                show(CreateRequest.Making(found))
                make(found)
            }
        }
    }

    private suspend fun make(found: FoundWishes) {
        when (val result = createDesign(found.text, found.wishes, found.read)) {
            is CreateDesignResult.Created -> followDesign(result.id, madeFrom = found.wishes)
            is CreateDesignResult.NoTemplate -> showProblem(found, CreateProblem.NoTemplate(result.component))
            CreateDesignResult.NoWidgetKind -> showProblem(found, CreateProblem.NoWidgetKind)
            is CreateDesignResult.Failed -> showProblem(found, CreateProblem.Model(result.reason))
            CreateDesignResult.NotStored -> showProblem(found, CreateProblem.NotStored)
        }
    }

    private suspend fun followDesign(id: DesignId, madeFrom: DesignWishes) {
        val templates = templateRepository.templates().associateBy { it.id }
        designRepository.observeDesign(id).withIndex().collect { (index, design) ->
            val cell = listOfNotNull(design).toCells(templates).firstOrNull()
            currentCoroutineContext().ensureActive()
            _state.update { it.copy(request = it.request?.withDesign(cell, madeFrom)) }
            if (index == 0 && cell != null) send(CreateEffect.ShowDetail(id))
        }
    }

    private suspend fun showProblem(found: FoundWishes, problem: CreateProblem) =
        show(CreateRequest.Failed(found.text, found, problem))

    private suspend fun show(request: CreateRequest) {
        currentCoroutineContext().ensureActive()
        _state.update { it.copy(request = request) }
    }
}

private fun CreateUiState.withModel(canArrange: Boolean): CreateUiState =
    copy(hasModel = true, canArrange = canArrange, request = request?.withModel(canArrange))

private fun CreateRequest.withModel(canArrange: Boolean): CreateRequest? = when {
    canArrange && missedTemplate && found?.wishes?.lacksWidgetKind == true -> null
    missedModel || (canArrange && missedTemplate) || (!canArrange && missedWidgetKind) -> withoutResult()
    else -> this
}

private fun CreateUiState.withText(text: String): CreateUiState =
    copy(text = text, openTile = openTile.takeIf { text == this.text })

private fun CreateUiState.withPick(choice: Choice, material: DesignMaterial): CreateUiState {
    val found = request?.found ?: return this
    val changed = material.foundWishes(found.text, found.read, found.wishes.with(choice))
    return copy(request = request.withTiles(changed), openTile = openTile.takeIf { it == Wish.STYLE })
}

private fun CreateRequest.withTiles(found: FoundWishes): CreateRequest = when (this) {
    is CreateRequest.Reading, is CreateRequest.Making -> this
    is CreateRequest.Canceled -> copy(found = found)
    is CreateRequest.Done -> copy(found = found)
    is CreateRequest.Failed -> if (problem.isGoneWith(found)) CreateRequest.Canceled(found) else copy(found = found)
}

private fun CreateProblem.isGoneWith(found: FoundWishes): Boolean = when (this) {
    is CreateProblem.NoTemplate -> component != found.wishes.component
    CreateProblem.NoWidgetKind -> !found.wishes.lacksWidgetKind
    is CreateProblem.Model, CreateProblem.NotStored -> false
}

private fun CreateRequest.withDesign(design: DesignCell?, madeFrom: DesignWishes): CreateRequest? = when {
    design == null -> withoutResult()
    this is CreateRequest.Done -> copy(design = design)
    else -> found?.let { CreateRequest.Done(it, design, madeFrom) }
}

private fun CreateRequest.withoutResult(): CreateRequest? = found?.let(CreateRequest::Canceled)
