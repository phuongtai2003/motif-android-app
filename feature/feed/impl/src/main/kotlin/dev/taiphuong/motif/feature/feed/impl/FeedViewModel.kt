package dev.taiphuong.motif.feature.feed.impl

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.taiphuong.motif.domain.design.Design
import dev.taiphuong.motif.domain.design.DesignRepository
import dev.taiphuong.motif.domain.design.TemplateManifest
import dev.taiphuong.motif.domain.design.TemplateRepository
import dev.taiphuong.motif.domain.design.resolved
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
internal class FeedViewModel @Inject constructor(
    designRepository: DesignRepository,
    templateRepository: TemplateRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(FeedUiState())
    val state: StateFlow<FeedUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val templates = templateRepository.templates().associateBy { it.id }
            designRepository.observeDesigns().collect { designs ->
                _state.update { it.copy(cards = designs.toCards(templates), isLoading = false) }
            }
        }
    }

    private fun List<Design>.toCards(templates: Map<String, TemplateManifest>): List<FeedCard> =
        mapNotNull { design ->
            templates[design.recipe.template]?.let { template ->
                FeedCard(design.id, design.title, template.type, design.recipe.resolved(template))
            }
        }
}
