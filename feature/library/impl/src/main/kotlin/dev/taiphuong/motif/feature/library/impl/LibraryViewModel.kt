package dev.taiphuong.motif.feature.library.impl

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.ui.DesignCell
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
internal class LibraryViewModel @Inject constructor(
    private val designRepository: DesignRepository,
    templateRepository: TemplateRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(LibraryUiState())
    val state: StateFlow<LibraryUiState> = _state.asStateFlow()
    private var savedCells = emptyList<DesignCell>()

    init {
        viewModelScope.launch {
            val templates = templateRepository.templates().associateBy { it.id }
            designRepository.observeSavedDesigns().collect { designs ->
                savedCells = designs.toCells(templates)
                _state.update { it.showing(savedCells, it.selectedTag).copy(isLoading = false) }
            }
        }
    }

    fun onTagSelect(tag: String?) {
        _state.update { it.showing(savedCells, tag) }
    }

    fun onSavedChange(id: DesignId, isSaved: Boolean) {
        viewModelScope.launch {
            if (isSaved) designRepository.save(id) else designRepository.unsave(id)
        }
    }
}

private fun LibraryUiState.showing(savedCells: List<DesignCell>, tag: String?): LibraryUiState {
    val tags = savedCells.tagsByNumberOfDesigns()
    val selectedTag = tag.takeIf { it in tags }
    return copy(
        cells = savedCells.filter { selectedTag == null || selectedTag in it.recipe.tags },
        tags = tags,
        selectedTag = selectedTag,
    )
}

private fun List<DesignCell>.tagsByNumberOfDesigns(): List<String> {
    val numberOfDesigns = flatMap { it.recipe.tags.distinct() }.groupingBy { it }.eachCount()
    return numberOfDesigns.keys.sortedWith(compareByDescending<String> { numberOfDesigns[it] }.thenBy { it })
}
