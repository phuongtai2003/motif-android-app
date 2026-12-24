package dev.taiphuong.motif.domain.generation.usecase

import dev.taiphuong.motif.domain.design.TemplateManifest
import dev.taiphuong.motif.domain.design.TemplateRepository
import dev.taiphuong.motif.domain.generation.BENCHMARK_BATCH_SIZE
import dev.taiphuong.motif.domain.generation.BenchmarkProgress
import dev.taiphuong.motif.domain.generation.BenchmarkReport
import dev.taiphuong.motif.domain.generation.BenchmarkRepository
import dev.taiphuong.motif.domain.generation.BenchmarkRow
import dev.taiphuong.motif.domain.generation.EngineLoadResult
import dev.taiphuong.motif.domain.generation.EngineSettings
import dev.taiphuong.motif.domain.generation.FailureReason
import dev.taiphuong.motif.domain.generation.GenerationResult
import dev.taiphuong.motif.domain.generation.ModelEngine
import dev.taiphuong.motif.domain.generation.ModelFile
import dev.taiphuong.motif.domain.generation.ModelRepository
import dev.taiphuong.motif.domain.generation.ReplyFormat
import dev.taiphuong.motif.domain.generation.benchmarkCases
import dev.taiphuong.motif.domain.generation.summarize
import javax.inject.Inject
import kotlin.time.TimeSource
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext

private const val BENCHMARK_TEMPLATE = "music_card_03"

class RunModelBenchmark(
    private val engine: ModelEngine,
    private val modelRepository: ModelRepository,
    private val generateRecipe: GenerateRecipe,
    private val generateRecipeBatch: GenerateRecipeBatch,
    private val repository: BenchmarkRepository,
    private val templateRepository: TemplateRepository,
    private val timeSource: TimeSource,
) {
    @Inject
    constructor(
        engine: ModelEngine,
        modelRepository: ModelRepository,
        generateRecipe: GenerateRecipe,
        generateRecipeBatch: GenerateRecipeBatch,
        repository: BenchmarkRepository,
        templateRepository: TemplateRepository,
    ) : this(
        engine,
        modelRepository,
        generateRecipe,
        generateRecipeBatch,
        repository,
        templateRepository,
        TimeSource.Monotonic,
    )

    operator fun invoke(settings: EngineSettings): Flow<BenchmarkProgress> = flow {
        val modelFile = modelRepository.pickedFile()
        if (modelFile == null) {
            emit(BenchmarkProgress.Failed(FailureReason.MODEL_MISSING, "No model is ready."))
            return@flow
        }
        val template = templateRepository.template(BENCHMARK_TEMPLATE)
        if (template == null) {
            emit(BenchmarkProgress.Failed(FailureReason.UNKNOWN, "The template $BENCHMARK_TEMPLATE is missing."))
            return@flow
        }
        emit(BenchmarkProgress.LoadingModel)
        try {
            runLoaded(settings, modelFile, template)
        } finally {
            withContext(NonCancellable) { engine.close() }
        }
    }

    private suspend fun FlowCollector<BenchmarkProgress>.runLoaded(
        settings: EngineSettings,
        modelFile: ModelFile,
        template: TemplateManifest,
    ) {
        val loadStart = timeSource.markNow()
        val loaded = when (val load = engine.load(modelFile.path, settings)) {
            is EngineLoadResult.Failed -> {
                emit(BenchmarkProgress.Failed(load.reason, load.detail))
                return
            }

            is EngineLoadResult.Loaded -> load
        }
        val loadMillis = loadStart.elapsedNow().inWholeMilliseconds
        emit(BenchmarkProgress.ModelLoaded(loadMillis, loaded.backend, loaded.gpuError))

        val rows = mutableListOf<BenchmarkRow>()
        val recentTitles = mutableListOf<String>()
        val requestsPerReply = if (settings.replyFormat == ReplyFormat.SHORT_BATCH) BENCHMARK_BATCH_SIZE else 1
        benchmarkCases.chunked(requestsPerReply).forEachIndexed { index, cases ->
            val requests = cases.map { it.copy(recentTitles = recentTitles.toList()) }
            val start = timeSource.markNow()
            val results = if (settings.replyFormat == ReplyFormat.SHORT_BATCH) {
                generateRecipeBatch(requests, template, seed = index + 1)
            } else {
                listOf(generateRecipe(requests.single(), listOf(template), seed = index + 1, settings.replyFormat))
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
            modelFile = modelFile,
            backend = loaded.backend,
            gpuError = loaded.gpuError,
            settings = settings,
            loadMillis = loadMillis,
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
