package dev.taiphuong.motif.domain.design.usecase

import dev.taiphuong.motif.domain.design.repository.CollectionRepository
import dev.taiphuong.motif.domain.design.repository.CollectionWriteResult
import dev.taiphuong.motif.domain.design.rule.CollectionNameCheck
import dev.taiphuong.motif.domain.design.rule.checkCollectionName
import kotlinx.coroutines.flow.first

class CreateCollection(private val collectionRepository: CollectionRepository) {
    suspend operator fun invoke(typedName: String): CollectionWriteResult {
        val otherNames = collectionRepository.observeCollections().first().map { it.name }
        return when (val check = checkCollectionName(typedName, otherNames)) {
            is CollectionNameCheck.Good -> collectionRepository.create(check.name)
            is CollectionNameCheck.Refused -> CollectionWriteResult.NameRefused(check.problem)
        }
    }
}
