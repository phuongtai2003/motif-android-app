package dev.taiphuong.motif.core.testing.fake

import dev.taiphuong.motif.domain.design.repository.DesignStorage
import dev.taiphuong.motif.domain.design.repository.DesignStorageState
import kotlinx.coroutines.awaitCancellation

class SilentDesignStorage : DesignStorage by FakeDesignStorage() {
    override suspend fun open(): DesignStorageState = awaitCancellation()
}
