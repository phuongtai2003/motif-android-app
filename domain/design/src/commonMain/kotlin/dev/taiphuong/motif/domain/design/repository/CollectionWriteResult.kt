package dev.taiphuong.motif.domain.design.repository

import dev.taiphuong.motif.core.model.CollectionId
import dev.taiphuong.motif.domain.design.rule.CollectionNameProblem

sealed interface CollectionWriteResult {
    data class Written(val id: CollectionId) : CollectionWriteResult

    data class NameRefused(val problem: CollectionNameProblem) : CollectionWriteResult

    data object Failed : CollectionWriteResult
}
