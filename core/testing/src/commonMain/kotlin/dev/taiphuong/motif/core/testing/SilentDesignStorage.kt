package dev.taiphuong.motif.core.testing

import dev.taiphuong.motif.domain.design.DesignStorage
import dev.taiphuong.motif.domain.design.DesignStorageState
import kotlinx.coroutines.awaitCancellation

class SilentDesignStorage : DesignStorage by FakeDesignStorage() {
    override suspend fun open(): DesignStorageState = awaitCancellation()
}
