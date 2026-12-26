package dev.taiphuong.motif.data.design

import dev.taiphuong.motif.core.database.DatabaseGate
import dev.taiphuong.motif.core.database.DatabaseOpenResult
import dev.taiphuong.motif.domain.design.DesignStorageState
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest
import org.junit.Test

class EncryptedDesignStorageTest {
    private val gate = FakeDatabaseGate()
    private val storage = EncryptedDesignStorage(gate)

    @Test
    fun `an open gate makes the storage ready`() = runTest {
        assertEquals(DesignStorageState.Ready, storage.open())
    }

    @Test
    fun `an unreadable database makes the storage unreadable, and nothing is deleted`() = runTest {
        gate.result = DatabaseOpenResult.Unreadable

        assertEquals(DesignStorageState.Unreadable, storage.open())
        assertEquals(listOf("open"), gate.calls)
    }

    @Test
    fun `starting fresh opens the storage again`() = runTest {
        gate.result = DatabaseOpenResult.Unreadable

        assertEquals(DesignStorageState.Ready, storage.startFresh())
        assertEquals(listOf("startFresh", "open"), gate.calls)
    }

    private class FakeDatabaseGate : DatabaseGate {
        var result: DatabaseOpenResult = DatabaseOpenResult.Ready
        val calls = mutableListOf<String>()

        override suspend fun open(): DatabaseOpenResult {
            calls += "open"
            return result
        }

        override suspend fun startFresh() {
            calls += "startFresh"
            result = DatabaseOpenResult.Ready
        }
    }
}
