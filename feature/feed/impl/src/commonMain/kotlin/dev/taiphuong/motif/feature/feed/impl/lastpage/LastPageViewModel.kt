package dev.taiphuong.motif.feature.feed.impl.lastpage

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.model.DesignList
import dev.taiphuong.motif.domain.design.repository.FeedWriteResult
import dev.taiphuong.motif.domain.generation.loadmore.LoadMore
import dev.taiphuong.motif.domain.generation.repository.ModelRepository
import dev.taiphuong.motif.domain.generation.repository.ModelState
import dev.taiphuong.motif.domain.generation.repository.canArrange
import dev.taiphuong.motif.domain.taste.usecase.AddQuickMix
import dev.taiphuong.motif.feature.feed.impl.MixState
import dev.taiphuong.motif.feature.feed.impl.after
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal class LastPageViewModel(
    private val loadMore: LoadMore,
    private val addQuickMix: AddQuickMix,
    private val modelRepository: ModelRepository,
    private val list: DesignList.Feed,
) : ViewModel() {
    private val _state = MutableStateFlow(LastPageUiState())
    val state: StateFlow<LastPageUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch { followModels() }
        viewModelScope.launch { followLoadMore() }
    }

    fun onIntent(intent: LastPageIntent) {
        when (intent) {
            is LastPageIntent.NearEnd -> startNextPage(intent.lastDesign)
            LastPageIntent.LoadMore -> startTappedPage()
            LastPageIntent.CancelLoadMore -> loadMore.pause()
            LastPageIntent.QuickMix -> quickMix()
        }
    }

    private suspend fun followModels() {
        modelRepository.models.collect { models ->
            val hasModel = models.any { it.state == ModelState.Ready }
            _state.update { it.copy(hasModel = hasModel, canArrange = models.canArrange()) }
        }
    }

    private suspend fun followLoadMore() {
        loadMore.state.collect { loadMore ->
            _state.update { it.copy(loadMore = loadMore, mix = it.mix.after(loadMore)) }
        }
    }

    private fun startNextPage(lastDesign: DesignId) {
        if (!state.value.startsNextPageByItself) return
        viewModelScope.launch { loadMore.startByItself(list.type, lastDesign) }
    }

    private fun startTappedPage() {
        if (state.value.mix == MixState.WORKING) return
        _state.update { it.copy(mix = MixState.READY) }
        loadMore.start(list.type)
    }

    private fun quickMix() {
        if (state.value.mix == MixState.WORKING) return
        _state.update { it.copy(mix = MixState.WORKING) }
        viewModelScope.launch {
            val result = withContext(NonCancellable) { addQuickMix(list.type) }
            if (result == FeedWriteResult.Failed) loadMore.pause()
            _state.update { it.copy(mix = if (result == FeedWriteResult.Failed) MixState.FAILED else MixState.ADDED) }
        }
    }
}
