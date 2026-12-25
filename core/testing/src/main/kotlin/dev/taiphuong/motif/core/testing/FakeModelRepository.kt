package dev.taiphuong.motif.core.testing

import dev.taiphuong.motif.domain.generation.ModelDownloadResult
import dev.taiphuong.motif.domain.generation.ModelFile
import dev.taiphuong.motif.domain.generation.ModelId
import dev.taiphuong.motif.domain.generation.ModelInfo
import dev.taiphuong.motif.domain.generation.ModelItem
import dev.taiphuong.motif.domain.generation.ModelPickResult
import dev.taiphuong.motif.domain.generation.ModelRepository
import dev.taiphuong.motif.domain.generation.ModelState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakeModelRepository(
    var readyModels: List<ModelInfo> = listOf(smallModel),
    pickedModel: ModelInfo? = readyModels.firstOrNull(),
    var pickResult: ModelPickResult = ModelPickResult.Picked,
    var downloadResult: ModelDownloadResult = ModelDownloadResult.Started,
    var memoryGb: Int = 12,
) : ModelRepository {
    private val pickedId = MutableStateFlow(pickedModel?.id)

    val requestedPicks = mutableListOf<ModelId>()
    val requestedDownloads = mutableListOf<ModelId>()
    val requestedStops = mutableListOf<ModelId>()
    val requestedDeletes = mutableListOf<ModelId>()

    override val models: Flow<List<ModelItem>> = pickedId.map { listOf(smallModel, largeModel).map(::modelItem) }

    override suspend fun pick(id: ModelId): ModelPickResult {
        requestedPicks += id
        if (pickResult == ModelPickResult.Picked) pickedId.update { id }
        return pickResult
    }

    override suspend fun pickedFile(): ModelFile? =
        pickedReadyModel()?.let { ModelFile(it, path = "/models/${it.fileName}") }

    override suspend fun download(id: ModelId): ModelDownloadResult {
        requestedDownloads += id
        return downloadResult
    }

    override suspend fun stop(id: ModelId) {
        requestedStops += id
    }

    override suspend fun delete(id: ModelId) {
        requestedDeletes += id
    }

    override fun phoneMemoryGb(): Int = memoryGb

    private fun modelItem(info: ModelInfo) = ModelItem(
        info = info,
        state = if (info in readyModels) ModelState.Ready else ModelState.NotInstalled(),
        isPicked = info == pickedReadyModel(),
    )

    private fun pickedReadyModel(): ModelInfo? = readyModels.find { it.id == pickedId.value }
}
