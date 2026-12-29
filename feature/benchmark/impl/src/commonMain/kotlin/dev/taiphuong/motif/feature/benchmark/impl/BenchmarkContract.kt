package dev.taiphuong.motif.feature.benchmark.impl

import dev.taiphuong.motif.domain.generation.Backend
import dev.taiphuong.motif.domain.generation.BenchmarkRow
import dev.taiphuong.motif.domain.generation.BenchmarkSummary
import dev.taiphuong.motif.domain.generation.FailureReason
import dev.taiphuong.motif.domain.generation.ModelInfo
import dev.taiphuong.motif.domain.generation.ModelItem
import dev.taiphuong.motif.domain.generation.ModelState
import dev.taiphuong.motif.domain.generation.ReplyFormat
import dev.taiphuong.motif.domain.generation.SaveResult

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
    val rows: List<BenchmarkRow> = emptyList(),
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
}
