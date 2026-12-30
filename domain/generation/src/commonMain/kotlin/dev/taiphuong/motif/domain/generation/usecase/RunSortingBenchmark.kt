package dev.taiphuong.motif.domain.generation.usecase

import dev.taiphuong.motif.domain.generation.engine.EngineSettings
import dev.taiphuong.motif.domain.generation.engine.ModelSession
import dev.taiphuong.motif.domain.generation.engine.SessionLoadResult
import dev.taiphuong.motif.domain.generation.model.BenchmarkProgress
import dev.taiphuong.motif.domain.generation.model.SortingRow
import dev.taiphuong.motif.domain.generation.model.sortingCases
import kotlin.time.TimeSource
import kotlin.time.measureTimedValue
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.flow

class RunSortingBenchmark(
    private val session: ModelSession,
    private val readDesignRequest: ReadDesignRequest,
    private val timeSource: TimeSource,
) {
    constructor(session: ModelSession, readDesignRequest: ReadDesignRequest) : this(
        session,
        readDesignRequest,
        TimeSource.Monotonic,
    )

    operator fun invoke(): Flow<BenchmarkProgress> = flow {
        emit(BenchmarkProgress.LoadingModel)
        val (load, loadTime) = timeSource.measureTimedValue { session.load(EngineSettings()) }
        when (load) {
            is SessionLoadResult.Failed -> emit(BenchmarkProgress.Failed(load.reason, load.detail))

            is SessionLoadResult.Loaded -> {
                val loadMillis = loadTime.inWholeMilliseconds
                emit(BenchmarkProgress.ModelLoaded(loadMillis, load.backend, load.gpuError, load.wasAlreadyLoaded))
                sortRequests()
            }
        }
    }

    private suspend fun FlowCollector<BenchmarkProgress>.sortRequests() {
        sortingCases.forEachIndexed { index, case ->
            val (result, time) = timeSource.measureTimedValue { readDesignRequest(case.text) }
            emit(BenchmarkProgress.RequestSorted(SortingRow(index + 1, case, result, time.inWholeMilliseconds)))
        }
        emit(BenchmarkProgress.SortingFinished)
    }
}
