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
import dev.taiphuong.motif.domain.design.repository.DesignWriteResult
import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import dev.taiphuong.motif.domain.design.rule.ShuffleLocks
import dev.taiphuong.motif.domain.design.rule.ShuffleResult
import dev.taiphuong.motif.domain.design.rule.compilePrompt
import dev.taiphuong.motif.domain.design.usecase.FindOtherDesigns
import dev.taiphuong.motif.domain.design.usecase.ShuffleDesign
import dev.taiphuong.motif.domain.taste.model.DesignRating
import dev.taiphuong.motif.domain.taste.usecase.RateDesign
import dev.taiphuong.motif.feature.detail.api.DetailNavKey
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.AddToCollection
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.DiscardChanges
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.GoBack
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.KeepChanges
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.SelectPromptView
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.SelectSize
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.SetExpanded
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.SetIncludeScreenSizes
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.SetLook
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.SetLooksLocked
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.SetPanelLocked
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.SetTemplateLocked
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.SetToken
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.SetTokenLocked
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.Shuffle
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.StayWithChanges
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.TogglePhrase
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.ToggleSave
import dev.taiphuong.motif.feature.library.api.AddToCollectionNavKey
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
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

    init {
        viewModelScope.launch {
            tokenWording = templateRepository.tokenWording()
            styleNames = templateRepository.presets().styles.map { it.name }.toSet()
            observe(key.designId)
        }
    }

    fun onIntent(intent: DetailIntent) {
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

            StayWithChanges -> askToKeepChanges(false)

            DiscardChanges -> send(DetailEffect.GoBack)

            KeepChanges -> keepChanges()
        }
    }

    private fun observe(id: DesignId) {
        observation?.cancel()
        observation = viewModelScope.launch {
            designRepository.observeDesign(id).distinctUntilChanged().collect { design ->
                when {
                    design == null -> send(DetailEffect.LeaveMissingDesign)
                    state.value.design == null -> open(design)
                    else -> _state.update { it.withMarksOf(design) }
                }
            }
        }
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
            if (state.value.isChanged) askToKeepChanges(true) else send(DetailEffect.GoBack)
        }
    }

    private fun askToKeepChanges(asks: Boolean) = _state.update { it.copy(asksToKeepChanges = asks) }

    private fun keepChanges() = launchWrite { design, recipe ->
        askToKeepChanges(false)
        when (val result = rateDesign(DesignRating.SaveCopy(design.id, recipe))) {
            is DesignWriteResult.Written -> {
                _state.update { it.copy(design = Design(result.id, recipe, isSaved = true)) }
                send(DetailEffect.GoBack)
            }

            DesignWriteResult.Failed -> showMessage(DetailMessage.COULD_NOT_SAVE)
        }
    }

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
        _state.update { it.copy(design = copy, swatches = it.manifest?.let(copy.recipe::colorsShownBy).orEmpty()) }
        showMessage(DetailMessage.SAVED_AS_NEW)
        observe(copy.id)
    }

    private suspend fun open(design: Design) {
        val manifest = templateRepository.manifestOf(design.recipe)
        val otherDesigns = findOtherDesigns(design.recipe)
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
