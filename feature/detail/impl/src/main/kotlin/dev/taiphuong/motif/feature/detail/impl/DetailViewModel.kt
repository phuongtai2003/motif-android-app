package dev.taiphuong.motif.feature.detail.impl

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.domain.design.Design
import dev.taiphuong.motif.domain.design.DesignRepository
import dev.taiphuong.motif.domain.design.DesignWriteResult
import dev.taiphuong.motif.domain.design.Recipe
import dev.taiphuong.motif.domain.design.ShuffleLocks
import dev.taiphuong.motif.domain.design.ShuffleResult
import dev.taiphuong.motif.domain.design.TemplateRepository
import dev.taiphuong.motif.domain.design.TokenValue
import dev.taiphuong.motif.domain.design.TokenWording
import dev.taiphuong.motif.domain.design.compilePrompt
import dev.taiphuong.motif.domain.design.resolved
import dev.taiphuong.motif.domain.design.sharedTokens
import dev.taiphuong.motif.domain.design.usecase.ShuffleDesign
import dev.taiphuong.motif.feature.detail.api.DetailNavKey
import dev.taiphuong.motif.feature.detail.impl.DetailAction.AddToCollection
import dev.taiphuong.motif.feature.detail.impl.DetailAction.CollectionsOpened
import dev.taiphuong.motif.feature.detail.impl.DetailAction.DismissMessage
import dev.taiphuong.motif.feature.detail.impl.DetailAction.SelectSize
import dev.taiphuong.motif.feature.detail.impl.DetailAction.SetExpanded
import dev.taiphuong.motif.feature.detail.impl.DetailAction.SetIncludeScreenSizes
import dev.taiphuong.motif.feature.detail.impl.DetailAction.SetPanelLocked
import dev.taiphuong.motif.feature.detail.impl.DetailAction.SetTemplateLocked
import dev.taiphuong.motif.feature.detail.impl.DetailAction.SetToken
import dev.taiphuong.motif.feature.detail.impl.DetailAction.SetTokenLocked
import dev.taiphuong.motif.feature.detail.impl.DetailAction.Shuffle
import dev.taiphuong.motif.feature.detail.impl.DetailAction.TogglePhrase
import dev.taiphuong.motif.feature.detail.impl.DetailAction.ToggleSave
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = DetailViewModel.Factory::class)
internal class DetailViewModel @AssistedInject constructor(
    private val designRepository: DesignRepository,
    private val templateRepository: TemplateRepository,
    private val shuffleDesign: ShuffleDesign,
    @Assisted key: DetailNavKey,
) : ViewModel() {
    private val _state = MutableStateFlow(DetailUiState())
    val state: StateFlow<DetailUiState> = _state.asStateFlow()

    private var tokenWording: Map<String, TokenWording> = emptyMap()
    private var observation: Job? = null
    private var write: Job? = null
    private var shuffle: Job? = null

    init {
        viewModelScope.launch {
            tokenWording = templateRepository.tokenWording()
            observe(key.designId)
        }
    }

    fun onAction(action: DetailAction) {
        when (action) {
            is SelectSize -> _state.update { it.copy(size = action.size) }

            is SetExpanded -> _state.update { it.copy(isExpanded = action.expanded) }

            is TogglePhrase -> _state.update {
                it.copy(highlightedToken = action.token.takeIf { token -> token != it.highlightedToken })
            }

            is SetIncludeScreenSizes -> _state.update {
                it.copy(includeScreenSizes = action.include).withCompiledPrompt()
            }

            is SetToken -> _state.update { it.withToken(action.name, action.value) }

            is SetTokenLocked -> _state.update { it.withTokensLocked(setOf(action.name), action.isLocked) }

            is SetPanelLocked -> _state.update { it.withPanelLocked(action.panel, action.isLocked) }

            is SetTemplateLocked -> _state.update { it.copy(isTemplateLocked = action.isLocked) }

            Shuffle -> shuffle()

            ToggleSave -> toggleSave()

            AddToCollection -> addToCollection()

            CollectionsOpened -> _state.update { it.copy(designForCollections = null) }

            DismissMessage -> _state.update { it.copy(message = null) }
        }
    }

    private fun observe(id: DesignId) {
        observation?.cancel()
        observation = viewModelScope.launch {
            designRepository.observeDesign(id).collect { design ->
                when {
                    design == null -> _state.update { DetailUiState(isLoading = false) }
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
        shuffle = viewModelScope.launch {
            val result = shuffleDesign(recipe, ShuffleLocks(shown.lockedTokens, shown.isTemplateLocked))
            _state.update { it.withShuffleResult(result) }
        }
    }

    private fun toggleSave() = launchWrite { design, recipe ->
        when {
            state.value.isChanged -> saveAsNew(design.id, recipe)

            design.isSaved -> showMark(
                result = designRepository.unsave(design.id),
                isSaved = false,
                message = DetailMessage.REMOVED_FROM_SAVED,
            )

            else -> showMark(
                result = designRepository.save(design.id),
                isSaved = true,
                message = DetailMessage.SAVED,
            )
        }
    }

    private fun addToCollection() = launchWrite { design, recipe ->
        val shownDesign = if (state.value.isChanged) saveAsNew(design.id, recipe) else design.id
        _state.update { it.copy(designForCollections = shownDesign) }
    }

    private fun launchWrite(block: suspend (Design, Recipe) -> Unit) {
        val design = state.value.design ?: return
        val recipe = state.value.recipe ?: return
        if (write?.isActive == true) return
        write = viewModelScope.launch { block(design, recipe) }
    }

    private fun showMark(result: DesignWriteResult, isSaved: Boolean, message: DetailMessage) = when (result) {
        is DesignWriteResult.Written -> _state.update { it.withSavedMark(isSaved).copy(message = message) }
        DesignWriteResult.Failed -> showCouldNotSave()
    }

    private suspend fun saveAsNew(parent: DesignId, recipe: Recipe): DesignId? =
        when (val result = designRepository.saveCopy(parent, recipe)) {
            is DesignWriteResult.Written -> {
                openCopy(Design(result.id, recipe, isSaved = true))
                result.id
            }

            DesignWriteResult.Failed -> {
                showCouldNotSave()
                null
            }
        }

    private fun showCouldNotSave() = _state.update { it.copy(message = DetailMessage.COULD_NOT_SAVE) }

    private fun openCopy(copy: Design) {
        _state.update {
            it.copy(design = copy, swatches = copy.recipe.distinctColors(), message = DetailMessage.SAVED_AS_NEW)
        }
        observe(copy.id)
    }

    private suspend fun open(design: Design) {
        val manifest = templateRepository.template(design.recipe.template)
        _state.update {
            if (manifest == null) {
                DetailUiState(isLoading = false)
            } else {
                val recipe = design.recipe.resolved(manifest)
                it.copy(
                    design = design,
                    recipe = recipe,
                    manifest = manifest,
                    swatches = recipe.distinctColors(),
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

    private fun DetailUiState.withShuffleResult(result: ShuffleResult): DetailUiState = when (result) {
        is ShuffleResult.Shuffled -> withShuffled(result)
        ShuffleResult.EverythingLocked -> copy(message = DetailMessage.EVERYTHING_LOCKED)
    }

    private fun DetailUiState.withShuffled(result: ShuffleResult.Shuffled): DetailUiState {
        if (design == null) return this
        return copy(
            recipe = result.recipe,
            manifest = result.manifest,
            highlightedToken = highlightedToken?.takeIf { it in result.manifest.tokens },
        ).withCompiledPrompt()
    }

    private fun DetailUiState.withCompiledPrompt(): DetailUiState {
        if (recipe == null || manifest == null) return this
        return copy(prompt = compilePrompt(recipe, manifest, tokenWording, includeScreenSizes))
    }

    @AssistedFactory
    interface Factory {
        fun create(key: DetailNavKey): DetailViewModel
    }
}
