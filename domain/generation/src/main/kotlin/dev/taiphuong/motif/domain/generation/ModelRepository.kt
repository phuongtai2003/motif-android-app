package dev.taiphuong.motif.domain.generation

import kotlinx.coroutines.flow.Flow

interface ModelRepository {
    val models: Flow<List<ModelItem>>

    suspend fun pick(id: ModelId): ModelPickResult

    suspend fun pickedFile(): ModelFile?
}

data class ModelItem(val info: ModelInfo, val state: ModelState, val isPicked: Boolean)

sealed interface ModelState {
    data object NotInstalled : ModelState

    data object Ready : ModelState
}

sealed interface ModelPickResult {
    data object Picked : ModelPickResult

    data object NotReady : ModelPickResult

    data object NotSaved : ModelPickResult
}
