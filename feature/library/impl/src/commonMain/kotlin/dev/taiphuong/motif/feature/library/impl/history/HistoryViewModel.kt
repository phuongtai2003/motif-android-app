package dev.taiphuong.motif.feature.library.impl.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.ui.toCells
import dev.taiphuong.motif.domain.design.repository.DesignRepository
import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import dev.taiphuong.motif.domain.taste.model.DesignRating
import dev.taiphuong.motif.domain.taste.usecase.RateDesign
import dev.taiphuong.motif.feature.library.api.AddToCollectionNavKey
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class HistoryViewModel(
    designRepository: DesignRepository,
    templateRepository: TemplateRepository,
    private val rateDesign: RateDesign,
) : ViewModel() {
    private val _state = MutableStateFlow(
        HistoryUiState(
            cells = designRepository.history()
                .map { designs -> designs.toCells(templateRepository) }
                .cachedIn(viewModelScope),
        ),
    )
    val state: StateFlow<HistoryUiState> = _state.asStateFlow()
    private val _effects = Channel<HistoryEffect>(Channel.BUFFERED)
    val effects: Flow<HistoryEffect> = _effects.receiveAsFlow()

    init {
        viewModelScope.launch {
            designRepository.observeHistoryIds().collect { ids -> _state.update { it.copy(ids = ids) } }
        }
    }

    fun onIntent(intent: HistoryIntent) {
        when (intent) {
            is HistoryIntent.OpenDesign -> send(HistoryEffect.ShowDetail(intent.id))
            is HistoryIntent.SetSaved -> setSaved(intent.id, intent.isSaved)
            is HistoryIntent.AddToCollection -> send(HistoryEffect.Navigate(AddToCollectionNavKey(intent.id)))
            is HistoryIntent.ShowView -> send(HistoryEffect.ShowView(intent.key))
        }
    }

    private fun send(effect: HistoryEffect) {
        _effects.trySend(effect)
    }

    private fun setSaved(id: DesignId, isSaved: Boolean) {
        viewModelScope.launch {
            rateDesign(if (isSaved) DesignRating.Save(id) else DesignRating.Unsave(id))
        }
    }
}
