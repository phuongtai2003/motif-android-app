package dev.taiphuong.motif.feature.detail.impl

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.taiphuong.motif.domain.design.Design
import dev.taiphuong.motif.domain.design.DesignRepository
import dev.taiphuong.motif.domain.design.TemplateRepository
import dev.taiphuong.motif.domain.design.TokenValue
import dev.taiphuong.motif.domain.design.TokenWording
import dev.taiphuong.motif.domain.design.compilePrompt
import dev.taiphuong.motif.domain.design.resolved
import dev.taiphuong.motif.domain.design.sharedTokens
import dev.taiphuong.motif.feature.detail.api.DetailNavKey
import dev.taiphuong.motif.feature.detail.impl.DetailAction.SelectSize
import dev.taiphuong.motif.feature.detail.impl.DetailAction.SetExpanded
import dev.taiphuong.motif.feature.detail.impl.DetailAction.SetIncludeScreenSizes
import dev.taiphuong.motif.feature.detail.impl.DetailAction.SetToken
import dev.taiphuong.motif.feature.detail.impl.DetailAction.TogglePhrase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = DetailViewModel.Factory::class)
internal class DetailViewModel @AssistedInject constructor(
    designRepository: DesignRepository,
    private val templateRepository: TemplateRepository,
    @Assisted key: DetailNavKey,
) : ViewModel() {
    private val _state = MutableStateFlow(DetailUiState())
    val state: StateFlow<DetailUiState> = _state.asStateFlow()

    private var tokenWording: Map<String, TokenWording> = emptyMap()

    init {
        viewModelScope.launch {
            tokenWording = templateRepository.tokenWording()
            designRepository.observeDesign(key.designId).collect { design ->
                when {
                    design == null -> _state.update { DetailUiState(isLoading = false) }
                    state.value.design == null -> open(design)
                }
            }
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
        }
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

    private fun DetailUiState.withCompiledPrompt(): DetailUiState {
        if (recipe == null || manifest == null) return this
        return copy(prompt = compilePrompt(recipe, manifest, tokenWording, includeScreenSizes))
    }

    @AssistedFactory
    interface Factory {
        fun create(key: DetailNavKey): DetailViewModel
    }
}
