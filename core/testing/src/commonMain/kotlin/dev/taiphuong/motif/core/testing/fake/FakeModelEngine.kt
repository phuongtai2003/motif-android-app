package dev.taiphuong.motif.core.testing.fake

import dev.taiphuong.motif.domain.generation.engine.Backend
import dev.taiphuong.motif.domain.generation.engine.EngineLoadResult
import dev.taiphuong.motif.domain.generation.engine.EngineReply
import dev.taiphuong.motif.domain.generation.engine.EngineSettings
import dev.taiphuong.motif.domain.generation.engine.ModelEngine
import dev.taiphuong.motif.domain.generation.model.ModelFile
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

const val VALID_RECIPE_JSON =
    """{"template":"music_card_03","title":"Tidal Glass","slots":{"title":"Slow Harbor"},""" +
        """"tokens":{"bg":"#0E2A33","radius":32},"tags":["calm","ocean"]}"""

const val SHORT_RECIPE_JSON =
    """{"name":"Tidal Glass","title":"Slow Harbor","subtitle":"Evening Mix","bg":"#0E2A33",""" +
        """"surface":"#FFFFFF","primary":"#2EC4B6","accent":"#FF9F1C","text":"#FFFFFF","tags":["calm","ocean"]}"""

class FakeModelEngine(
    var loadResult: EngineLoadResult = EngineLoadResult.Loaded(Backend.GPU, gpuError = null),
    var loadMillis: Long = 0,
    var replyMillis: Long = 0,
    var defaultReply: EngineReply = EngineReply.Text(SHORT_RECIPE_JSON, stats = null),
) : ModelEngine {
    private val queuedReplies = ArrayDeque<EngineReply>()
    private var repliesRunning = 0
    private var isOpen = false

    var ignoresCancel = false

    val prompts = mutableListOf<String>()
    val schemas = mutableListOf<String?>()
    val seeds = mutableListOf<Int?>()
    val loadedFiles = mutableListOf<ModelFile>()
    val loadedSettings = mutableListOf<EngineSettings>()
    val firstBackends = mutableListOf<Backend>()
    val events = mutableListOf<String>()
    var mostRepliesAtOnce = 0
        private set
    var loadsWhileOpen = 0
        private set
    var closesDuringReply = 0
        private set

    fun queueReplies(vararg replies: EngineReply) {
        queuedReplies.addAll(replies)
    }

    override suspend fun load(
        modelFile: ModelFile,
        settings: EngineSettings,
        firstBackend: Backend,
    ): EngineLoadResult {
        events += "load"
        loadedFiles += modelFile
        loadedSettings += settings
        firstBackends += firstBackend
        if (isOpen) loadsWhileOpen++
        isOpen = false
        delay(loadMillis)
        isOpen = loadResult is EngineLoadResult.Loaded
        return loadResult
    }

    override suspend fun reply(prompt: String, seed: Int?, jsonSchema: String?): EngineReply {
        events += "reply"
        prompts += prompt
        seeds += seed
        schemas += jsonSchema
        repliesRunning++
        mostRepliesAtOnce = maxOf(mostRepliesAtOnce, repliesRunning)
        try {
            if (ignoresCancel) withContext(NonCancellable) { delay(replyMillis) } else delay(replyMillis)
        } finally {
            repliesRunning--
        }
        return queuedReplies.removeFirstOrNull() ?: defaultReply
    }

    override suspend fun close() {
        events += "close"
        if (repliesRunning > 0) closesDuringReply++
        isOpen = false
    }
}
