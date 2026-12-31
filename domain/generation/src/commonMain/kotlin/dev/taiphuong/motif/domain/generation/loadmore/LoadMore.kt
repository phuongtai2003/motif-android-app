package dev.taiphuong.motif.domain.generation.loadmore

import dev.taiphuong.motif.domain.design.model.ComponentType
import dev.taiphuong.motif.domain.generation.model.FillStep
import dev.taiphuong.motif.domain.generation.usecase.FillFeedPage
import dev.taiphuong.motif.domain.taste.rule.DESIGNS_IN_A_PAGE
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.job
import kotlinx.coroutines.launch

class LoadMore(private val fillFeedPage: FillFeedPage, private val scope: CoroutineScope) {
    constructor(fillFeedPage: FillFeedPage) : this(fillFeedPage, CoroutineScope(SupervisorJob() + Dispatchers.Default))

    private val lastPage = MutableStateFlow(Page(LoadMoreState.Ready, job = null))
    val state: StateFlow<LoadMoreState> =
        lastPage.map { it.state }.stateIn(scope, SharingStarted.Eagerly, LoadMoreState.Ready)

    fun start(type: ComponentType?) = startIf(type) { it !is LoadMoreState.Working }

    fun startByItself(type: ComponentType?) = startIf(type) { it.startsByItself }

    fun pause() = endPage { if (it is LoadMoreState.Working || it.startsByItself) LoadMoreState.Paused else it }

    fun stop() = endPage { if (it is LoadMoreState.Working) LoadMoreState.Ready else it }

    private fun startIf(type: ComponentType?, mayStart: (LoadMoreState) -> Boolean) {
        val job = scope.launch(start = CoroutineStart.LAZY) { fillPage(type) }
        val pageBefore = lastPage.getAndUpdate { page ->
            if (mayStart(page.state)) Page(LoadMoreState.Working(readyDesigns = 0), job) else page
        }
        if (mayStart(pageBefore.state)) job.start() else job.cancel()
    }

    private fun endPage(stateAfter: (LoadMoreState) -> LoadMoreState) {
        val pageBefore = lastPage.getAndUpdate { Page(stateAfter(it.state), job = null) }
        pageBefore.job?.cancel()
    }

    private suspend fun fillPage(type: ComponentType?) {
        val job = currentCoroutineContext().job
        fillFeedPage(type).collect { step ->
            lastPage.update { page -> if (page.job == job) page.copy(state = step.toState()) else page }
        }
    }
}

private data class Page(val state: LoadMoreState, val job: Job?)

private fun FillStep.toState(): LoadMoreState = when (this) {
    is FillStep.Stored ->
        if (ready == DESIGNS_IN_A_PAGE) LoadMoreState.Done(mixedBecause) else LoadMoreState.Working(ready)

    is FillStep.ModelFailed -> LoadMoreState.Failed(reason)

    FillStep.NotStored -> LoadMoreState.NotStored
}
