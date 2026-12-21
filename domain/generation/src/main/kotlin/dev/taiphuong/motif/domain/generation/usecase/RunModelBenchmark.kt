package dev.taiphuong.motif.domain.generation.usecase

import dev.taiphuong.motif.domain.generation.BenchmarkProgress
import dev.taiphuong.motif.domain.generation.BenchmarkReport
import dev.taiphuong.motif.domain.generation.BenchmarkRepository
import dev.taiphuong.motif.domain.generation.BenchmarkRow
import dev.taiphuong.motif.domain.generation.EngineLoadResult
import dev.taiphuong.motif.domain.generation.EngineSettings
import dev.taiphuong.motif.domain.generation.FailureReason
import dev.taiphuong.motif.domain.generation.GenerationResult
import dev.taiphuong.motif.domain.generation.ModelEngine
import dev.taiphuong.motif.domain.generation.ModelFileStatus
import dev.taiphuong.motif.domain.generation.benchmarkCases
import dev.taiphuong.motif.domain.generation.musicCard03
import dev.taiphuong.motif.domain.generation.summarize
import javax.inject.Inject
import kotlin.time.TimeSource
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext

class RunModelBenchmark(
    private val engine: ModelEngine,
    private val generateRecipe: GenerateRecipe,
    private val repository: BenchmarkRepository,
    private val timeSource: TimeSource,
) {
    @Inject
    constructor(
        engine: ModelEngine,
        generateRecipe: GenerateRecipe,
        repository: BenchmarkRepository,
    ) : this(engine, generateRecipe, repository, TimeSource.Monotonic)

    operator fun invoke(settings: EngineSettings): Flow<BenchmarkProgress> = flow {
        val modelFile = engine.modelFile()
        if (modelFile is ModelFileStatus.Missing) {
            emit(BenchmarkProgress.Failed(FailureReason.MODEL_MISSING, modelFile.expectedPath))
            return@flow
        }
        modelFile as ModelFileStatus.Found
        emit(BenchmarkProgress.LoadingModel)
        try {
            runLoaded(settings, modelFile)
        } finally {
            withContext(NonCancellable) { engine.close() }
        }
    }

    private suspend fun FlowCollector<BenchmarkProgress>.runLoaded(
        settings: EngineSettings,
        modelFile: ModelFileStatus.Found,
    ) {
        val loadStart = timeSource.markNow()
        val loaded = when (val load = engine.load(settings)) {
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
        benchmarkCases.forEachIndexed { index, case ->
            val number = index + 1
            val start = timeSource.markNow()
            val result = generateRecipe(
                request = case.copy(recentTitles = recentTitles.toList()),
                templates = listOf(musicCard03),
                seed = number,
                jsonFormat = settings.jsonFormat,
            )
            val row = result.toRow(number, start.elapsedNow().inWholeMilliseconds)
            if (result is GenerationResult.Success) recentTitles += result.recipe.title
            rows += row
            emit(BenchmarkProgress.RowFinished(row))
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
