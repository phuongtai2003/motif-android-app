package dev.taiphuong.motif.feature.benchmark.impl

import dev.taiphuong.motif.domain.generation.engine.Backend
import dev.taiphuong.motif.domain.generation.engine.FailureReason
import dev.taiphuong.motif.domain.generation.engine.ReplyFormat
import dev.taiphuong.motif.domain.generation.model.BENCHMARK_CASE_COUNT
import dev.taiphuong.motif.domain.generation.model.BenchmarkRow
import dev.taiphuong.motif.domain.generation.model.BenchmarkSummary
import dev.taiphuong.motif.domain.generation.model.ModelId
import dev.taiphuong.motif.domain.generation.model.ModelInfo
import dev.taiphuong.motif.domain.generation.model.SortingRow
import dev.taiphuong.motif.domain.generation.repository.ModelItem
import dev.taiphuong.motif.domain.generation.repository.ModelState
import dev.taiphuong.motif.domain.generation.repository.SaveResult

internal enum class RunPhase { IDLE, LOADING_MODEL, RUNNING, FINISHED, CANCELLED, FAILED }

internal data class BenchmarkUiState(
    val models: List<ModelItem> = emptyList(),
    val multiTokenPrediction: Boolean = false,
    val replyFormat: ReplyFormat = ReplyFormat.SHORT,
    val phase: RunPhase = RunPhase.IDLE,
    val loadMillis: Long? = null,
    val wasModelAlreadyLoaded: Boolean = false,
    val backend: Backend? = null,
    val gpuError: String? = null,
    val requestCount: Int = BENCHMARK_CASE_COUNT,
    val rows: List<BenchmarkRow> = emptyList(),
    val sortingRows: List<SortingRow> = emptyList(),
    val summary: BenchmarkSummary? = null,
    val save: SaveResult? = null,
    val failureReason: FailureReason? = null,
    val failureDetail: String? = null,
) {
    val pickedModel: ModelInfo? get() = models.find { it.isPicked }?.info
    val readyModels: List<ModelInfo> get() = models.filter { it.state == ModelState.Ready }.map { it.info }
    val isModelMissing: Boolean get() = models.isNotEmpty() && pickedModel == null
    val isRunning: Boolean get() = phase == RunPhase.LOADING_MODEL || phase == RunPhase.RUNNING
    val canRun: Boolean get() = pickedModel != null && !isRunning
    val answeredCount: Int get() = rows.size + sortingRows.size
}

internal sealed interface BenchmarkIntent {
    data object RefreshModels : BenchmarkIntent

    data class PickModel(val id: ModelId) : BenchmarkIntent

    data class SetMultiTokenPrediction(val on: Boolean) : BenchmarkIntent

    data class SetReplyFormat(val format: ReplyFormat) : BenchmarkIntent

    data object Run : BenchmarkIntent

    data object SortRequests : BenchmarkIntent

    data object Cancel : BenchmarkIntent

    data object GoBack : BenchmarkIntent
}

internal sealed interface BenchmarkEffect {
    data object GoBack : BenchmarkEffect
}
