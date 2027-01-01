package dev.taiphuong.motif.feature.detail.impl.prompt

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.taiphuong.motif.domain.design.blocks.manifestOf
import dev.taiphuong.motif.domain.design.model.resolved
import dev.taiphuong.motif.domain.design.prompt.vaguePromptOf
import dev.taiphuong.motif.domain.design.repository.DesignRepository
import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import dev.taiphuong.motif.domain.design.rule.compilePrompt
import dev.taiphuong.motif.domain.design.usecase.FindOtherDesigns
import dev.taiphuong.motif.feature.detail.api.PromptNavKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class PromptViewModel(
    private val designRepository: DesignRepository,
    private val templateRepository: TemplateRepository,
    private val findOtherDesigns: FindOtherDesigns,
    private val key: PromptNavKey,
) : ViewModel() {
    private val _state = MutableStateFlow(PromptUiState())
    val state: StateFlow<PromptUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch { showPrompts() }
    }

    fun onIntent(intent: PromptIntent) {
        when (intent) {
            is PromptIntent.SetIncludeScreenSizes -> _state.update { it.copy(includeScreenSizes = intent.include) }
            is PromptIntent.SelectView -> _state.update { it.copy(view = intent.view) }
        }
    }

    private suspend fun showPrompts() {
        val recipe = designRepository.design(key.designId)?.recipe
        val manifest = recipe?.let { templateRepository.manifestOf(it) }
        if (recipe == null || manifest == null) {
            _state.update { it.copy(isLoading = false) }
            return
        }
        val design = recipe.resolved(manifest)
        val wording = templateRepository.tokenWording()
        val styles = templateRepository.presets().styles.map { it.name }.toSet()
        val vague = vaguePromptOf(design, manifest, wording, styles)
        val otherDesigns = findOtherDesigns(design)
        state.map { it.includeScreenSizes }.distinctUntilChanged().collect { includeScreenSizes ->
            val prompt = compilePrompt(design, manifest, wording, includeScreenSizes)
            _state.update {
                it.copy(
                    prompt = prompt,
                    vague = vague,
                    otherDesigns = otherDesigns,
                    recipe = design,
                    isLoading = false,
                )
            }
        }
    }
}
