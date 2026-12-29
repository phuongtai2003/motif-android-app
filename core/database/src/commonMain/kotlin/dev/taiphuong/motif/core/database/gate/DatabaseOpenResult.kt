package dev.taiphuong.motif.core.database.gate

sealed interface DatabaseOpenResult {
    data object Ready : DatabaseOpenResult
    data object Unreadable : DatabaseOpenResult
}
