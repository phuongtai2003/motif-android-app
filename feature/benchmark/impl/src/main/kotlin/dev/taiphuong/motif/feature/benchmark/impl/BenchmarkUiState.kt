package dev.taiphuong.motif.feature.benchmark.impl

import dev.taiphuong.motif.domain.generation.Backend
import dev.taiphuong.motif.domain.generation.BenchmarkRow
import dev.taiphuong.motif.domain.generation.BenchmarkSummary
import dev.taiphuong.motif.domain.generation.FailureReason
import dev.taiphuong.motif.domain.generation.ModelFileStatus
import dev.taiphuong.motif.domain.generation.ReplyFormat
import dev.taiphuong.motif.domain.generation.SaveResult

internal enum class RunPhase { IDLE, LOADING_MODEL, RUNNING, FINISHED, CANCELLED, FAILED }

internal data class BenchmarkUiState(
    val modelFile: ModelFileStatus? = null,
    val multiTokenPrediction: Boolean = false,
    val replyFormat: ReplyFormat = ReplyFormat.SHORT,
    val phase: RunPhase = RunPhase.IDLE,
    val loadMillis: Long? = null,
    val backend: Backend? = null,
    val gpuError: String? = null,
    val rows: List<BenchmarkRow> = emptyList(),
    val summary: BenchmarkSummary? = null,
    val save: SaveResult? = null,
    val failureReason: FailureReason? = null,
    val failureDetail: String? = null,
) {
    val isRunning: Boolean get() = phase == RunPhase.LOADING_MODEL || phase == RunPhase.RUNNING
    val canRun: Boolean get() = modelFile is ModelFileStatus.Found && !isRunning
}
