package dev.taiphuong.motif.domain.design.repository

interface DesignStorage {
    suspend fun open(): DesignStorageState
    suspend fun startFresh(): DesignStorageState
}

sealed interface DesignStorageState {
    data object Ready : DesignStorageState
    data object Unreadable : DesignStorageState
}
