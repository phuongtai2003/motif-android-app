package dev.taiphuong.motif.feature.feed.impl

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.ui.toCells
import dev.taiphuong.motif.domain.design.DesignRepository
import dev.taiphuong.motif.domain.design.TemplateRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
internal class FeedViewModel @Inject constructor(
    private val designRepository: DesignRepository,
    templateRepository: TemplateRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(FeedUiState())
    val state: StateFlow<FeedUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val templates = templateRepository.templates().associateBy { it.id }
            designRepository.observeDesigns().collect { designs ->
                _state.update { it.copy(cells = designs.toCells(templates), isLoading = false) }
            }
        }
    }

    fun onSavedChange(id: DesignId, isSaved: Boolean) {
        viewModelScope.launch {
            if (isSaved) designRepository.save(id) else designRepository.unsave(id)
        }
    }
}
