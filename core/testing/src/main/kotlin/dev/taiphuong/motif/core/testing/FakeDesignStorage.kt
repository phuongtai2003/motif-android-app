package dev.taiphuong.motif.core.testing

import dev.taiphuong.motif.domain.design.DesignStorage
import dev.taiphuong.motif.domain.design.DesignStorageState
import kotlinx.coroutines.delay

class FakeDesignStorage(private var state: DesignStorageState = DesignStorageState.Ready) : DesignStorage {
    var startFreshMillis = 0L
    var startFreshCount = 0
        private set

    override suspend fun open(): DesignStorageState = state

    override suspend fun startFresh(): DesignStorageState {
        startFreshCount++
        delay(startFreshMillis)
        state = DesignStorageState.Ready
        return state
    }
}
