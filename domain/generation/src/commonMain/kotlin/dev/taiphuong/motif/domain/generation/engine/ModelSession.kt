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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

private val IDLE_TIME_BEFORE_CLOSE = 60.seconds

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
    private var loadedEngine: LoadedEngine? = null
    private var idleClose: Job? = null

    suspend fun load(settings: EngineSettings): SessionLoadResult = runRequest { loadPickedModel(settings) }

    suspend fun reply(settings: EngineSettings, prompt: String, seed: Int, jsonSchema: String? = null): EngineReply =
        runRequest {
            when (val load = loadPickedModel(settings)) {
                is SessionLoadResult.Failed -> EngineReply.Failed(load.reason, load.detail)
                is SessionLoadResult.Loaded -> engine.reply(prompt, seed, jsonSchema)
            }
        }

    suspend fun close() = mutex.withLock { closeBeforeIdle() }

    fun closeAfterCurrentReply() {
        scope.launch { close() }
    }

    suspend fun <T> withModelClosed(id: ModelId, action: suspend () -> T): T = mutex.withLock {
        if (loadedEngine?.holds(id) == true) closeBeforeIdle()
        action()
    }

    private suspend fun <T> runRequest(request: suspend () -> T): T = mutex.withLock {
        idleClose?.cancel()
        try {
            request()
        } finally {
            scheduleIdleClose()
        }
    }

    private fun scheduleIdleClose() {
        if (loadedEngine == null) return
        idleClose = scope.launch {
            delay(IDLE_TIME_BEFORE_CLOSE)
            mutex.withLock { closeLoadedEngine() }
        }
    }

    private suspend fun loadPickedModel(settings: EngineSettings): SessionLoadResult {
        val modelFile = modelRepository.pickedFile()
        val loaded = loadedEngine
        if (loaded != null && loaded.modelFile == modelFile && loaded.settings == settings) {
            return loaded.toResult(wasAlreadyLoaded = true)
        }
        closeLoadedEngine()
        if (modelFile == null) return SessionLoadResult.Failed(FailureReason.MODEL_MISSING, "No model is ready.")
        return loadEngine(modelFile, settings)
    }

    private suspend fun loadEngine(modelFile: ModelFile, settings: EngineSettings): SessionLoadResult =
        withContext(NonCancellable) {
            when (val load = engine.load(modelFile, settings)) {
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
        if (loadedEngine == null) return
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
