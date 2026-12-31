package dev.taiphuong.motif.domain.generation.engine

import dev.taiphuong.motif.domain.generation.model.ModelFile
import dev.taiphuong.motif.domain.generation.model.ModelId
import dev.taiphuong.motif.domain.generation.repository.ModelRepository
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

private val IDLE_TIME_BEFORE_CLOSE = 60.seconds
private val REPLY_TIME_LIMIT = 60.seconds
private val STOP_TIME_LIMIT = 10.seconds
private const val TIMED_OUT_DETAIL = "The reply took too long."
private const val ENGINE_HUNG_DETAIL = "The engine does not stop. Close the app and open it again."

enum class RequestedBy { USER, FEED, NIGHT }

class ModelSession(
    private val engine: ModelEngine,
    private val modelRepository: ModelRepository,
    private val scope: CoroutineScope,
) {
    constructor(engine: ModelEngine, modelRepository: ModelRepository) : this(
        engine,
        modelRepository,
        CoroutineScope(SupervisorJob() + Dispatchers.Default),
    )

    private val mutex = Mutex()
    private val requestsOfUser = MutableStateFlow(0)
    private val isAppInFront = MutableStateFlow(true)
    private val timesAppWasLeft = MutableStateFlow(0)
    private var loadedEngine: LoadedEngine? = null
    private var idleClose: Job? = null
    private var hungReply: Job? = null
    private val isHung get() = hungReply?.isCompleted == false

    suspend fun load(settings: EngineSettings): SessionLoadResult = runForUser {
        loadPickedModel(settings, Backend.CPU)
    }

    suspend fun reply(
        settings: EngineSettings,
        prompt: String,
        seed: Int?,
        jsonSchema: String? = null,
        requestedBy: RequestedBy = RequestedBy.USER,
    ): EngineReply {
        val firstBackend = if (requestedBy == RequestedBy.NIGHT) Backend.GPU else Backend.CPU
        val request = suspend {
            when (val load = loadPickedModel(settings, firstBackend)) {
                is SessionLoadResult.Failed -> EngineReply.Failed(load.reason, load.detail)
                is SessionLoadResult.Loaded -> replyInTime { engine.reply(prompt, seed, jsonSchema) }
            }
        }
        return when (requestedBy) {
            RequestedBy.USER -> runForUser(request)
            RequestedBy.FEED -> runForFeed(request)
            RequestedBy.NIGHT -> runForNight(request)
        }
    }

    suspend fun close() = mutex.withLock { closeBeforeIdle() }

    fun enterApp() {
        isAppInFront.value = true
    }

    fun leaveApp() {
        isAppInFront.value = false
        timesAppWasLeft.update { it + 1 }
        scope.launch {
            mutex.withLock { if (!isAppInFront.value) closeBeforeIdle() }
        }
    }

    suspend fun <T> withModelClosed(id: ModelId, action: suspend () -> T): T = mutex.withLock {
        if (loadedEngine?.holds(id) == true) closeBeforeIdle()
        action()
    }

    private suspend fun <T> runForUser(request: suspend () -> T): T {
        requestsOfUser.update { it + 1 }
        try {
            return mutex.withLock { runRequest(request) }
        } finally {
            requestsOfUser.update { it - 1 }
        }
    }

    private suspend fun runForFeed(request: suspend () -> EngineReply): EngineReply {
        while (true) {
            combine(requestsOfUser, isAppInFront, ::isTurnOfFeed).first { it }
            val reply = mutex.withLock { replyIfTurnOfFeed(request) }
            if (reply != null) return reply
        }
    }

    private suspend fun replyIfTurnOfFeed(request: suspend () -> EngineReply): EngineReply? {
        val timesLeftBefore = timesAppWasLeft.value
        if (!isTurnOfFeed(requestsOfUser.value, isAppInFront.value)) return null
        val reply = runRequest(request)
        val wasLeftMeanwhile = timesAppWasLeft.value != timesLeftBefore
        return reply.takeUnless { it is EngineReply.Failed && wasLeftMeanwhile }
    }

    private suspend fun runForNight(request: suspend () -> EngineReply): EngineReply {
        while (true) {
            requestsOfUser.first { it == 0 }
            val reply = mutex.withLock { if (requestsOfUser.value == 0) runRequest(request) else null }
            if (reply != null) return reply
        }
    }

    private fun isTurnOfFeed(requestsBefore: Int, isInFront: Boolean) = requestsBefore == 0 && isInFront

    private suspend fun <T> runRequest(request: suspend () -> T): T {
        idleClose?.cancel()
        try {
            return request()
        } finally {
            scheduleIdleClose()
        }
    }

    private suspend fun replyInTime(request: suspend () -> EngineReply): EngineReply {
        val reply = scope.async { request() }
        val replyInLimit = try {
            withTimeoutOrNull(REPLY_TIME_LIMIT) { reply.await() }
        } finally {
            stop(reply)
        }
        return replyInLimit ?: if (isHung) {
            EngineReply.Failed(FailureReason.ENGINE_HUNG, ENGINE_HUNG_DETAIL)
        } else {
            EngineReply.Failed(FailureReason.TIMED_OUT, TIMED_OUT_DETAIL)
        }
    }

    private suspend fun stop(reply: Job) = withContext(NonCancellable) {
        reply.cancel()
        if (withTimeoutOrNull(STOP_TIME_LIMIT) { reply.join() } == null) closeWhenEnded(reply)
    }

    private fun closeWhenEnded(reply: Job) {
        hungReply = reply
        scope.launch {
            reply.join()
            close()
        }
    }

    private fun scheduleIdleClose() {
        if (loadedEngine == null) return
        idleClose = scope.launch {
            delay(IDLE_TIME_BEFORE_CLOSE)
            mutex.withLock { closeLoadedEngine() }
        }
    }

    private suspend fun loadPickedModel(settings: EngineSettings, firstBackend: Backend): SessionLoadResult {
        if (isHung) return SessionLoadResult.Failed(FailureReason.ENGINE_HUNG, ENGINE_HUNG_DETAIL)
        val modelFile = modelRepository.pickedFile()
        val loaded = loadedEngine
        if (loaded != null && loaded.modelFile == modelFile && loaded.settings == settings) {
            return loaded.toResult(wasAlreadyLoaded = true)
        }
        closeLoadedEngine()
        if (modelFile == null) return SessionLoadResult.Failed(FailureReason.MODEL_MISSING, "No model is ready.")
        return loadEngine(modelFile, settings, firstBackend)
    }

    private suspend fun loadEngine(
        modelFile: ModelFile,
        settings: EngineSettings,
        firstBackend: Backend,
    ): SessionLoadResult = withContext(NonCancellable) {
        when (val load = engine.load(modelFile, settings, firstBackend)) {
            is EngineLoadResult.Failed -> SessionLoadResult.Failed(load.reason, load.detail)

            is EngineLoadResult.Loaded -> {
                val loaded = LoadedEngine(modelFile, settings, load)
                loadedEngine = loaded
                loaded.toResult(wasAlreadyLoaded = false)
            }
        }
    }

    private suspend fun closeBeforeIdle() {
        idleClose?.cancel()
        closeLoadedEngine()
    }

    private suspend fun closeLoadedEngine() {
        if (loadedEngine == null || isHung) return
        withContext(NonCancellable) {
            engine.close()
            loadedEngine = null
        }
    }
}

sealed interface SessionLoadResult {
    data class Loaded(
        val modelFile: ModelFile,
        val backend: Backend,
        val gpuError: String?,
        val wasAlreadyLoaded: Boolean,
    ) : SessionLoadResult

    data class Failed(val reason: FailureReason, val detail: String) : SessionLoadResult
}

private class LoadedEngine(
    val modelFile: ModelFile,
    val settings: EngineSettings,
    private val load: EngineLoadResult.Loaded,
) {
    fun holds(id: ModelId) = modelFile.info.id == id

    fun toResult(wasAlreadyLoaded: Boolean) =
        SessionLoadResult.Loaded(modelFile, load.backend, load.gpuError, wasAlreadyLoaded)
}
