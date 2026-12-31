@file:OptIn(ExperimentalForeignApi::class)

package dev.taiphuong.motif.data.generation.engine

import cnames.structs.LiteRtLmBenchmarkInfo
import cnames.structs.LiteRtLmConversation
import cnames.structs.LiteRtLmConversationConfig
import cnames.structs.LiteRtLmConversationOptionalArgs
import cnames.structs.LiteRtLmEngine
import cnames.structs.LiteRtLmSamplerParams
import cnames.structs.LiteRtLmSessionConfig
import cnames.structs.LiteRtLmSpeculativeDecodingConfig
import cnames.structs.LiteRtLmThinkingConfig
import dev.taiphuong.motif.data.generation.ioDispatcher
import dev.taiphuong.motif.domain.generation.engine.Backend
import dev.taiphuong.motif.domain.generation.engine.EngineLoadResult
import dev.taiphuong.motif.domain.generation.engine.EngineReply
import dev.taiphuong.motif.domain.generation.engine.EngineSettings
import dev.taiphuong.motif.domain.generation.engine.FailureReason
import dev.taiphuong.motif.domain.generation.engine.ModelEngine
import dev.taiphuong.motif.domain.generation.engine.ReplyStats
import dev.taiphuong.motif.domain.generation.model.ModelFile
import kotlin.coroutines.cancellation.CancellationException
import kotlin.math.roundToLong
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.CPointed
import kotlinx.cinterop.CPointer
import kotlinx.cinterop.CPointerVar
import kotlinx.cinterop.DoubleVar
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.MemScope
import kotlinx.cinterop.ULongVar
import kotlinx.cinterop.alloc
import kotlinx.cinterop.allocPointerTo
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.toKString
import kotlinx.cinterop.value
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import litertlm.LiteRtLmStatusCode
import litertlm.kLiteRtLmConstraintProviderTypeLlGuidance
import litertlm.kLiteRtLmConstraintTypeJsonSchema
import litertlm.kLiteRtLmLogSeverityWarning
import litertlm.kLiteRtLmSamplerTypeTopP
import litertlm.kLiteRtLmSpeculativeDecodingModeOff
import litertlm.kLiteRtLmSpeculativeDecodingModeOn
import litertlm.kLiteRtLmStatusOk
import litertlm.kLiteRtLmStatusResourceExhausted
import litertlm.litert_lm_benchmark_info_delete
import litertlm.litert_lm_benchmark_info_get_decode_token_count_at
import litertlm.litert_lm_benchmark_info_get_decode_tokens_per_sec_at
import litertlm.litert_lm_benchmark_info_get_num_decode_turns
import litertlm.litert_lm_benchmark_info_get_time_to_first_token
import litertlm.litert_lm_conversation_cancel_process
import litertlm.litert_lm_conversation_config_create
import litertlm.litert_lm_conversation_config_delete
import litertlm.litert_lm_conversation_config_set_constraint_provider
import litertlm.litert_lm_conversation_config_set_enable_constrained_decoding
import litertlm.litert_lm_conversation_config_set_session_config
import litertlm.litert_lm_conversation_config_set_thinking_config
import litertlm.litert_lm_conversation_create
import litertlm.litert_lm_conversation_delete
import litertlm.litert_lm_conversation_get_benchmark_info
import litertlm.litert_lm_conversation_optional_args_create
import litertlm.litert_lm_conversation_optional_args_delete
import litertlm.litert_lm_conversation_optional_args_set_constraint
import litertlm.litert_lm_conversation_send_message
import litertlm.litert_lm_engine_create
import litertlm.litert_lm_engine_delete
import litertlm.litert_lm_engine_settings_create
import litertlm.litert_lm_engine_settings_delete
import litertlm.litert_lm_engine_settings_enable_benchmark
import litertlm.litert_lm_engine_settings_set_cache_dir
import litertlm.litert_lm_engine_settings_set_speculative_decoding_config
import litertlm.litert_lm_get_last_error_message
import litertlm.litert_lm_json_response_delete
import litertlm.litert_lm_json_response_get_string
import litertlm.litert_lm_sampler_params_create
import litertlm.litert_lm_sampler_params_delete
import litertlm.litert_lm_sampler_params_set_seed
import litertlm.litert_lm_sampler_params_set_temperature
import litertlm.litert_lm_sampler_params_set_top_k
import litertlm.litert_lm_sampler_params_set_top_p
import litertlm.litert_lm_session_config_create
import litertlm.litert_lm_session_config_delete
import litertlm.litert_lm_session_config_set_max_output_tokens
import litertlm.litert_lm_session_config_set_sampler_params
import litertlm.litert_lm_set_min_log_level
import litertlm.litert_lm_speculative_decoding_config_create
import litertlm.litert_lm_speculative_decoding_config_delete
import litertlm.litert_lm_speculative_decoding_config_set_mode
import litertlm.litert_lm_thinking_config_create
import litertlm.litert_lm_thinking_config_delete
import litertlm.litert_lm_thinking_config_set_enable_thinking
import litertlm.litert_lm_thinking_config_set_thinking_token_budget
import okio.Path
import platform.Foundation.NSLog

private const val CPU = "cpu"
private val CANCEL_INTERVAL = 100.milliseconds

private val replyJson = Json { ignoreUnknownKeys = true }

internal class LiteRtModelEngine(
    private val cacheFolder: () -> Path,
    private val space: EngineSpace,
) : ModelEngine {
    private val mutex = Mutex()
    private var loadedModel: LoadedModel? = null

    override suspend fun load(modelFile: ModelFile, settings: EngineSettings): EngineLoadResult = withEngineLock {
        closeModel()
        resultOf(onFailure = EngineLoadResult::Failed) {
            space.requireRoomForCache(modelFile.info)
            loadedModel = LoadedModel(createEngine(modelFile, cacheFolder(), settings), modelFile.info.name, settings)
            NSLog("Model loaded: %s", modelFile.info.name)
            EngineLoadResult.Loaded(Backend.CPU, gpuError = null)
        }
    }

    override suspend fun reply(
        prompt: String,
        seed: Int?,
        maxOutputTokens: Int,
        jsonSchema: String?,
    ): EngineReply = withEngineLock {
        val model = loadedModel
            ?: return@withEngineLock EngineReply.Failed(FailureReason.UNKNOWN, "The model is not loaded.")
        resultOf(onFailure = EngineReply::Failed) {
            replyInNewConversation(model, prompt, seed, maxOutputTokens, jsonSchema)
        }
    }

    override suspend fun close() = withEngineLock { closeModel() }

    private suspend fun <T> withEngineLock(action: suspend () -> T): T =
        withContext(ioDispatcher) { mutex.withLock { action() } }

    private fun closeModel() {
        val model = loadedModel ?: return
        loadedModel = null
        litert_lm_engine_delete(model.engine)
        NSLog("Model closed: %s", model.name)
    }

    private suspend fun replyInNewConversation(
        model: LoadedModel,
        prompt: String,
        seed: Int?,
        maxOutputTokens: Int,
        jsonSchema: String?,
    ): EngineReply {
        val conversation = createConversation(model, seed, maxOutputTokens, jsonFormat = jsonSchema != null)
        try {
            val text = sendCancellable(conversation, prompt, jsonSchema)
            return EngineReply.Text(text, replyStats(conversation))
        } finally {
            litert_lm_conversation_delete(conversation)
        }
    }

    private suspend fun sendCancellable(
        conversation: CPointer<LiteRtLmConversation>,
        prompt: String,
        jsonSchema: String?,
    ): String {
        val caller = currentCoroutineContext()
        return coroutineScope {
            val reply = async { send(conversation, prompt, jsonSchema) }
            try {
                reply.await()
            } finally {
                if (!caller.isActive) cancelUntilEnded(conversation, reply)
            }
        }
    }

    private suspend fun cancelUntilEnded(conversation: CPointer<LiteRtLmConversation>, reply: Job) =
        withContext(NonCancellable) {
            while (!reply.isCompleted) {
                litert_lm_conversation_cancel_process(conversation)
                withTimeoutOrNull(CANCEL_INTERVAL) { reply.join() }
            }
        }
}

private class LoadedModel(
    val engine: CPointer<LiteRtLmEngine>,
    val name: String,
    val settings: EngineSettings,
)

@Serializable
private data class ReplyMessage(val content: List<ReplyPart> = emptyList())

@Serializable
private data class ReplyPart(val text: String = "")

private inline fun <T> resultOf(onFailure: (FailureReason, String) -> T, call: () -> T): T = try {
    call()
} catch (e: CancellationException) {
    throw e
} catch (e: RuntimeException) {
    onFailure(e.toFailureReason(), e.describe())
} catch (e: OutOfMemoryError) {
    onFailure(e.toFailureReason(), e.describe())
}

private fun createEngine(modelFile: ModelFile, cacheFolder: Path, settings: EngineSettings): CPointer<LiteRtLmEngine> =
    memScoped {
        litert_lm_set_min_log_level(kLiteRtLmLogSeverityWarning).orThrow()
        val config = temporary(::litert_lm_engine_settings_delete) {
            litert_lm_engine_settings_create(modelFile.path, CPU, null, null, it)
        }
        litert_lm_engine_settings_set_cache_dir(config, cacheFolder.toString()).orThrow()
        litert_lm_engine_settings_enable_benchmark(config).orThrow()
        val speculativeDecoding = speculativeDecoding(settings.multiTokenPrediction)
        litert_lm_engine_settings_set_speculative_decoding_config(config, speculativeDecoding).orThrow()
        pointerFrom { litert_lm_engine_create(config, it) }
    }

private fun MemScope.speculativeDecoding(isOn: Boolean): CPointer<LiteRtLmSpeculativeDecodingConfig> {
    val config = temporary(
        ::litert_lm_speculative_decoding_config_delete,
        ::litert_lm_speculative_decoding_config_create,
    )
    val mode = if (isOn) kLiteRtLmSpeculativeDecodingModeOn else kLiteRtLmSpeculativeDecodingModeOff
    litert_lm_speculative_decoding_config_set_mode(config, mode).orThrow()
    return config
}

private fun createConversation(
    model: LoadedModel,
    seed: Int?,
    maxOutputTokens: Int,
    jsonFormat: Boolean,
): CPointer<LiteRtLmConversation> = memScoped {
    val config = temporary(::litert_lm_conversation_config_delete, ::litert_lm_conversation_config_create)
    val sessionConfig = sessionConfig(model.settings, seed, maxOutputTokens)
    litert_lm_conversation_config_set_session_config(config, sessionConfig).orThrow()
    litert_lm_conversation_config_set_thinking_config(config, thinkingOff()).orThrow()
    if (jsonFormat) {
        litert_lm_conversation_config_set_enable_constrained_decoding(config, true).orThrow()
        litert_lm_conversation_config_set_constraint_provider(config, kLiteRtLmConstraintProviderTypeLlGuidance)
            .orThrow()
    }
    pointerFrom { litert_lm_conversation_create(model.engine, config, it) }
}

private fun MemScope.sessionConfig(
    settings: EngineSettings,
    seed: Int?,
    maxOutputTokens: Int,
): CPointer<LiteRtLmSessionConfig> {
    val config = temporary(::litert_lm_session_config_delete, ::litert_lm_session_config_create)
    litert_lm_session_config_set_sampler_params(config, sampler(settings, seed)).orThrow()
    litert_lm_session_config_set_max_output_tokens(config, maxOutputTokens).orThrow()
    return config
}

private fun MemScope.sampler(settings: EngineSettings, seed: Int?): CPointer<LiteRtLmSamplerParams> {
    val sampler = temporary(::litert_lm_sampler_params_delete) {
        litert_lm_sampler_params_create(kLiteRtLmSamplerTypeTopP, it)
    }
    litert_lm_sampler_params_set_top_k(sampler, topKFor(seed, settings)).orThrow()
    litert_lm_sampler_params_set_top_p(sampler, settings.topP.toFloat()).orThrow()
    litert_lm_sampler_params_set_temperature(sampler, settings.temperature.toFloat()).orThrow()
    litert_lm_sampler_params_set_seed(sampler, seed ?: 0).orThrow()
    return sampler
}

private fun MemScope.thinkingOff(): CPointer<LiteRtLmThinkingConfig> {
    val config = temporary(::litert_lm_thinking_config_delete, ::litert_lm_thinking_config_create)
    litert_lm_thinking_config_set_enable_thinking(config, false).orThrow()
    litert_lm_thinking_config_set_thinking_token_budget(config, 0).orThrow()
    return config
}

private fun send(conversation: CPointer<LiteRtLmConversation>, prompt: String, jsonSchema: String?): String =
    memScoped {
        val message = buildJsonObject {
            put("role", "user")
            put("content", prompt)
        }.toString()
        val format = jsonSchema?.let { jsonFormat(it) }
        val reply = temporary(::litert_lm_json_response_delete) {
            litert_lm_conversation_send_message(conversation, message, null, format, it)
        }
        val json = pointerFrom<ByteVar> { litert_lm_json_response_get_string(reply, it) }.toKString()
        replyJson.decodeFromString<ReplyMessage>(json).content.joinToString("") { it.text }
    }

private fun MemScope.jsonFormat(schema: String): CPointer<LiteRtLmConversationOptionalArgs> {
    val arguments =
        temporary(::litert_lm_conversation_optional_args_delete, ::litert_lm_conversation_optional_args_create)
    litert_lm_conversation_optional_args_set_constraint(arguments, kLiteRtLmConstraintTypeJsonSchema, schema).orThrow()
    return arguments
}

private fun replyStats(conversation: CPointer<LiteRtLmConversation>): ReplyStats? =
    resultOf(onFailure = { _, _ -> null }) {
        memScoped {
            val info = temporary(::litert_lm_benchmark_info_delete) {
                litert_lm_conversation_get_benchmark_info(conversation, it)
            }
            val turns = alloc<ULongVar>()
            litert_lm_benchmark_info_get_num_decode_turns(info, turns.ptr).orThrow()
            if (turns.value == 0uL) null else statsOfTurn(info, turns.value - 1uL)
        }
    }

private fun MemScope.statsOfTurn(info: CPointer<LiteRtLmBenchmarkInfo>, turn: ULong): ReplyStats? {
    val tokens = alloc<ULongVar>()
    val tokensPerSecond = alloc<DoubleVar>()
    val firstTokenSeconds = alloc<DoubleVar>()
    litert_lm_benchmark_info_get_decode_token_count_at(info, turn, tokens.ptr).orThrow()
    litert_lm_benchmark_info_get_decode_tokens_per_sec_at(info, turn, tokensPerSecond.ptr).orThrow()
    litert_lm_benchmark_info_get_time_to_first_token(info, firstTokenSeconds.ptr).orThrow()
    return ReplyStats(
        outputTokens = tokens.value.toInt(),
        tokensPerSecond = tokensPerSecond.value,
        firstTokenMillis = (firstTokenSeconds.value * 1000).roundToLong(),
    ).takeIf { it.outputTokens > 0 }
}

private fun <T : CPointed> MemScope.temporary(
    delete: (CPointer<T>?) -> Unit,
    create: (CPointer<CPointerVar<T>>) -> LiteRtLmStatusCode,
): CPointer<T> = pointerFrom(create).also { pointer -> defer { delete(pointer) } }

private fun <T : CPointed> pointerFrom(create: (CPointer<CPointerVar<T>>) -> LiteRtLmStatusCode): CPointer<T> =
    memScoped {
        val pointer = allocPointerTo<T>()
        create(pointer.ptr).orThrow()
        checkNotNull(pointer.value) { "The engine gave no pointer." }
    }

private fun LiteRtLmStatusCode.orThrow() {
    if (this == kLiteRtLmStatusOk) return
    val message = "status $this, ${litert_lm_get_last_error_message()?.toKString()}"
    if (this == kLiteRtLmStatusResourceExhausted) throw OutOfMemoryError(message)
    error(message)
}
