package dev.taiphuong.motif.core.database

sealed interface DatabaseOpenResult {
    data object Ready : DatabaseOpenResult
    data object Unreadable : DatabaseOpenResult
}
