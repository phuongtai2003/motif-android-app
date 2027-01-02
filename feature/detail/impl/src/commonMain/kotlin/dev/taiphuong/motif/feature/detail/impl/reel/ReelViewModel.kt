package dev.taiphuong.motif.feature.detail.impl.reel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.model.DesignList
import dev.taiphuong.motif.domain.design.blocks.manifestOf
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.model.resolved
import dev.taiphuong.motif.domain.design.repository.DesignRepository
import dev.taiphuong.motif.domain.design.repository.DesignWriteResult
import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import dev.taiphuong.motif.domain.design.usecase.ObserveIdsOfList
import dev.taiphuong.motif.domain.taste.model.DesignRating
import dev.taiphuong.motif.domain.taste.usecase.RateDesign
import dev.taiphuong.motif.domain.widget.HomeScreen
import dev.taiphuong.motif.domain.widget.model.AddWidgetResult
import dev.taiphuong.motif.domain.widget.usecase.AddWidget
import dev.taiphuong.motif.feature.detail.api.DetailNavKey
import dev.taiphuong.motif.feature.detail.api.PromptNavKey
import dev.taiphuong.motif.feature.detail.api.ReelNavKey
import dev.taiphuong.motif.feature.widget.api.AddWidgetNavKey
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal class ReelViewModel(
    private val designRepository: DesignRepository,
    private val templateRepository: TemplateRepository,
    private val observeIdsOfList: ObserveIdsOfList,
    private val rateDesign: RateDesign,
    homeScreen: HomeScreen,
    private val addWidget: AddWidget,
    private val key: ReelNavKey,
) : ViewModel() {
    private val _state = MutableStateFlow(
        ReelUiState(
            feedWithLastPage = key.list as? DesignList.Feed,
            widgetKinds = homeScreen.kinds,
        ),
    )
    val state: StateFlow<ReelUiState> = _state.asStateFlow()
    private val _effects = Channel<ReelEffect>(Channel.BUFFERED)
    val effects: Flow<ReelEffect> = _effects.receiveAsFlow()

    private var openedDesign = key.designId
    private var openedDesignToRead: DesignId? = key.designId
    private var write: Job? = null
    private var widgetAddition: Job? = null
    private val seenDesigns = mutableSetOf(key.designId)

    init {
        viewModelScope.launch { followList() }
        viewModelScope.launch { followDesignsAroundShown() }
    }

    fun onIntent(intent: ReelIntent) {
        when (intent) {
            is ReelIntent.Open -> open(intent.id)
            is ReelIntent.Show -> if (intent.from == null || intent.from == state.value.keptId) show(intent.page)
            ReelIntent.ToggleSave -> toggleSave()
            ReelIntent.ShowPrompt -> withShownDesign { send(ReelEffect.Navigate(PromptNavKey(it.id))) }
            ReelIntent.Customize -> withShownDesign { send(ReelEffect.Navigate(DetailNavKey(it.id))) }
            ReelIntent.AddToHomeScreen -> addToHomeScreen()
            ReelIntent.Left -> markSeen()
            ReelIntent.GoBack -> send(ReelEffect.GoBack)
        }
    }

    private suspend fun followList() {
        observeIdsOfList(key.list).collect { ids ->
            val wasOnLastPage = state.value.isOnLastPage
            val designForLastPage = if (wasOnLastPage) readFirstNewDesign(ids) else emptyMap()
            _state.update {
                val isFirstList = it.ids.isEmpty()
                val withNewIds = it.withNewIds(ids).copy(designs = it.designs + designForLastPage)
                if (isFirstList) withNewIds.showing(openedDesign) else withNewIds
            }
            if (wasOnLastPage) keepNewPlace()
        }
    }

    private fun keepNewPlace() {
        val id = state.value.shownId ?: return
        seenDesigns += id
        send(ReelEffect.KeepPlace(id))
    }

    private suspend fun readFirstNewDesign(ids: List<DesignId>): Map<DesignId, ReelDesign?> {
        val id = ids.firstOrNull { it !in state.value.ids } ?: return emptyMap()
        return mapOf(id to designRepository.observeDesign(id).first()?.toReelDesign())
    }

    private suspend fun followDesignsAroundShown() {
        state.map { it.idsAroundShown() }.distinctUntilChanged().collectLatest { ids ->
            combine(ids.map(designRepository::observeDesign)) { designs -> ids.zip(designs).toMap() }
                .distinctUntilChanged()
                .collect(::showDesigns)
        }
    }

    private suspend fun showDesigns(designs: Map<DesignId, Design?>) {
        val isOnlyDesignGone = state.value.ids.size == 1 && designs.values.single() == null
        val isOpenedDesignGone = openedDesignToRead in designs && designs[openedDesignToRead] == null
        if (isOnlyDesignGone || isOpenedDesignGone) return send(ReelEffect.LeaveMissingDesign)
        if (openedDesignToRead in designs) openedDesignToRead = null
        val reelDesigns = designs.mapValues { (_, design) -> design?.toReelDesign() }
        _state.update { it.copy(designs = reelDesigns) }
    }

    private suspend fun Design.toReelDesign(): ReelDesign? =
        templateRepository.manifestOf(recipe)?.let { ReelDesign(copy(recipe = recipe.resolved(it)), it) }

    private fun open(id: DesignId) {
        if (id == state.value.shownId) return
        openedDesign = id
        if (id !in state.value.designs) openedDesignToRead = id
        _state.update {
            when {
                it.ids.isEmpty() -> it
                key.list == DesignList.OnlyThisOne -> it.copy(ids = listOf(id), shown = 0)
                else -> it.showing(id)
            }
        }
    }

    private fun show(page: Int) {
        val before = state.value
        if (page !in 0 until before.pageCount) return
        val id = before.ids.getOrNull(page)
        if (id != null) seenDesigns += id
        if (page == before.shown) return
        _state.update { it.copy(shown = page) }
        state.value.keptId?.let { send(ReelEffect.KeepPlace(it, isOnLastPage = id == null)) }
    }

    private fun toggleSave() = withShownDesign { design ->
        val rating = if (design.isSaved) DesignRating.Unsave(design.id) else DesignRating.Save(design.id)
        if (write?.isActive == true) return@withShownDesign
        write = viewModelScope.launch {
            if (rateDesign(rating) is DesignWriteResult.Failed) send(ReelEffect.ShowSaveFailure)
        }
    }

    private fun addToHomeScreen() = withShownDesign { design ->
        if (widgetAddition?.isActive == true) return@withShownDesign
        widgetAddition = viewModelScope.launch {
            when (addWidget(design.recipe)) {
                AddWidgetResult.ASKED -> Unit

                AddWidgetResult.BY_HAND, AddWidgetResult.NEEDS_DAY, AddWidgetResult.NEEDS_CITY ->
                    send(ReelEffect.Navigate(AddWidgetNavKey(design.id)))

                AddWidgetResult.FAILED -> send(ReelEffect.ShowAddWidgetFailure)
            }
        }
    }

    private fun markSeen() {
        if (key.list !is DesignList.Feed || seenDesigns.isEmpty()) return
        val ids = seenDesigns.toSet()
        seenDesigns.clear()
        viewModelScope.launch { withContext(NonCancellable) { designRepository.markSeen(ids) } }
    }

    private fun withShownDesign(action: (Design) -> Unit) {
        state.value.shownDesign?.let { action(it.design) }
    }

    private fun send(effect: ReelEffect) {
        _effects.trySend(effect)
    }
}
