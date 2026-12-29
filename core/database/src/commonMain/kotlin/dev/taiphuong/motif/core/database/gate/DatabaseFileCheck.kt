package dev.taiphuong.motif.core.database.gate

internal fun interface DatabaseFileCheck {
    suspend fun canRead(): Boolean
}
