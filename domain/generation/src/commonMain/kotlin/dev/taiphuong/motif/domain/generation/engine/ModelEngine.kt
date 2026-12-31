package dev.taiphuong.motif.domain.generation.engine

import dev.taiphuong.motif.domain.generation.model.ModelFile

interface ModelEngine {
    suspend fun load(
        modelFile: ModelFile,
        settings: EngineSettings,
        firstBackend: Backend = Backend.GPU,
    ): EngineLoadResult

    suspend fun reply(prompt: String, seed: Int?, jsonSchema: String? = null): EngineReply

    suspend fun close()
}

data class EngineSettings(
    val replyFormat: ReplyFormat = ReplyFormat.SHORT,
    val maxOutputTokens: Int = if (replyFormat == ReplyFormat.SHORT_BATCH) 1024 else 512,
    val temperature: Double = 1.0,
    val topK: Int = 64,
    val topP: Double = 0.95,
    val multiTokenPrediction: Boolean = false,
)

enum class ReplyFormat { FULL, JSON_SCHEMA, SHORT, SHORT_BATCH }

data class ReplyStats(val outputTokens: Int, val tokensPerSecond: Double, val firstTokenMillis: Long)

enum class Backend { GPU, CPU }

enum class FailureReason { MODEL_MISSING, OUT_OF_MEMORY, NO_SPACE, TIMED_OUT, ENGINE_HUNG, INVALID_OUTPUT, UNKNOWN }

sealed interface EngineLoadResult {
    data class Loaded(val backend: Backend, val gpuError: String?) : EngineLoadResult

    data class Failed(val reason: FailureReason, val detail: String) : EngineLoadResult
}

sealed interface EngineReply {
    data class Text(val text: String, val stats: ReplyStats?) : EngineReply

    data class Failed(val reason: FailureReason, val detail: String) : EngineReply
}
