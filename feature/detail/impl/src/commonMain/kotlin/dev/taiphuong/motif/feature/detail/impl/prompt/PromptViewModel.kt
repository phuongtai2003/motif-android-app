package dev.taiphuong.motif.feature.detail.impl.prompt

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.taiphuong.motif.domain.design.blocks.manifestOf
import dev.taiphuong.motif.domain.design.model.CompiledPrompt
import dev.taiphuong.motif.domain.design.model.resolved
import dev.taiphuong.motif.domain.design.repository.DesignRepository
import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import dev.taiphuong.motif.domain.design.rule.compilePrompt
import dev.taiphuong.motif.feature.detail.api.PromptNavKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class PromptViewModel(
    private val designRepository: DesignRepository,
    private val templateRepository: TemplateRepository,
    private val key: PromptNavKey,
) : ViewModel() {
    private val _state = MutableStateFlow(PromptUiState())
    val state: StateFlow<PromptUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            state.map { it.includeScreenSizes }.distinctUntilChanged().collectLatest { includeScreenSizes ->
                val prompt = promptOfDesign(includeScreenSizes)
                _state.update { it.copy(prompt = prompt, isLoading = false) }
            }
        }
    }

    fun onIntent(intent: PromptIntent) {
        when (intent) {
            is PromptIntent.SetIncludeScreenSizes -> _state.update { it.copy(includeScreenSizes = intent.include) }
        }
    }

    private suspend fun promptOfDesign(includeScreenSizes: Boolean): CompiledPrompt? {
        val recipe = designRepository.design(key.designId)?.recipe ?: return null
        val manifest = templateRepository.manifestOf(recipe) ?: return null
        return compilePrompt(recipe.resolved(manifest), manifest, templateRepository.tokenWording(), includeScreenSizes)
    }
}
