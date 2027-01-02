package dev.taiphuong.motif.feature.library.impl.saved

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.ui.DesignCell
import dev.taiphuong.motif.core.ui.toCells
import dev.taiphuong.motif.domain.design.repository.DesignRepository
import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import dev.taiphuong.motif.domain.taste.model.DesignRating
import dev.taiphuong.motif.domain.taste.usecase.RateDesign
import dev.taiphuong.motif.domain.widget.HomeScreen
import dev.taiphuong.motif.feature.library.api.AddToCollectionNavKey
import dev.taiphuong.motif.feature.widget.api.DesignOfTheDayNavKey
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class LibraryViewModel(
    private val designRepository: DesignRepository,
    templateRepository: TemplateRepository,
    private val rateDesign: RateDesign,
    homeScreen: HomeScreen,
) : ViewModel() {
    private val _state = MutableStateFlow(LibraryUiState(showsDesignOfTheDay = homeScreen.kinds.isNotEmpty()))
    val state: StateFlow<LibraryUiState> = _state.asStateFlow()
    private val _effects = Channel<LibraryEffect>(Channel.BUFFERED)
    val effects: Flow<LibraryEffect> = _effects.receiveAsFlow()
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

    fun onIntent(intent: LibraryIntent) {
        when (intent) {
            is LibraryIntent.OpenDesign -> send(LibraryEffect.ShowDetail(intent.id))
            is LibraryIntent.SetSaved -> setSaved(intent.id, intent.isSaved)
            is LibraryIntent.AddToCollection -> send(LibraryEffect.Navigate(AddToCollectionNavKey(intent.id)))
            is LibraryIntent.SelectTag -> _state.update { it.showing(savedCells, intent.tag) }
            is LibraryIntent.ShowView -> send(LibraryEffect.ShowView(intent.key))
            LibraryIntent.OpenDesignOfTheDay -> send(LibraryEffect.Navigate(DesignOfTheDayNavKey))
        }
    }

    private fun send(effect: LibraryEffect) {
        _effects.trySend(effect)
    }

    private fun setSaved(id: DesignId, isSaved: Boolean) {
        viewModelScope.launch {
            rateDesign(if (isSaved) DesignRating.Save(id) else DesignRating.Unsave(id))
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
