package dev.taiphuong.motif.data.generation

import dev.taiphuong.motif.domain.generation.ModelFile
import dev.taiphuong.motif.domain.generation.ModelId
import dev.taiphuong.motif.domain.generation.ModelInfo
import dev.taiphuong.motif.domain.generation.ModelItem
import dev.taiphuong.motif.domain.generation.ModelPickResult
import dev.taiphuong.motif.domain.generation.ModelRepository
import dev.taiphuong.motif.domain.generation.ModelState
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

@Singleton
internal class HuggingFaceModelRepository @Inject constructor(
    private val catalog: ModelCatalog,
    private val files: ModelFiles,
    private val choiceStore: ModelChoiceStore,
) : ModelRepository {
    private val pickLock = Mutex()
    private var storedPick: StoredPick? = null
    private val savedPickCount = MutableStateFlow(0)

    override val models: Flow<List<ModelItem>> = savedPickCount.map { readModels() }

    override suspend fun pick(id: ModelId): ModelPickResult = withPickLock {
        when {
            readyFiles().none { it.info.id == id } -> ModelPickResult.NotReady

            !savePick(id) -> ModelPickResult.NotSaved

            else -> {
                savedPickCount.update { it + 1 }
                ModelPickResult.Picked
            }
        }
    }

    override suspend fun pickedFile(): ModelFile? = withPickLock { keepOrReplacePick(readyFiles()) }

    private suspend fun readModels(): List<ModelItem> = withPickLock {
        val readyFiles = readyFiles()
        val readyModels = readyFiles.map { it.info }
        val pickedModel = keepOrReplacePick(readyFiles)?.info
        catalog.models.map { info ->
            ModelItem(
                info = info,
                state = if (info in readyModels) ModelState.Ready else notInstalled(info),
                isPicked = info == pickedModel,
            )
        }
    }

    private fun notInstalled(info: ModelInfo) = ModelState.NotInstalled(files.partialBytes(info))

    private fun readyFiles(): List<ModelFile> = catalog.models.mapNotNull { info ->
        files.readyFile(info)?.let { ModelFile(info, it.path) }
    }

    private suspend fun keepOrReplacePick(readyFiles: List<ModelFile>): ModelFile? {
        val pickedId = readStoredPick().id
        return readyFiles.find { it.info.id == pickedId }
            ?: readyFiles.firstOrNull()?.also { savePick(it.info.id) }
    }

    private suspend fun readStoredPick(): StoredPick =
        storedPick ?: StoredPick(choiceStore.readPick()).also { storedPick = it }

    private suspend fun savePick(id: ModelId): Boolean {
        val isSaved = choiceStore.savePick(id)
        if (isSaved) storedPick = StoredPick(id)
        return isSaved
    }

    private suspend fun <T> withPickLock(block: suspend () -> T): T =
        withContext(Dispatchers.IO) { pickLock.withLock { block() } }
}

private data class StoredPick(val id: ModelId?)
