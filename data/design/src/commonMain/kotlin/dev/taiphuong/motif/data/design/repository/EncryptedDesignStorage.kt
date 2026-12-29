package dev.taiphuong.motif.data.design.repository

import dev.taiphuong.motif.core.database.gate.DatabaseGate
import dev.taiphuong.motif.core.database.gate.DatabaseOpenResult
import dev.taiphuong.motif.domain.design.repository.DesignStorage
import dev.taiphuong.motif.domain.design.repository.DesignStorageState
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal class EncryptedDesignStorage(private val gate: DatabaseGate) : DesignStorage {
    private val mutex = Mutex()
    private var wasOpened = false

    override suspend fun open(): DesignStorageState = mutex.withLock { openGate() }

    override suspend fun startFresh(): DesignStorageState = mutex.withLock {
        if (wasOpened) {
            DesignStorageState.Ready
        } else {
            gate.startFresh()
            openGate()
        }
    }

    private suspend fun openGate(): DesignStorageState = when (gate.open()) {
        DatabaseOpenResult.Ready -> {
            wasOpened = true
            DesignStorageState.Ready
        }

        DatabaseOpenResult.Unreadable -> DesignStorageState.Unreadable
    }
}
