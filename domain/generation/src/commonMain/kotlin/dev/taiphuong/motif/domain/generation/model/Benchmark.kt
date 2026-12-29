package dev.taiphuong.motif.domain.generation.model

import dev.taiphuong.motif.domain.generation.engine.Backend
import dev.taiphuong.motif.domain.generation.engine.EngineSettings
import dev.taiphuong.motif.domain.generation.engine.FailureReason
import dev.taiphuong.motif.domain.generation.engine.ReplyStats
import dev.taiphuong.motif.domain.generation.repository.SaveResult

const val GATE_MIN_VALID = 8
const val GATE_MAX_MILLIS = 15_000L

data class BenchmarkRow(
    val number: Int,
    val millis: Long,
    val valid: Boolean,
    val usedRetry: Boolean,
    val repairs: Int,
    val error: String?,
    val reply: String,
    val stats: ReplyStats?,
)

data class BenchmarkSummary(
    val validCount: Int,
    val retryCount: Int,
    val slowestMillis: Long,
    val medianMillis: Long,
    val passed: Boolean,
)

data class BenchmarkReport(
    val modelFile: ModelFile,
    val backend: Backend,
    val gpuError: String?,
    val settings: EngineSettings,
    val loadMillis: Long,
    val wasModelAlreadyLoaded: Boolean,
    val rows: List<BenchmarkRow>,
    val summary: BenchmarkSummary,
)

fun summarize(rows: List<BenchmarkRow>): BenchmarkSummary {
    require(rows.isNotEmpty()) { "A summary needs at least one row." }
    val sorted = rows.map { it.millis }.sorted()
    val middle = sorted.size / 2
    val median = if (sorted.size % 2 == 0) (sorted[middle - 1] + sorted[middle]) / 2 else sorted[middle]
    val validCount = rows.count { it.valid }
    return BenchmarkSummary(
        validCount = validCount,
        retryCount = rows.count { it.usedRetry },
        slowestMillis = sorted.last(),
        medianMillis = median,
        passed = validCount >= GATE_MIN_VALID && rows.all { it.millis < GATE_MAX_MILLIS },
    )
}

sealed interface BenchmarkProgress {
    data object LoadingModel : BenchmarkProgress

    data class ModelLoaded(
        val loadMillis: Long,
        val backend: Backend,
        val gpuError: String?,
        val wasAlreadyLoaded: Boolean,
    ) : BenchmarkProgress

    data class RowFinished(val row: BenchmarkRow) : BenchmarkProgress

    data class Finished(val report: BenchmarkReport, val save: SaveResult) : BenchmarkProgress

    data class Failed(val reason: FailureReason, val detail: String) : BenchmarkProgress
}
