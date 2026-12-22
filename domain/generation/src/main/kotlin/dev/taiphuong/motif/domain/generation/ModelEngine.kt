package dev.taiphuong.motif.domain.generation

interface ModelEngine {
    fun modelFile(): ModelFileStatus

    suspend fun load(settings: EngineSettings): EngineLoadResult

    suspend fun reply(prompt: String, seed: Int, jsonSchema: String? = null): EngineReply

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

enum class FailureReason { MODEL_MISSING, OUT_OF_MEMORY, INVALID_OUTPUT, UNKNOWN }

sealed interface ModelFileStatus {
    data class Found(val path: String, val name: String, val sizeBytes: Long) : ModelFileStatus

    data class Missing(val expectedPath: String) : ModelFileStatus
}

sealed interface EngineLoadResult {
    data class Loaded(val backend: Backend, val gpuError: String?) : EngineLoadResult

    data class Failed(val reason: FailureReason, val detail: String) : EngineLoadResult
}

sealed interface EngineReply {
    data class Text(val text: String, val stats: ReplyStats?) : EngineReply

    data class Failed(val reason: FailureReason, val detail: String) : EngineReply
}
