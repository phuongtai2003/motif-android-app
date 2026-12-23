package dev.taiphuong.motif.data.generation

import android.content.Context
import com.google.ai.edge.litertlm.Backend
import com.google.ai.edge.litertlm.Content
import com.google.ai.edge.litertlm.Conversation
import com.google.ai.edge.litertlm.ConversationConfig
import com.google.ai.edge.litertlm.Engine
import com.google.ai.edge.litertlm.EngineConfig
import com.google.ai.edge.litertlm.ExperimentalApi
import com.google.ai.edge.litertlm.ExperimentalFlags
import com.google.ai.edge.litertlm.Message
import com.google.ai.edge.litertlm.ResponseFormat
import com.google.ai.edge.litertlm.SamplerConfig
import com.google.ai.edge.litertlm.SpeculativeDecodingConfig
import com.google.ai.edge.litertlm.SpeculativeDecodingMode
import com.google.ai.edge.litertlm.ThinkingConfig
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.taiphuong.motif.domain.generation.EngineLoadResult
import dev.taiphuong.motif.domain.generation.EngineReply
import dev.taiphuong.motif.domain.generation.EngineSettings
import dev.taiphuong.motif.domain.generation.FailureReason
import dev.taiphuong.motif.domain.generation.ModelEngine
import dev.taiphuong.motif.domain.generation.ModelFileStatus
import dev.taiphuong.motif.domain.generation.ReplyFormat
import dev.taiphuong.motif.domain.generation.ReplyStats
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException
import kotlin.math.roundToLong
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

internal const val MODEL_FILE_NAME = "gemma-4-E2B-it.litertlm"
internal const val DEVELOPMENT_MODEL_DIR = "/data/local/tmp/motif"

@OptIn(ExperimentalApi::class)
@Singleton
internal class LiteRtModelEngine @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : ModelEngine {
    private val mutex = Mutex()
    private var engine: Engine? = null
    private var settings = EngineSettings()

    override fun modelFile(): ModelFileStatus {
        val appFile = context.getExternalFilesDir(null)?.let { File(it, "models/$MODEL_FILE_NAME") }
        val candidates = listOfNotNull(appFile, File(DEVELOPMENT_MODEL_DIR, MODEL_FILE_NAME))
        val found = candidates.firstOrNull { it.isFile && it.canRead() }
            ?: return ModelFileStatus.Missing(candidates.first().absolutePath)
        return ModelFileStatus.Found(found.absolutePath, found.name, found.length())
    }

    override suspend fun load(settings: EngineSettings): EngineLoadResult = withContext(Dispatchers.IO) {
        mutex.withLock {
            closeEngine()
            val modelFile = modelFile()
            if (modelFile is ModelFileStatus.Missing) {
                return@withLock EngineLoadResult.Failed(FailureReason.MODEL_MISSING, modelFile.expectedPath)
            }
            modelFile as ModelFileStatus.Found
            ExperimentalFlags.enableBenchmark = true
            ExperimentalFlags.enableConversationConstrainedDecoding = settings.replyFormat == ReplyFormat.JSON_SCHEMA
            val speculativeDecoding = SpeculativeDecodingConfig(
                if (settings.multiTokenPrediction) SpeculativeDecodingMode.ON else SpeculativeDecodingMode.OFF,
            )
            fun start(backend: Backend) =
                startEngine(
                    EngineConfig(
                        modelPath = modelFile.path,
                        backend = backend,
                        cacheDir = context.cacheDir.path,
                        speculativeDecodingConfig = speculativeDecoding,
                    ),
                )
            when (
                val result = startWithFallback(
                    startGpu = { start(Backend.GPU()) },
                    startCpu = { start(Backend.CPU()) },
                )
            ) {
                is FallbackResult.Started -> {
                    engine = result.value
                    this@LiteRtModelEngine.settings = settings
                    EngineLoadResult.Loaded(result.backend, result.gpuError)
                }

                is FallbackResult.Failed -> EngineLoadResult.Failed(result.reason, result.detail)
            }
        }
    }

    override suspend fun reply(prompt: String, seed: Int, jsonSchema: String?): EngineReply =
        withContext(Dispatchers.IO) {
            mutex.withLock {
                val engine =
                    engine ?: return@withLock EngineReply.Failed(FailureReason.UNKNOWN, "The model is not loaded.")
                try {
                    engine.createConversation(conversationConfig(seed, jsonSchema != null)).use { conversation ->
                        val message = sendCancellable(conversation, prompt, jsonSchema)
                        EngineReply.Text(message.text(), conversation.replyStats())
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: RuntimeException) {
                    EngineReply.Failed(FailureReason.UNKNOWN, e.describe())
                } catch (e: OutOfMemoryError) {
                    EngineReply.Failed(FailureReason.OUT_OF_MEMORY, e.describe())
                }
            }
        }

    override suspend fun close() = withContext(Dispatchers.IO) {
        mutex.withLock { closeEngine() }
    }

    private fun conversationConfig(seed: Int, jsonFormat: Boolean) = ConversationConfig(
        samplerConfig = SamplerConfig(settings.topK, settings.topP, settings.temperature, seed),
        maxOutputToken = settings.maxOutputTokens,
        thinkingConfig = ThinkingConfig(enableThinking = false, thinkingTokenBudget = 0),
        enableResponseFormat = jsonFormat,
    )

    private suspend fun sendCancellable(conversation: Conversation, prompt: String, jsonSchema: String?): Message {
        val caller = currentCoroutineContext()
        return coroutineScope {
            val reply = async {
                if (jsonSchema == null) {
                    conversation.sendMessage(prompt)
                } else {
                    conversation.sendMessage(prompt, responseFormat = ResponseFormat.json(jsonSchema))
                }
            }
            try {
                reply.await()
            } finally {
                if (!caller.isActive) conversation.cancelProcess()
            }
        }
    }

    private fun startEngine(config: EngineConfig): Engine {
        val engine = Engine(config)
        try {
            engine.initialize()
        } catch (e: Throwable) {
            engine.close()
            throw e
        }
        return engine
    }

    private fun closeEngine() {
        engine?.close()
        engine = null
    }

    private fun Message.text(): String =
        contents.contents.filterIsInstance<Content.Text>().joinToString("") { it.text }

    private fun Conversation.replyStats(): ReplyStats? = try {
        val info = getBenchmarkInfo()
        ReplyStats(
            outputTokens = info.lastDecodeTokenCount,
            tokensPerSecond = info.lastDecodeTokensPerSecond,
            firstTokenMillis = (info.timeToFirstTokenInSecond * 1000).roundToLong(),
        ).takeIf { it.outputTokens > 0 }
    } catch (e: CancellationException) {
        throw e
    } catch (e: RuntimeException) {
        null
    }
}
