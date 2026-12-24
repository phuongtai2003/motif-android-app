package dev.taiphuong.motif.data.generation

import dev.taiphuong.motif.domain.generation.DownloadFailure
import dev.taiphuong.motif.domain.generation.ModelDownloadResult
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
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

@Singleton
internal class HuggingFaceModelRepository @Inject constructor(
    private val catalog: ModelCatalog,
    private val files: ModelFiles,
    private val choiceStore: ModelChoiceStore,
    private val space: DownloadSpace,
    private val jobs: DownloadJobs,
    private val failures: DownloadFailures,
    private val phoneMemory: PhoneMemory,
) : ModelRepository {
    private val pickLock = Mutex()
    private val downloadLock = Mutex()
    private var storedPick: StoredPick? = null
    private val savedPickCount = MutableStateFlow(0)

    override val models: Flow<List<ModelItem>> =
        combine(savedPickCount, jobStates(), failures.byModel) { _, jobStates, failuresByModel ->
            readModels(jobStates, failuresByModel)
        }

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

    override suspend fun download(id: ModelId): ModelDownloadResult = withContext(Dispatchers.IO) {
        downloadLock.withLock {
            val info = catalog.models.find { it.id == id }
            when {
                info == null || files.readyFile(info) != null -> ModelDownloadResult.NotNeeded
                isOtherDownloadActive(id) -> ModelDownloadResult.OtherDownloadActive
                else -> startIfSpaceIsEnough(info)
            }
        }
    }

    override suspend fun stop(id: ModelId) = jobs.stop(id)

    override fun phoneMemoryGb(): Int = phoneMemory.totalGb()

    private suspend fun isOtherDownloadActive(id: ModelId): Boolean =
        catalog.models.any { it.id != id && jobs.state(it.id).first() != DownloadJobState.Idle }

    private suspend fun startIfSpaceIsEnough(info: ModelInfo): ModelDownloadResult {
        val missingBytes = space.missingBytes(info, files.partialBytes(info))
        if (missingBytes > 0) {
            failures.report(info.id, DownloadFailure.NoSpace(missingBytes))
            return ModelDownloadResult.NoSpace
        }
        failures.forget(info.id)
        jobs.start(info.id)
        return ModelDownloadResult.Started
    }

    private fun jobStates(): Flow<Map<ModelId, DownloadJobState>> = flow {
        val ids = catalog.models.map { it.id }
        emitAll(combine(ids.map(jobs::state)) { states -> ids.zip(states).toMap() })
    }.flowOn(Dispatchers.IO)

    private suspend fun readModels(
        jobStates: Map<ModelId, DownloadJobState>,
        failuresByModel: Map<ModelId, DownloadFailure>,
    ): List<ModelItem> = withPickLock {
        val readyFiles = readyFiles()
        val readyModels = readyFiles.map { it.info }
        val pickedModel = keepOrReplacePick(readyFiles)?.info
        catalog.models.map { info ->
            val jobState = jobStates.getValue(info.id)
            val unfinishedState = jobState.toModelState(files.partialBytes(info), failuresByModel[info.id])
            ModelItem(
                info = info,
                state = if (info in readyModels) ModelState.Ready else unfinishedState,
                isPicked = info == pickedModel,
            )
        }
    }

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

internal fun DownloadJobState.toModelState(partialBytes: Long, failure: DownloadFailure?): ModelState = when (this) {
    DownloadJobState.Waiting -> ModelState.WaitingForWifi(partialBytes)

    is DownloadJobState.Transferring -> ModelState.Downloading(maxOf(savedBytes, partialBytes))

    DownloadJobState.Checking -> ModelState.Checking

    DownloadJobState.Idle -> failure?.let { ModelState.Failed(it, partialBytes) }
        ?: ModelState.NotInstalled(partialBytes)
}

private data class StoredPick(val id: ModelId?)
