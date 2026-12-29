package dev.taiphuong.motif.core.testing.fake

import dev.taiphuong.motif.domain.design.repository.DesignStorage
import dev.taiphuong.motif.domain.design.repository.DesignStorageState
import kotlinx.coroutines.delay

class FakeDesignStorage(var state: DesignStorageState = DesignStorageState.Ready) : DesignStorage {
    var openMillis = 0L
    var openCount = 0
        private set
    var startFreshMillis = 0L
    var startFreshCount = 0
        private set

    override suspend fun open(): DesignStorageState {
        openCount++
        delay(openMillis)
        return state
    }

    override suspend fun startFresh(): DesignStorageState {
        startFreshCount++
        delay(startFreshMillis)
        state = DesignStorageState.Ready
        return state
    }
}
