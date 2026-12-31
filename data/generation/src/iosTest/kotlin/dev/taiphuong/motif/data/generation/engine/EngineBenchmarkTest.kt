package dev.taiphuong.motif.data.generation.engine

import dev.taiphuong.motif.core.testing.fake.FakeModelRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.data.generation.device.IosDevice
import dev.taiphuong.motif.data.generation.ioDispatcher
import dev.taiphuong.motif.data.generation.repository.FileBenchmarkRepository
import dev.taiphuong.motif.data.generation.repository.ModelCatalog
import dev.taiphuong.motif.data.generation.storage.ModelFiles
import dev.taiphuong.motif.domain.generation.engine.EngineLoadResult
import dev.taiphuong.motif.domain.generation.engine.EngineReply
import dev.taiphuong.motif.domain.generation.engine.EngineSettings
import dev.taiphuong.motif.domain.generation.engine.ModelEngine
import dev.taiphuong.motif.domain.generation.engine.ModelSession
import dev.taiphuong.motif.domain.generation.engine.ReplyFormat
import dev.taiphuong.motif.domain.generation.model.BenchmarkProgress
import dev.taiphuong.motif.domain.generation.model.GATE_MIN_VALID
import dev.taiphuong.motif.domain.generation.model.ModelFile
import dev.taiphuong.motif.domain.generation.repository.ModelRepository
import dev.taiphuong.motif.domain.generation.repository.SaveResult
import dev.taiphuong.motif.domain.generation.usecase.GenerateRecipe
import dev.taiphuong.motif.domain.generation.usecase.GenerateRecipeBatch
import dev.taiphuong.motif.domain.generation.usecase.RunModelBenchmark
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.time.Duration
import kotlin.time.Duration.Companion.microseconds
import kotlin.time.DurationUnit
import kotlin.time.measureTime
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.toKString
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import okio.Path
import okio.Path.Companion.toPath
import platform.Foundation.NSThread
import platform.posix.getenv

private const val MOST_TOKENS = 512
private const val LONG_REQUEST = "Write a very long story about the sea, 500 words."
private const val COLOR_SCHEMA =
    """{"type":"object","properties":{"color":{"type":"string"}},"required":["color"],"additionalProperties":false}"""
private val earlyCancels = listOf(200, 500, 800, 1000).map { it.microseconds }

class EngineBenchmarkTest {
    private val modelPath = pathOfVariable("MOTIF_MODEL")
    private val workFolder = pathOfVariable("MOTIF_WORK")

    @Test
    fun `at least 8 of 10 recipes are valid and the result is saved`() = runWithModel { modelFile, device ->
        val session = ModelSession(engineOn(device), RepositoryOf(modelFile))
        val benchmark = RunModelBenchmark(
            session,
            GenerateRecipe(session),
            GenerateRecipeBatch(session),
            FileBenchmarkRepository(device::benchmarksFolder, device::deviceInfo, device::saveTime),
            FakeTemplateRepository(),
        )

        val progress = benchmark(EngineSettings()).onEach(::printRow).toList()
        session.close()

        val finished = assertIs<BenchmarkProgress.Finished>(progress.last())
        println("${finished.report.summary} ${finished.save}")
        assertIs<SaveResult.Saved>(finished.save)
        assertTrue(finished.report.summary.validCount >= GATE_MIN_VALID)
    }

    @Test
    fun `a cancelled reply ends early and the next reply works`() = runWithModel { modelFile, device ->
        val engine = engineOn(device)
        assertIs<EngineLoadResult.Loaded>(engine.load(modelFile, EngineSettings()))
        val wholeTime = measureTime { assertIs<EngineReply.Text>(engine.reply(LONG_REQUEST, seed = 1, MOST_TOKENS)) }

        val endTimes = (earlyCancels + wholeTime / 4).associateWith { engine.timeToEndCancelledReply(cancelAfter = it) }
        val nextReply = engine.reply("Answer with one word: what color is grass?", seed = 2, MOST_TOKENS)
        engine.close()

        println("whole reply $wholeTime, time from each cancel to the end $endTimes, then $nextReply")
        assertTrue(endTimes.values.all { it < wholeTime / 2 })
        assertIs<EngineReply.Text>(nextReply)
    }

    @Test
    fun `a reply with a JSON schema follows the schema`() = runWithModel { modelFile, device ->
        val engine = engineOn(device)
        assertIs<EngineLoadResult.Loaded>(engine.load(modelFile, EngineSettings(replyFormat = ReplyFormat.JSON_SCHEMA)))

        val reply = engine.reply("What color is grass?", seed = 1, MOST_TOKENS, jsonSchema = COLOR_SCHEMA)
        engine.close()

        println("reply with a schema: $reply")
        assertEquals(setOf("color"), Json.parseToJsonElement(assertIs<EngineReply.Text>(reply).text).jsonObject.keys)
    }

    private suspend fun ModelEngine.timeToEndCancelledReply(cancelAfter: Duration): Duration = coroutineScope {
        val reply = async(ioDispatcher) { reply(LONG_REQUEST, seed = 1, MOST_TOKENS) }
        NSThread.sleepForTimeInterval(cancelAfter.toDouble(DurationUnit.SECONDS))
        measureTime { reply.cancelAndJoin() }
    }

    private fun runWithModel(test: suspend (ModelFile, IosDevice) -> Unit) = runBlocking {
        if (modelPath == null || workFolder == null) {
            println("EngineBenchmarkTest is skipped, because MOTIF_MODEL and MOTIF_WORK are not set.")
        } else {
            val info = ModelCatalog().models.first { it.fileName == modelPath.name }
            test(ModelFile(info, modelPath.toString()), IosDevice(workFolder, cachesFolder = workFolder))
        }
    }

    private fun engineOn(device: IosDevice): LiteRtModelEngine {
        val files = ModelFiles(device::engineCacheFolder, device::filesFolder)
        return LiteRtModelEngine(device::engineCacheFolder, EngineSpace(files, device::freeBytes))
    }

    private fun printRow(progress: BenchmarkProgress) {
        if (progress !is BenchmarkProgress.Finished) println(progress)
    }
}

private class RepositoryOf(private val modelFile: ModelFile) : ModelRepository by FakeModelRepository() {
    override suspend fun pickedFile(): ModelFile = modelFile
}

@OptIn(ExperimentalForeignApi::class)
private fun pathOfVariable(name: String): Path? = getenv(name)?.toKString()?.toPath()
