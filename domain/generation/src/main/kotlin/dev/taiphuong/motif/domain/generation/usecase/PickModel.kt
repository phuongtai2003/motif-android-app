package dev.taiphuong.motif.domain.generation.usecase

import dev.taiphuong.motif.domain.generation.ModelId
import dev.taiphuong.motif.domain.generation.ModelPickResult
import dev.taiphuong.motif.domain.generation.ModelRepository
import dev.taiphuong.motif.domain.generation.ModelSession
import javax.inject.Inject

class PickModel @Inject constructor(private val modelRepository: ModelRepository, private val session: ModelSession) {
    suspend operator fun invoke(id: ModelId): ModelPickResult {
        val result = modelRepository.pick(id)
        if (result == ModelPickResult.Picked) session.close()
        return result
    }
}
