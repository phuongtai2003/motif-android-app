package dev.taiphuong.motif.core.testing.fake

import dev.taiphuong.motif.core.testing.fixture.largeModel
import dev.taiphuong.motif.core.testing.fixture.smallModel
import dev.taiphuong.motif.domain.generation.model.ModelFile
import dev.taiphuong.motif.domain.generation.model.ModelId
import dev.taiphuong.motif.domain.generation.model.ModelInfo
import dev.taiphuong.motif.domain.generation.model.recommendedFor
import dev.taiphuong.motif.domain.generation.repository.ModelDownloadResult
import dev.taiphuong.motif.domain.generation.repository.ModelItem
import dev.taiphuong.motif.domain.generation.repository.ModelPickResult
import dev.taiphuong.motif.domain.generation.repository.ModelRepository
import dev.taiphuong.motif.domain.generation.repository.ModelState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update

class FakeModelRepository(
    var readyModels: List<ModelInfo> = listOf(smallModel),
    pickedModel: ModelInfo? = readyModels.firstOrNull(),
    var pickResult: ModelPickResult = ModelPickResult.Picked,
    var downloadResult: ModelDownloadResult = ModelDownloadResult.Started,
    var memoryGb: Int = 12,
    private val allModels: List<ModelInfo> = listOf(smallModel, largeModel),
) : ModelRepository {
    private val pickedId = MutableStateFlow(pickedModel?.id)
    private val shownStates = MutableStateFlow(emptyMap<ModelId, ModelState>())

    override val isModelChoiceAnswered = MutableStateFlow(false)

    val requestedPicks = mutableListOf<ModelId>()
    val requestedDownloads = mutableListOf<ModelId>()
    val requestedStops = mutableListOf<ModelId>()
    val requestedDeletes = mutableListOf<ModelId>()
    var resumeDownloadsCount = 0
        private set

    override val models: Flow<List<ModelItem>> = combine(pickedId, shownStates) { _, _ -> allModels.map(::modelItem) }

    fun show(info: ModelInfo, state: ModelState) {
        shownStates.update { it + (info.id to state) }
    }

    override suspend fun answerModelChoice() {
        isModelChoiceAnswered.update { true }
    }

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

    override suspend fun resumeDownloads() {
        resumeDownloadsCount++
    }

    override suspend fun delete(id: ModelId) {
        requestedDeletes += id
    }

    override fun phoneMemoryGb(): Int = memoryGb

    private fun modelItem(info: ModelInfo) = ModelItem(
        info = info,
        state = stateOf(info),
        isPicked = info == pickedReadyModel(),
        isRecommended = info == allModels.recommendedFor(memoryGb),
    )

    private fun stateOf(info: ModelInfo): ModelState = shownStates.value[info.id] ?: defaultStateOf(info)

    private fun defaultStateOf(info: ModelInfo): ModelState =
        if (info in readyModels) ModelState.Ready else ModelState.NotInstalled()

    private fun pickedReadyModel(): ModelInfo? =
        allModels.find { it.id == pickedId.value && stateOf(it) == ModelState.Ready }
}
