package dev.taiphuong.motif.data.generation.repository

import dev.taiphuong.motif.data.generation.device.PhoneMemory
import dev.taiphuong.motif.data.generation.download.DownloadFailures
import dev.taiphuong.motif.data.generation.download.DownloadJobState
import dev.taiphuong.motif.data.generation.download.DownloadJobs
import dev.taiphuong.motif.data.generation.download.DownloadSpace
import dev.taiphuong.motif.data.generation.ioDispatcher
import dev.taiphuong.motif.data.generation.storage.ModelChoiceStore
import dev.taiphuong.motif.data.generation.storage.ModelFiles
import dev.taiphuong.motif.domain.generation.model.ModelFile
import dev.taiphuong.motif.domain.generation.model.ModelId
import dev.taiphuong.motif.domain.generation.model.ModelInfo
import dev.taiphuong.motif.domain.generation.model.recommendedFor
import dev.taiphuong.motif.domain.generation.repository.DownloadFailure
import dev.taiphuong.motif.domain.generation.repository.ModelDownloadResult
import dev.taiphuong.motif.domain.generation.repository.ModelItem
import dev.taiphuong.motif.domain.generation.repository.ModelPickResult
import dev.taiphuong.motif.domain.generation.repository.ModelRepository
import dev.taiphuong.motif.domain.generation.repository.ModelState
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

internal class HuggingFaceModelRepository(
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
    private val refreshCount = MutableStateFlow(0)

    override val models: Flow<List<ModelItem>> =
        combine(refreshCount, jobStates(), failures.byModel) { _, jobStates, failuresByModel ->
            readModels(jobStates, failuresByModel)
        }

    override val isModelChoiceAnswered: Flow<Boolean> = choiceStore.isAnswered

    override suspend fun answerModelChoice() = choiceStore.saveAnswer()

    override suspend fun pick(id: ModelId): ModelPickResult = withPickLock {
        when {
            readyFiles().none { it.info.id == id } -> ModelPickResult.NotReady

            !savePick(id) -> ModelPickResult.NotSaved

            else -> {
                refreshCount.update { it + 1 }
                ModelPickResult.Picked
            }
        }
    }

    override suspend fun pickedFile(): ModelFile? = withPickLock { keepOrReplacePick(readyFiles()) }

    override suspend fun download(id: ModelId): ModelDownloadResult = withDownloadLock {
        val info = findModel(id)
        when {
            info == null || files.readyFile(info) != null -> ModelDownloadResult.NotNeeded
            isOtherDownloadActive(id) -> ModelDownloadResult.OtherDownloadActive
            else -> startIfSpaceIsEnough(info)
        }
    }

    override suspend fun stop(id: ModelId) = jobs.stop(id)

    override suspend fun resumeDownloads() = withContext(ioDispatcher) {
        jobs.resumeCutOffDownloads()
    }

    override suspend fun delete(id: ModelId) = withDownloadLock {
        val info = findModel(id)
        if (info != null) deleteModel(info)
    }

    override fun phoneMemoryGb(): Int = phoneMemory.totalGb()

    private fun findModel(id: ModelId): ModelInfo? = catalog.models.find { it.id == id }

    private suspend fun deleteModel(info: ModelInfo) {
        jobs.stop(info.id)
        failures.forget(info.id)
        files.delete(info)
        refreshCount.update { it + 1 }
    }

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
    }.flowOn(ioDispatcher)

    private suspend fun readModels(
        jobStates: Map<ModelId, DownloadJobState>,
        failuresByModel: Map<ModelId, DownloadFailure>,
    ): List<ModelItem> = withPickLock {
        val readyFiles = readyFiles()
        val readyModels = readyFiles.map { it.info }
        val pickedModel = keepOrReplacePick(readyFiles)?.info
        val recommendedModel = catalog.models.recommendedFor(phoneMemoryGb())
        catalog.models.map { info ->
            val jobState = jobStates.getValue(info.id)
            val unfinishedState = jobState.toModelState(files.partialBytes(info), failuresByModel[info.id])
            ModelItem(
                info = info,
                state = if (info in readyModels) ModelState.Ready else unfinishedState,
                isPicked = info == pickedModel,
                isRecommended = info == recommendedModel,
            )
        }
    }

    private fun readyFiles(): List<ModelFile> = catalog.models.mapNotNull { info ->
        files.readyFile(info)?.let { ModelFile(info, it.toString()) }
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
        withContext(ioDispatcher) { pickLock.withLock { block() } }

    private suspend fun <T> withDownloadLock(block: suspend () -> T): T =
        withContext(ioDispatcher) { downloadLock.withLock { block() } }
}

internal fun DownloadJobState.toModelState(partialBytes: Long, failure: DownloadFailure?): ModelState = when (this) {
    DownloadJobState.Waiting -> ModelState.WaitingForWifi(partialBytes)

    is DownloadJobState.Transferring -> ModelState.Downloading(maxOf(savedBytes, partialBytes))

    DownloadJobState.Checking -> ModelState.Checking

    DownloadJobState.Idle -> failure?.let { ModelState.Failed(it, partialBytes) }
        ?: ModelState.NotInstalled(partialBytes)
}

private data class StoredPick(val id: ModelId?)
