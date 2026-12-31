package dev.taiphuong.motif.domain.generation.repository

import dev.taiphuong.motif.domain.generation.model.ModelFile
import dev.taiphuong.motif.domain.generation.model.ModelId
import dev.taiphuong.motif.domain.generation.model.ModelInfo
import kotlinx.coroutines.flow.Flow

interface ModelRepository {
    val models: Flow<List<ModelItem>>
    val isModelChoiceAnswered: Flow<Boolean>

    suspend fun answerModelChoice()

    suspend fun pick(id: ModelId): ModelPickResult

    suspend fun pickedFile(): ModelFile?

    suspend fun download(id: ModelId): ModelDownloadResult

    suspend fun stop(id: ModelId)

    suspend fun resumeDownloads()

    suspend fun delete(id: ModelId)

    fun phoneMemoryGb(): Int
}

suspend fun ModelRepository.canArrange(): Boolean = pickedFile()?.info?.canArrange == true

data class ModelItem(
    val info: ModelInfo,
    val state: ModelState,
    val isPicked: Boolean,
    val isRecommended: Boolean = false,
)

fun List<ModelItem>.canArrange(): Boolean =
    any { it.isPicked && it.state == ModelState.Ready && it.info.canArrange }

sealed interface ModelState {
    data class NotInstalled(val savedBytes: Long = 0) : ModelState

    data class WaitingForWifi(val savedBytes: Long) : ModelState

    data class Downloading(val savedBytes: Long) : ModelState

    data object Checking : ModelState

    data object Ready : ModelState

    data class Failed(val reason: DownloadFailure, val savedBytes: Long) : ModelState
}

sealed interface DownloadFailure {
    data class NoSpace(val missingBytes: Long) : DownloadFailure

    data object NoAccess : DownloadFailure

    data object CheckFailed : DownloadFailure

    data object Other : DownloadFailure
}

sealed interface ModelPickResult {
    data object Picked : ModelPickResult

    data object NotReady : ModelPickResult

    data object NotSaved : ModelPickResult
}

sealed interface ModelDownloadResult {
    data object Started : ModelDownloadResult

    data object NoSpace : ModelDownloadResult

    data object OtherDownloadActive : ModelDownloadResult

    data object NotNeeded : ModelDownloadResult
}
