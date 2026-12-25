package dev.taiphuong.motif.domain.generation

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

@Singleton
class ModelSession @Inject constructor(
    private val engine: ModelEngine,
    private val modelRepository: ModelRepository,
) {
    private val mutex = Mutex()
    private var loadedEngine: LoadedEngine? = null

    suspend fun load(settings: EngineSettings): SessionLoadResult = mutex.withLock { loadPickedModel(settings) }

    suspend fun reply(settings: EngineSettings, prompt: String, seed: Int, jsonSchema: String? = null): EngineReply =
        mutex.withLock {
            when (val load = loadPickedModel(settings)) {
                is SessionLoadResult.Failed -> EngineReply.Failed(load.reason, load.detail)
                is SessionLoadResult.Loaded -> engine.reply(prompt, seed, jsonSchema)
            }
        }

    suspend fun close() = mutex.withLock { closeLoadedEngine() }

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
    fun toResult(wasAlreadyLoaded: Boolean) =
        SessionLoadResult.Loaded(modelFile, load.backend, load.gpuError, wasAlreadyLoaded)
}
