package dev.taiphuong.motif.domain.generation.usecase

import dev.taiphuong.motif.domain.generation.engine.ModelSession
import dev.taiphuong.motif.domain.generation.model.ModelId
import dev.taiphuong.motif.domain.generation.repository.ModelPickResult
import dev.taiphuong.motif.domain.generation.repository.ModelRepository

class PickModel(private val modelRepository: ModelRepository, private val session: ModelSession) {
    suspend operator fun invoke(id: ModelId): ModelPickResult {
        val result = modelRepository.pick(id)
        if (result == ModelPickResult.Picked) session.close()
        return result
    }
}
