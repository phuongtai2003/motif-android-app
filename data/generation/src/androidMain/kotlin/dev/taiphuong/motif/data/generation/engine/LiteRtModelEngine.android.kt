package dev.taiphuong.motif.data.generation.engine

import android.content.Context
import android.util.Log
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
import dev.taiphuong.motif.domain.generation.engine.Backend as DomainBackend
import dev.taiphuong.motif.domain.generation.engine.EngineLoadResult
import dev.taiphuong.motif.domain.generation.engine.EngineReply
import dev.taiphuong.motif.domain.generation.engine.EngineSettings
import dev.taiphuong.motif.domain.generation.engine.FailureReason
import dev.taiphuong.motif.domain.generation.engine.ModelEngine
import dev.taiphuong.motif.domain.generation.engine.ReplyFormat
import dev.taiphuong.motif.domain.generation.engine.ReplyStats
import dev.taiphuong.motif.domain.generation.model.ModelFile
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

private const val LOG_TAG = "Motif"
private const val MODEL_LOADED = "Model loaded"
private const val MODEL_CLOSED = "Model closed"
private const val MODEL_CLOSE_FAILED = "Model close failed"

@OptIn(ExperimentalApi::class)
internal class LiteRtModelEngine(
    private val context: Context,
    private val space: EngineSpace,
) : ModelEngine {
    private val mutex = Mutex()
    private var engine: Engine? = null
    private var modelName = ""
    private var settings = EngineSettings()

    override suspend fun load(
        modelFile: ModelFile,
        settings: EngineSettings,
        firstBackend: DomainBackend,
    ): EngineLoadResult = withContext(Dispatchers.IO) {
        mutex.withLock {
            closeEngine()
            openEngine(modelFile, settings, firstBackend)
        }
    }

    override suspend fun reply(prompt: String, seed: Int?, jsonSchema: String?): EngineReply =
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

    private fun conversationConfig(seed: Int?, jsonFormat: Boolean) = ConversationConfig(
        samplerConfig = SamplerConfig(topKFor(seed, settings), settings.topP, settings.temperature, seed ?: 0),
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

    private fun openEngine(
        modelFile: ModelFile,
        settings: EngineSettings,
        firstBackend: DomainBackend,
    ): EngineLoadResult {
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
        return when (
            val result = startWithFallback(
                startGpu = { start(Backend.GPU()) },
                startCpu = {
                    space.requireRoomForCache(modelFile.info)
                    start(Backend.CPU())
                },
                first = firstBackend,
            )
        ) {
            is FallbackResult.Started -> {
                engine = result.value
                modelName = modelFile.info.name
                this@LiteRtModelEngine.settings = settings
                Log.i(LOG_TAG, "$MODEL_LOADED: $modelName")
                EngineLoadResult.Loaded(result.backend, result.gpuError)
            }

            is FallbackResult.Failed -> EngineLoadResult.Failed(result.reason, result.detail)
        }
    }

    private fun startEngine(config: EngineConfig): Engine {
        val engine = Engine(config)
        try {
            engine.initialize()
        } catch (e: Throwable) {
            closeAndCatch { engine.close() }
            throw e
        }
        return engine
    }

    private fun closeEngine() {
        val engineToClose = engine ?: return
        engine = null
        val error = closeAndCatch { engineToClose.close() }
        if (error == null) {
            Log.i(LOG_TAG, "$MODEL_CLOSED: $modelName")
        } else {
            Log.w(LOG_TAG, "$MODEL_CLOSE_FAILED: $modelName (${error::class.simpleName})")
        }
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
