package dev.taiphuong.motif.domain.design.repository

sealed interface FeedWriteResult {
    data object Written : FeedWriteResult

    data object Failed : FeedWriteResult
}
