package dev.taiphuong.motif.domain.taste.repository

sealed interface TasteWriteResult {
    data object Written : TasteWriteResult

    data object Failed : TasteWriteResult
}
