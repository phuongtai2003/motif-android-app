package dev.taiphuong.motif.domain.design

import dev.taiphuong.motif.core.model.CollectionId

sealed interface CollectionWriteResult {
    data class Written(val id: CollectionId) : CollectionWriteResult

    data class NameRefused(val problem: CollectionNameProblem) : CollectionWriteResult

    data object Failed : CollectionWriteResult
}
