package dev.taiphuong.motif.feature.feed.impl

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.ui.DesignCell
import dev.taiphuong.motif.core.ui.toCells
import dev.taiphuong.motif.domain.design.repository.DesignRepository
import dev.taiphuong.motif.domain.design.repository.DesignWriteResult
import dev.taiphuong.motif.domain.design.repository.FeedWriteResult
import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import dev.taiphuong.motif.domain.generation.model.FillStep
import dev.taiphuong.motif.domain.generation.repository.ModelRepository
import dev.taiphuong.motif.domain.generation.repository.ModelState
import dev.taiphuong.motif.domain.generation.usecase.FillFeedPage
import dev.taiphuong.motif.domain.taste.model.DesignRating
import dev.taiphuong.motif.domain.taste.repository.TasteSettingsRepository
import dev.taiphuong.motif.domain.taste.rule.DESIGNS_IN_A_PAGE
import dev.taiphuong.motif.domain.taste.usecase.AddQuickMix
import dev.taiphuong.motif.domain.taste.usecase.RateDesign
import dev.taiphuong.motif.domain.taste.usecase.StartFeedAgain
import dev.taiphuong.motif.feature.library.api.AddToCollectionNavKey
import dev.taiphuong.motif.feature.settings.api.SettingsNavKey
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import kotlinx.coroutines.plus
import kotlinx.coroutines.withContext

internal class FeedViewModel(
    private val designRepository: DesignRepository,
    private val templateRepository: TemplateRepository,
    private val tasteSettingsRepository: TasteSettingsRepository,
    private val modelRepository: ModelRepository,
    private val addQuickMix: AddQuickMix,
    private val fillFeedPage: FillFeedPage,
    private val startFeedAgain: StartFeedAgain,
    private val rateDesign: RateDesign,
) : ViewModel() {
    private var cellsJob: Job? = null
    private val _state = MutableStateFlow(FeedUiState(cells = newCellsOf(type = null)))
    val state: StateFlow<FeedUiState> = _state.asStateFlow()
    private val _effects = Channel<FeedEffect>(Channel.BUFFERED)
    val effects: Flow<FeedEffect> = _effects.receiveAsFlow()
    private var emptyCheck: Job? = null
    private var pageJob: Job? = null
    private val seenDesigns = mutableSetOf<DesignId>()

    init {
        viewModelScope.launch { showTypesWithTemplate() }
        viewModelScope.launch { followFirstDesignOfSelectedType() }
        viewModelScope.launch { followIdsOfSelectedType() }
        viewModelScope.launch { followFeedNumber() }
        viewModelScope.launch { followModels() }
        viewModelScope.launch { endPageWhenTastesChange() }
    }

    fun onIntent(intent: FeedIntent) {
        when (intent) {
            is FeedIntent.OpenDesign -> send(FeedEffect.ShowDetail(intent.id))
            is FeedIntent.SetSaved -> setSaved(intent.id, intent.isSaved)
            is FeedIntent.AddToCollection -> send(FeedEffect.Navigate(AddToCollectionNavKey(intent.id)))
            is FeedIntent.NotForMe -> hideDesign(intent.id)
            is FeedIntent.UndoNotForMe -> bringBack(intent.id)
            is FeedIntent.SelectType -> selectType(intent.type)
            FeedIntent.QuickMix -> quickMix()
            FeedIntent.LoadMore -> loadMore()
            FeedIntent.CancelLoadMore -> cancelLoadMore()
            FeedIntent.Shown, FeedIntent.StartAgain -> startAgainIfWanted()
            FeedIntent.Left -> markSeen()
            is FeedIntent.Seen -> seenDesigns += intent.id
            FeedIntent.OpenSettings -> send(FeedEffect.Navigate(SettingsNavKey))
        }
    }

    private fun send(effect: FeedEffect) {
        _effects.trySend(effect)
    }

    private fun selectType(type: ComponentType?) {
        if (type == state.value.selectedType) return
        val cells = newCellsOf(type)
        _state.update {
            it.copy(
                selectedType = type,
                cells = cells,
                firstDesign = null,
                firstHasNoCell = false,
                mix = it.mix.withoutLastResult(),
                loadMore = it.loadMore.withoutLastResult(),
            )
        }
        fillIfEmpty()
    }

    private fun loadMore() {
        val current = state.value
        if (current.loadMore is LoadMoreState.Working || current.mix == MixState.WORKING) return
        _state.update { it.copy(mix = MixState.READY, loadMore = LoadMoreState.Working(readyDesigns = 0)) }
        pageJob = viewModelScope.launch {
            fillFeedPage(current.selectedType).collect { step ->
                _state.update { it.copy(loadMore = step.toLoadMoreState()) }
            }
        }
    }

    private fun cancelLoadMore() {
        pageJob?.cancel()
        _state.update { it.copy(loadMore = LoadMoreState.Ready) }
    }

    private suspend fun endPageWhenTastesChange() {
        tasteSettingsRepository.observeWantsFreshFeed().distinctUntilChanged().collect { isWanted ->
            if (isWanted) cancelLoadMore()
        }
    }

    private fun quickMix() {
        val type = state.value.selectedType
        mixOneAtATime {
            val startsAgain = tasteSettingsRepository.wantsFreshFeed() && isEmpty(type = null)
            if (startsAgain) mixFreshFeed() else mixOneMorePage(type)
        }
    }

    private fun startAgainIfWanted() {
        viewModelScope.launch {
            state.first { it.mix != MixState.WORKING }
            if (tasteSettingsRepository.wantsFreshFeed()) mixOneAtATime { mixFreshFeed() }
        }
    }

    private fun mixOneAtATime(mix: suspend () -> MixState) {
        if (state.value.mix == MixState.WORKING) return
        emptyCheck?.cancel()
        _state.update { it.copy(mix = MixState.WORKING, loadMore = it.loadMore.withoutLastResult()) }
        viewModelScope.launch {
            val result = mix()
            _state.update { it.copy(mix = result) }
            fillIfEmpty()
        }
    }

    private suspend fun mixOneMorePage(type: ComponentType?): MixState = when (addQuickMix(type)) {
        FeedWriteResult.Written -> MixState.ADDED
        FeedWriteResult.Failed -> MixState.FAILED
    }

    private suspend fun mixFreshFeed(): MixState {
        cancelLoadMore()
        return when (startFeedAgain()) {
            FeedWriteResult.Written -> showFreshFeed()
            FeedWriteResult.Failed -> if (isEmpty(type = null)) MixState.FAILED else keepOldDesigns()
        }
    }

    private suspend fun showFreshFeed(): MixState {
        showNewFeed(designRepository.observeFeedNumber().filterNotNull().first())
        return MixState.ADDED
    }

    private suspend fun followFeedNumber() {
        designRepository.observeFeedNumber().filterNotNull().distinctUntilChanged().collect(::showNewFeed)
    }

    private fun showNewFeed(number: Long) {
        val shownNumber = state.value.feedNumber
        if (number == shownNumber) return
        if (shownNumber == null) {
            _state.update { it.copy(feedNumber = number) }
            return
        }
        emptyCheck?.cancel()
        val cells = newCellsOf(type = null)
        _state.update {
            val changesType = it.selectedType != null
            it.copy(
                selectedType = null,
                cells = cells,
                firstDesign = if (changesType) null else it.firstDesign,
                firstHasNoCell = !changesType && it.firstHasNoCell,
                mix = it.mix.withoutLastResult(),
                loadMore = it.loadMore.withoutLastResult(),
                feedNumber = number,
            )
        }
    }

    private fun markSeen() {
        if (seenDesigns.isEmpty()) return
        val ids = seenDesigns.toSet()
        seenDesigns.clear()
        viewModelScope.launch { withContext(NonCancellable) { designRepository.markSeen(ids) } }
    }

    private fun keepOldDesigns(): MixState {
        send(FeedEffect.ShowStartAgainFailure)
        return MixState.READY
    }

    private suspend fun isEmpty(type: ComponentType?): Boolean =
        designRepository.observeFirstOfFeed(type).first() == null

    private fun setSaved(id: DesignId, isSaved: Boolean) {
        viewModelScope.launch {
            rateDesign(if (isSaved) DesignRating.Save(id) else DesignRating.Unsave(id))
        }
    }

    private fun hideDesign(id: DesignId) {
        viewModelScope.launch {
            when (rateDesign(DesignRating.NotForMe(id))) {
                is DesignWriteResult.Written -> send(FeedEffect.OfferUndo(id, hasUndoFailed = false))
                DesignWriteResult.Failed -> send(FeedEffect.ShowHideFailure)
            }
        }
    }

    private fun bringBack(id: DesignId) {
        viewModelScope.launch {
            val result = rateDesign(DesignRating.UndoNotForMe(id))
            if (result is DesignWriteResult.Failed) send(FeedEffect.OfferUndo(id, hasUndoFailed = true))
        }
    }

    private fun newCellsOf(type: ComponentType?): Flow<PagingData<DesignCell>> {
        cellsJob?.cancel()
        val newJob = Job(viewModelScope.coroutineContext.job)
        cellsJob = newJob
        return designRepository.feed(type)
            .map { designs -> designs.toCells(templateRepository) }
            .cachedIn(viewModelScope + newJob)
    }

    private suspend fun followModels() {
        modelRepository.models.collect { models ->
            _state.update { it.copy(hasModel = models.any { model -> model.state == ModelState.Ready }) }
        }
    }

    private suspend fun showTypesWithTemplate() {
        val typesWithTemplate = templateRepository.templates().map { it.type }
        _state.update { it.copy(types = ComponentType.entries.filter { type -> type in typesWithTemplate }) }
    }

    private suspend fun followFirstDesignOfSelectedType() {
        state.map { it.selectedType }.distinctUntilChanged().collectLatest { type ->
            designRepository.observeFirstOfFeed(type).collect { firstDesign ->
                val firstHasNoCell = firstDesign != null && !hasCell(firstDesign)
                _state.update { it.copy(firstDesign = firstDesign, firstHasNoCell = firstHasNoCell) }
                if (firstDesign == null) fillIfEmpty()
            }
        }
    }

    private suspend fun followIdsOfSelectedType() {
        state.map { it.selectedType }.distinctUntilChanged().collectLatest { type ->
            designRepository.observeFeedIds(type).collect { ids -> _state.update { it.copy(ids = ids) } }
        }
    }

    private suspend fun hasCell(id: DesignId): Boolean {
        val template = designRepository.observeDesign(id).first()?.recipe?.template
        return templateRepository.templates().any { it.id == template }
    }

    private fun fillIfEmpty() {
        if (state.value.mix == MixState.WORKING || state.value.mix == MixState.FAILED) return
        emptyCheck?.cancel()
        emptyCheck = viewModelScope.launch {
            if (isEmpty(state.value.selectedType)) quickMix()
        }
    }

    private fun MixState.withoutLastResult(): MixState = if (this == MixState.WORKING) this else MixState.READY

    private fun LoadMoreState.withoutLastResult(): LoadMoreState =
        if (this is LoadMoreState.Working) this else LoadMoreState.Ready

    private fun FillStep.toLoadMoreState(): LoadMoreState = when (this) {
        is FillStep.Stored ->
            if (ready == DESIGNS_IN_A_PAGE) LoadMoreState.Done(mixedBecause) else LoadMoreState.Working(ready)

        is FillStep.ModelFailed -> LoadMoreState.Failed(reason)

        FillStep.NotStored -> LoadMoreState.NotStored
    }
}
