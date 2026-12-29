package dev.taiphuong.motif.domain.generation.usecase

import dev.taiphuong.motif.domain.design.model.TemplateManifest
import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import dev.taiphuong.motif.domain.generation.engine.EngineSettings
import dev.taiphuong.motif.domain.generation.engine.FailureReason
import dev.taiphuong.motif.domain.generation.engine.ModelSession
import dev.taiphuong.motif.domain.generation.engine.ReplyFormat
import dev.taiphuong.motif.domain.generation.engine.SessionLoadResult
import dev.taiphuong.motif.domain.generation.model.BENCHMARK_BATCH_SIZE
import dev.taiphuong.motif.domain.generation.model.BenchmarkProgress
import dev.taiphuong.motif.domain.generation.model.BenchmarkReport
import dev.taiphuong.motif.domain.generation.model.BenchmarkRow
import dev.taiphuong.motif.domain.generation.model.GenerationResult
import dev.taiphuong.motif.domain.generation.model.benchmarkCases
import dev.taiphuong.motif.domain.generation.model.summarize
import dev.taiphuong.motif.domain.generation.repository.BenchmarkRepository
import kotlin.time.TimeSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.flow

private const val BENCHMARK_TEMPLATE = "music_card_03"

class RunModelBenchmark(
    private val session: ModelSession,
    private val generateRecipe: GenerateRecipe,
    private val generateRecipeBatch: GenerateRecipeBatch,
    private val repository: BenchmarkRepository,
    private val templateRepository: TemplateRepository,
    private val timeSource: TimeSource,
) {
    constructor(
        session: ModelSession,
        generateRecipe: GenerateRecipe,
        generateRecipeBatch: GenerateRecipeBatch,
        repository: BenchmarkRepository,
        templateRepository: TemplateRepository,
    ) : this(
        session,
        generateRecipe,
        generateRecipeBatch,
        repository,
        templateRepository,
        TimeSource.Monotonic,
    )

    operator fun invoke(settings: EngineSettings): Flow<BenchmarkProgress> = flow {
        val template = templateRepository.template(BENCHMARK_TEMPLATE)
        if (template == null) {
            emit(BenchmarkProgress.Failed(FailureReason.UNKNOWN, "The template $BENCHMARK_TEMPLATE is missing."))
            return@flow
        }
        emit(BenchmarkProgress.LoadingModel)
        loadAndRunCases(settings, template)
    }

    private suspend fun FlowCollector<BenchmarkProgress>.loadAndRunCases(
        settings: EngineSettings,
        template: TemplateManifest,
    ) {
        val loadStart = timeSource.markNow()
        val loaded = when (val load = session.load(settings)) {
            is SessionLoadResult.Failed -> {
                emit(BenchmarkProgress.Failed(load.reason, load.detail))
                return
            }

            is SessionLoadResult.Loaded -> load
        }
        val loadMillis = loadStart.elapsedNow().inWholeMilliseconds
        emit(BenchmarkProgress.ModelLoaded(loadMillis, loaded.backend, loaded.gpuError, loaded.wasAlreadyLoaded))

        val rows = mutableListOf<BenchmarkRow>()
        val recentTitles = mutableListOf<String>()
        val requestsPerReply = if (settings.replyFormat == ReplyFormat.SHORT_BATCH) BENCHMARK_BATCH_SIZE else 1
        benchmarkCases.chunked(requestsPerReply).forEachIndexed { index, cases ->
            val requests = cases.map { it.copy(recentTitles = recentTitles.toList()) }
            val start = timeSource.markNow()
            val results = if (settings.replyFormat == ReplyFormat.SHORT_BATCH) {
                generateRecipeBatch(requests, template, seed = index + 1, settings)
            } else {
                listOf(generateRecipe(requests.single(), listOf(template), seed = index + 1, settings))
            }
            val millisPerRecipe = start.elapsedNow().inWholeMilliseconds / results.size
            results.forEach { result ->
                if (result is GenerationResult.Success) recentTitles += result.recipe.title
                val row = result.toRow(rows.size + 1, millisPerRecipe)
                rows += row
                emit(BenchmarkProgress.RowFinished(row))
            }
        }

        val report = BenchmarkReport(
            modelFile = loaded.modelFile,
            backend = loaded.backend,
            gpuError = loaded.gpuError,
            settings = settings,
            loadMillis = loadMillis,
            wasModelAlreadyLoaded = loaded.wasAlreadyLoaded,
            rows = rows,
            summary = summarize(rows),
        )
        emit(BenchmarkProgress.Finished(report, repository.save(report)))
    }

    private fun GenerationResult.toRow(number: Int, millis: Long) = BenchmarkRow(
        number = number,
        millis = millis,
        valid = this is GenerationResult.Success,
        usedRetry = usedRetry,
        repairs = (this as? GenerationResult.Success)?.repairs?.size ?: 0,
        error = (this as? GenerationResult.Failure)?.detail,
        reply = lastReply,
        stats = lastStats,
    )
}
