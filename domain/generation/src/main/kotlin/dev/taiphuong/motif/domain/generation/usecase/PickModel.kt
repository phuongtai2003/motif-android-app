package dev.taiphuong.motif.domain.generation.usecase

import dev.taiphuong.motif.domain.generation.ModelEngine
import dev.taiphuong.motif.domain.generation.ModelId
import dev.taiphuong.motif.domain.generation.ModelPickResult
import dev.taiphuong.motif.domain.generation.ModelRepository
import javax.inject.Inject

class PickModel @Inject constructor(private val modelRepository: ModelRepository, private val engine: ModelEngine) {
    suspend operator fun invoke(id: ModelId): ModelPickResult {
        val result = modelRepository.pick(id)
        if (result == ModelPickResult.Picked) engine.close()
        return result
    }
}
