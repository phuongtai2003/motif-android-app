package dev.taiphuong.motif.domain.settings

sealed interface AppearanceSaveResult {
    data object Saved : AppearanceSaveResult

    data object Failed : AppearanceSaveResult
}
