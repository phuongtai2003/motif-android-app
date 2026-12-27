package dev.taiphuong.motif.core.database

interface DatabaseGate {
    suspend fun open(): DatabaseOpenResult
    suspend fun startFresh()
}
