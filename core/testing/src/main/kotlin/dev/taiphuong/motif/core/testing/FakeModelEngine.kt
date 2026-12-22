package dev.taiphuong.motif.core.testing

import dev.taiphuong.motif.domain.generation.Backend
import dev.taiphuong.motif.domain.generation.EngineLoadResult
import dev.taiphuong.motif.domain.generation.EngineReply
import dev.taiphuong.motif.domain.generation.EngineSettings
import dev.taiphuong.motif.domain.generation.ModelEngine
import dev.taiphuong.motif.domain.generation.ModelFileStatus
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

const val VALID_RECIPE_JSON =
    """{"template":"music_card_03","title":"Tidal Glass","slots":{"title":"Slow Harbor"},""" +
        """"tokens":{"bg":"#0E2A33","radius":32},"tags":["calm","ocean"]}"""

const val SHORT_RECIPE_JSON =
    """{"name":"Tidal Glass","title":"Slow Harbor","subtitle":"Evening Mix","bg":"#0E2A33",""" +
        """"surface":"#FFFFFF","primary":"#2EC4B6","accent":"#FF9F1C","text":"#FFFFFF","tags":["calm","ocean"]}"""

val FOUND_MODEL_FILE = ModelFileStatus.Found(
    path = "/sdcard/Android/data/dev.taiphuong.motif/files/models/gemma-4-E2B-it.litertlm",
    name = "gemma-4-E2B-it.litertlm",
    sizeBytes = 2_481_831_936,
)

class FakeModelEngine(
    var modelFileStatus: ModelFileStatus = FOUND_MODEL_FILE,
    var loadResult: EngineLoadResult = EngineLoadResult.Loaded(Backend.GPU, gpuError = null),
    var loadMillis: Long = 0,
    var replyMillis: Long = 0,
    var defaultReply: EngineReply = EngineReply.Text(SHORT_RECIPE_JSON, stats = null),
    var loadIgnoresCancellation: Boolean = false,
) : ModelEngine {
    private val queuedReplies = ArrayDeque<EngineReply>()
    private var repliesRunning = 0

    val prompts = mutableListOf<String>()
    val schemas = mutableListOf<String?>()
    val seeds = mutableListOf<Int>()
    val loadedSettings = mutableListOf<EngineSettings>()
    val events = mutableListOf<String>()
    var mostRepliesAtOnce = 0
        private set

    fun queueReplies(vararg replies: EngineReply) {
        queuedReplies.addAll(replies)
    }

    override fun modelFile(): ModelFileStatus = modelFileStatus

    override suspend fun load(settings: EngineSettings): EngineLoadResult {
        events += "load"
        loadedSettings += settings
        if (loadIgnoresCancellation) {
            withContext(NonCancellable) { delay(loadMillis) }
        } else {
            delay(loadMillis)
        }
        return loadResult
    }

    override suspend fun reply(prompt: String, seed: Int, jsonSchema: String?): EngineReply {
        events += "reply"
        prompts += prompt
        seeds += seed
        schemas += jsonSchema
        repliesRunning++
        mostRepliesAtOnce = maxOf(mostRepliesAtOnce, repliesRunning)
        try {
            delay(replyMillis)
        } finally {
            repliesRunning--
        }
        return queuedReplies.removeFirstOrNull() ?: defaultReply
    }

    override suspend fun close() {
        events += "close"
    }
}
