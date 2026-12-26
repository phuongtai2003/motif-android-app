package dev.taiphuong.motif.domain.design.usecase

import dev.taiphuong.motif.core.model.CollectionId
import dev.taiphuong.motif.domain.design.CollectionNameCheck
import dev.taiphuong.motif.domain.design.CollectionRepository
import dev.taiphuong.motif.domain.design.CollectionWriteResult
import dev.taiphuong.motif.domain.design.checkCollectionName
import javax.inject.Inject
import kotlinx.coroutines.flow.first

class RenameCollection @Inject constructor(private val collectionRepository: CollectionRepository) {
    suspend operator fun invoke(id: CollectionId, typedName: String): CollectionWriteResult {
        val otherNames = collectionRepository.observeCollections().first().filter { it.id != id }.map { it.name }
        return when (val check = checkCollectionName(typedName, otherNames)) {
            is CollectionNameCheck.Good -> collectionRepository.rename(id, check.name)
            is CollectionNameCheck.Refused -> CollectionWriteResult.NameRefused(check.problem)
        }
    }
}
