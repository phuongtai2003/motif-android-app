package dev.taiphuong.motif.data.design

import dev.taiphuong.motif.core.database.DatabaseGate
import dev.taiphuong.motif.core.database.DatabaseOpenResult
import dev.taiphuong.motif.domain.design.DesignStorage
import dev.taiphuong.motif.domain.design.DesignStorageState
import javax.inject.Inject

internal class EncryptedDesignStorage @Inject constructor(private val gate: DatabaseGate) : DesignStorage {
    override suspend fun open(): DesignStorageState = when (gate.open()) {
        DatabaseOpenResult.Ready -> DesignStorageState.Ready
        DatabaseOpenResult.Unreadable -> DesignStorageState.Unreadable
    }

    override suspend fun startFresh(): DesignStorageState {
        gate.startFresh()
        return open()
    }
}
