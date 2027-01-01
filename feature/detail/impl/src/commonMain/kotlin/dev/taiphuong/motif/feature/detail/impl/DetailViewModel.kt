package dev.taiphuong.motif.feature.detail.impl

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.domain.design.blocks.BlockLook
import dev.taiphuong.motif.domain.design.blocks.manifestOf
import dev.taiphuong.motif.domain.design.blocks.toManifest
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TemplateManifest
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.model.TokenWording
import dev.taiphuong.motif.domain.design.model.resolved
import dev.taiphuong.motif.domain.design.model.sharedTokens
import dev.taiphuong.motif.domain.design.prompt.vaguePromptOf
import dev.taiphuong.motif.domain.design.repository.DesignRepository
import dev.taiphuong.motif.domain.design.repository.DesignVersion
import dev.taiphuong.motif.domain.design.repository.DesignWriteResult
import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import dev.taiphuong.motif.domain.design.rule.ShuffleLocks
import dev.taiphuong.motif.domain.design.rule.ShuffleResult
import dev.taiphuong.motif.domain.design.rule.compilePrompt
import dev.taiphuong.motif.domain.design.rule.cutTo
import dev.taiphuong.motif.domain.design.usecase.FindOtherDesigns
import dev.taiphuong.motif.domain.design.usecase.ShuffleDesign
import dev.taiphuong.motif.domain.generation.engine.FailureReason
import dev.taiphuong.motif.domain.generation.remix.LONGEST_WISH
import dev.taiphuong.motif.domain.generation.remix.RemixDesign
import dev.taiphuong.motif.domain.generation.remix.RemixRequest
import dev.taiphuong.motif.domain.generation.remix.RemixResult
import dev.taiphuong.motif.domain.generation.repository.ModelRepository
import dev.taiphuong.motif.domain.generation.repository.canArrange
import dev.taiphuong.motif.domain.taste.model.DesignRating
import dev.taiphuong.motif.domain.taste.usecase.RateDesign
import dev.taiphuong.motif.feature.detail.api.DetailNavKey
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.AddToCollection
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.CancelRemix
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.DiscardChanges
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.GoBack
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.KeepChanges
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.OpenAiModels
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.Remix
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.SelectPromptView
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.SelectSize
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.SetExpanded
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.SetIncludeScreenSizes
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.SetLook
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.SetLooksLocked
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.SetPanelLocked
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.SetRemixText
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.SetTemplateLocked
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.SetToken
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.SetTokenLocked
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.ShowVersion
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.Shuffle
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.StayWithChanges
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.TogglePhrase
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.ToggleSave
import dev.taiphuong.motif.feature.library.api.AddToCollectionNavKey
import dev.taiphuong.motif.feature.settings.api.AiModelsNavKey
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class DetailViewModel(
    private val designRepository: DesignRepository,
    private val templateRepository: TemplateRepository,
    private val shuffleDesign: ShuffleDesign,
    private val findOtherDesigns: FindOtherDesigns,
    private val rateDesign: RateDesign,
    private val remixDesign: RemixDesign,
    private val modelRepository: ModelRepository,
    key: DetailNavKey,
) : ViewModel() {
    private val _state = MutableStateFlow(DetailUiState())
    val state: StateFlow<DetailUiState> = _state.asStateFlow()
    private val _effects = Channel<DetailEffect>(Channel.BUFFERED)
    val effects: Flow<DetailEffect> = _effects.receiveAsFlow()

    private var tokenWording: Map<String, TokenWording> = emptyMap()
    private var styleNames: Set<String> = emptySet()
    private var observation: Job? = null
    private var write: Job? = null
    private var shuffle: Job? = null
    private var remix: Job? = null

    init {
        viewModelScope.launch {
            tokenWording = templateRepository.tokenWording()
            styleNames = templateRepository.presets().styles.map { it.name }.toSet()
            setHasModel(modelRepository.canArrange())
            observe(key.designId)
            modelRepository.models.collect { setHasModel(it.canArrange()) }
        }
    }

    fun onIntent(intent: DetailIntent) {
        if (state.value.remix.isWorking && !intent.worksDuringRemix) return
        when (intent) {
            is SelectSize -> _state.update { it.copy(size = intent.size) }

            is SetExpanded -> _state.update { it.copy(isExpanded = intent.expanded) }

            is TogglePhrase -> _state.update {
                it.copy(highlightedToken = intent.token.takeIf { token -> token != it.highlightedToken })
            }

            is SetIncludeScreenSizes -> _state.update {
                it.copy(includeScreenSizes = intent.include).withCompiledPrompt()
            }

            is SelectPromptView -> _state.update { it.copy(promptView = intent.view) }

            is SetToken -> _state.update { it.withToken(intent.name, intent.value) }

            is SetTokenLocked -> _state.update { it.withTokensLocked(setOf(intent.name), intent.isLocked) }

            is SetPanelLocked -> _state.update { it.withPanelLocked(intent.panel, intent.isLocked) }

            is SetTemplateLocked -> _state.update { it.copy(isTemplateLocked = intent.isLocked) }

            is SetLook -> _state.update { it.withLook(intent.look) }

            is SetLooksLocked -> _state.update { it.copy(areLooksLocked = intent.isLocked) }

            Shuffle -> shuffle()

            ToggleSave -> toggleSave()

            AddToCollection -> addToCollection()

            GoBack -> goBack()

            StayWithChanges -> askBefore(null)

            DiscardChanges -> discardChanges()

            KeepChanges -> keepChanges()

            is SetRemixText -> setRemixText(intent.text)

            is Remix -> remix(intent.wish)

            CancelRemix -> cancelRemix()

            is ShowVersion -> showVersion(intent.id)

            OpenAiModels -> send(DetailEffect.Navigate(AiModelsNavKey))
        }
    }

    private fun observe(id: DesignId) {
        observation?.cancel()
        observation = viewModelScope.launch {
            designRepository.observeVersions(id).distinctUntilChanged().collect { versions ->
                val design = versions.find { it.design.id == id }?.design
                if (design == null) {
                    send(DetailEffect.LeaveMissingDesign)
                } else {
                    val resolvedVersions = versions.map { it.resolved() }
                    _state.update { it.withMarksOf(design).copy(versions = resolvedVersions) }
                    if (state.value.design == null) open(design)
                }
            }
        }
    }

    private suspend fun DesignVersion.resolved(): DesignVersion {
        val manifest = templateRepository.manifestOf(design.recipe) ?: return this
        return copy(design = design.copy(recipe = design.recipe.resolved(manifest)))
    }

    private fun shuffle() {
        val shown = state.value
        val recipe = shown.recipe ?: return
        if (shuffle?.isActive == true) return
        val locks = ShuffleLocks(shown.lockedTokens, shown.isTemplateLocked, shown.areLooksLocked)
        shuffle = viewModelScope.launch {
            when (val result = shuffleDesign(recipe, locks)) {
                is ShuffleResult.Shuffled -> showShuffled(result)
                ShuffleResult.EverythingLocked -> showMessage(DetailMessage.EVERYTHING_LOCKED)
            }
        }
    }

    private suspend fun showShuffled(result: ShuffleResult.Shuffled) {
        val otherDesigns = findOtherDesigns(result.recipe)
        _state.update { it.withShuffled(result, otherDesigns) }
    }

    private fun toggleSave() = launchWrite { design, recipe ->
        when {
            state.value.isChanged -> saveAsNew(design.id, recipe)

            design.isSaved -> showMark(
                result = rateDesign(DesignRating.Unsave(design.id)),
                isSaved = false,
                message = DetailMessage.REMOVED_FROM_SAVED,
            )

            else -> showMark(
                result = rateDesign(DesignRating.Save(design.id)),
                isSaved = true,
                message = DetailMessage.SAVED,
            )
        }
    }

    private fun addToCollection() = launchWrite { design, recipe ->
        val shownDesign = if (state.value.isChanged) saveAsNew(design.id, recipe) else design.id
        if (shownDesign != null) send(DetailEffect.Navigate(AddToCollectionNavKey(shownDesign)))
    }

    private fun goBack() {
        viewModelScope.launch {
            write?.join()
            cancelRemix()
            if (state.value.isChanged) askBefore(AfterChanges.GoBack) else send(DetailEffect.GoBack)
        }
    }

    private fun showVersion(id: DesignId) {
        val runningWrite = write
        write = viewModelScope.launch {
            shuffle?.join()
            runningWrite?.join()
            when {
                state.value.design?.id == id || state.value.remix.isWorking -> Unit
                state.value.isChanged -> askBefore(AfterChanges.ShowVersion(id))
                else -> openVersion(id, recipeToLeave = state.value.recipe)
            }
        }
    }

    private suspend fun openVersion(id: DesignId, recipeToLeave: Recipe?) {
        val design = state.value.versions.find { it.design.id == id }?.design ?: return
        val manifest = templateRepository.manifestOf(design.recipe)
        val otherDesigns = findOtherDesigns(design.recipe)
        shuffle?.join()
        when {
            state.value.recipe == recipeToLeave -> {
                show(design, manifest, otherDesigns)
                observe(id)
            }

            !state.value.remix.isWorking -> askBefore(AfterChanges.ShowVersion(id))
        }
    }

    private fun askBefore(next: AfterChanges?) = _state.update { it.copy(asksBefore = next) }

    private fun discardChanges() {
        when (val next = state.value.asksBefore) {
            AfterChanges.GoBack -> send(DetailEffect.GoBack)

            is AfterChanges.ShowVersion -> launchWrite { _, recipe ->
                askBefore(null)
                openVersion(next.id, recipeToLeave = recipe)
            }

            null -> Unit
        }
    }

    private fun keepChanges() {
        val next = state.value.asksBefore ?: return
        launchWrite { design, recipe ->
            askBefore(null)
            when (val result = rateDesign(DesignRating.SaveCopy(design.id, recipe))) {
                is DesignWriteResult.Written -> goOnAfterCopy(next, Design(result.id, recipe, isSaved = true))
                DesignWriteResult.Failed -> showMessage(DetailMessage.COULD_NOT_SAVE)
            }
        }
    }

    private suspend fun goOnAfterCopy(next: AfterChanges, copy: Design) {
        when (next) {
            AfterChanges.GoBack -> {
                _state.update { it.copy(design = copy) }
                send(DetailEffect.GoBack)
            }

            is AfterChanges.ShowVersion -> {
                showMessage(DetailMessage.SAVED_AS_NEW)
                openVersion(next.id, recipeToLeave = copy.recipe)
            }
        }
    }

    private fun setHasModel(hasModel: Boolean) = updateRemix { it.copy(hasModel = hasModel) }

    private fun setRemixText(text: String) {
        val fittingText = if (text.length > LONGEST_WISH) text.cutTo(LONGEST_WISH) else text
        updateRemix { it.copy(text = fittingText, problem = null) }
    }

    private fun remix(wish: String) {
        if (state.value.recipe == null || wish.isBlank()) return
        updateRemix { it.copy(workingOn = wish.trim(), problem = null) }
        remix = viewModelScope.launch {
            shuffle?.join()
            write?.join()
            val shown = state.value
            val design = shown.design ?: return@launch
            val recipe = shown.recipe ?: return@launch
            val result = remixDesign(RemixRequest(design.id, recipe, shown.isChanged, wish, shown.lockedTokens))
            currentCoroutineContext().ensureActive()
            showResult(result)
        }
    }

    private fun cancelRemix() {
        remix?.cancel()
        updateRemix { it.copy(workingOn = null) }
    }

    private suspend fun showResult(result: RemixResult) {
        when (result) {
            is RemixResult.Remixed -> {
                open(result.design)
                updateRemix { RemixUiState(hasModel = it.hasModel) }
                observe(result.design.id)
            }

            RemixResult.EverythingLocked -> {
                updateRemix { it.copy(workingOn = null) }
                showMessage(DetailMessage.EVERYTHING_LOCKED)
            }

            RemixResult.NothingChanged -> showProblem(
                if (state.value.hasLockedToken) {
                    RemixProblem.NOTHING_CHANGED_WITH_LOCKS
                } else {
                    RemixProblem.NOTHING_CHANGED
                },
            )

            RemixResult.NotStored -> showProblem(RemixProblem.NOT_STORED)

            is RemixResult.Failed -> showProblem(result.reason.toProblem())
        }
    }

    private fun showProblem(problem: RemixProblem) = updateRemix { it.copy(workingOn = null, problem = problem) }

    private fun updateRemix(change: (RemixUiState) -> RemixUiState) =
        _state.update { it.copy(remix = change(it.remix)) }

    private fun launchWrite(block: suspend (Design, Recipe) -> Unit) {
        val design = state.value.design ?: return
        val recipe = state.value.recipe ?: return
        if (write?.isActive == true) return
        write = viewModelScope.launch { block(design, recipe) }
    }

    private fun showMark(result: DesignWriteResult, isSaved: Boolean, message: DetailMessage) {
        when (result) {
            is DesignWriteResult.Written -> {
                _state.update { it.withSavedMark(isSaved) }
                showMessage(message)
            }

            DesignWriteResult.Failed -> showMessage(DetailMessage.COULD_NOT_SAVE)
        }
    }

    private suspend fun saveAsNew(parent: DesignId, recipe: Recipe): DesignId? =
        when (val result = rateDesign(DesignRating.SaveCopy(parent, recipe))) {
            is DesignWriteResult.Written -> {
                openCopy(Design(result.id, recipe, isSaved = true))
                result.id
            }

            DesignWriteResult.Failed -> {
                showMessage(DetailMessage.COULD_NOT_SAVE)
                null
            }
        }

    private fun showMessage(message: DetailMessage) = send(DetailEffect.ShowMessage(message))

    private fun send(effect: DetailEffect) {
        _effects.trySend(effect)
    }

    private fun openCopy(copy: Design) {
        _state.update {
            it.copy(
                design = copy,
                swatches = it.manifest?.let(copy.recipe::colorsShownBy).orEmpty(),
                versions = emptyList(),
            )
        }
        showMessage(DetailMessage.SAVED_AS_NEW)
        observe(copy.id)
    }

    private suspend fun open(design: Design) {
        val manifest = templateRepository.manifestOf(design.recipe)
        val otherDesigns = findOtherDesigns(design.recipe)
        show(design, manifest, otherDesigns)
    }

    private fun show(design: Design, manifest: TemplateManifest?, otherDesigns: List<Recipe>) {
        _state.update {
            if (manifest == null) {
                DetailUiState(isLoading = false)
            } else {
                val recipe = design.recipe.resolved(manifest)
                it.copy(
                    design = design,
                    recipe = recipe,
                    manifest = manifest,
                    swatches = recipe.colorsShownBy(manifest),
                    highlightedToken = it.highlightedToken?.takeIf { token -> token in manifest.tokens },
                    otherDesigns = otherDesigns,
                    isLoading = false,
                ).withCompiledPrompt()
            }
        }
    }

    private fun DetailUiState.withToken(name: String, value: TokenValue): DetailUiState {
        if (recipe == null || manifest == null) return this
        if (name !in manifest.tokens || !sharedTokens.getValue(name).accepts(value)) return this
        return copy(recipe = recipe.copy(tokens = recipe.tokens + (name to value))).withCompiledPrompt()
    }

    private fun DetailUiState.withShuffled(
        result: ShuffleResult.Shuffled,
        otherDesigns: List<Recipe>,
    ): DetailUiState {
        if (design == null) return this
        return withDesign(result.recipe, result.manifest).copy(otherDesigns = otherDesigns)
    }

    private fun DetailUiState.withLook(look: BlockLook): DetailUiState {
        val blocks = recipe?.blocks ?: return this
        if (look.kind !in blocks.kinds) return this
        val newBlocks = blocks.copy(looks = blocks.looks + (look.kind to look))
        return withDesign(recipe.copy(blocks = newBlocks), newBlocks.toManifest(recipe.title))
    }

    private fun DetailUiState.withDesign(recipe: Recipe, manifest: TemplateManifest): DetailUiState = copy(
        recipe = recipe,
        manifest = manifest,
        highlightedToken = highlightedToken?.takeIf { it in manifest.tokens },
    ).withCompiledPrompt()

    private fun DetailUiState.withCompiledPrompt(): DetailUiState {
        if (recipe == null || manifest == null) return this
        return copy(
            prompt = compilePrompt(recipe, manifest, tokenWording, includeScreenSizes),
            vague = vaguePromptOf(recipe, manifest, tokenWording, styleNames),
        )
    }
}

private val DetailIntent.worksDuringRemix: Boolean
    get() = when (this) {
        is SelectSize, is SetExpanded, is TogglePhrase, is SetIncludeScreenSizes, is SelectPromptView, GoBack,
        CancelRemix,
        -> true

        else -> false
    }

private val DetailUiState.hasLockedToken: Boolean
    get() = manifest?.tokens.orEmpty().keys.any { it in lockedTokens }

private fun FailureReason.toProblem(): RemixProblem = when (this) {
    FailureReason.TIMED_OUT -> RemixProblem.TOO_SLOW
    FailureReason.OUT_OF_MEMORY -> RemixProblem.NO_MEMORY
    FailureReason.NO_SPACE -> RemixProblem.NO_SPACE
    FailureReason.ENGINE_HUNG -> RemixProblem.MODEL_HUNG
    FailureReason.MODEL_MISSING, FailureReason.INVALID_OUTPUT, FailureReason.UNKNOWN -> RemixProblem.OTHER
}
