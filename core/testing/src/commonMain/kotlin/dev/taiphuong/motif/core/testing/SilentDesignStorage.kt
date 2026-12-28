package dev.taiphuong.motif

import dev.taiphuong.motif.core.testing.FakeDesignStorage
import dev.taiphuong.motif.domain.design.DesignStorage
import dev.taiphuong.motif.domain.design.DesignStorageState
import kotlinx.coroutines.awaitCancellation

internal class SilentDesignStorage : DesignStorage by FakeDesignStorage() {
    override suspend fun open(): DesignStorageState = awaitCancellation()
}
