package dev.taiphuong.motif.core.database.gate

interface DatabaseGate {
    suspend fun open(): DatabaseOpenResult
    suspend fun startFresh()
}
