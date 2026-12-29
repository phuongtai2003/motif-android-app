package dev.taiphuong.motif.data.design.repository

import dev.taiphuong.motif.core.database.gate.DatabaseGate
import dev.taiphuong.motif.core.database.gate.DatabaseOpenResult
import dev.taiphuong.motif.domain.design.repository.DesignStorageState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest

class EncryptedDesignStorageTest {
    private val gate = FakeDatabaseGate()
    private val storage = EncryptedDesignStorage(gate)

    @Test
    fun `a new database is opened and nothing else is done with it`() = runTest {
        assertEquals(DesignStorageState.Ready, storage.open())
        assertEquals(listOf("open"), gate.calls)
    }

    @Test
    fun `an unreadable database makes the storage unreadable and nothing is deleted`() = runTest {
        gate.result = DatabaseOpenResult.Unreadable

        assertEquals(DesignStorageState.Unreadable, storage.open())
        assertEquals(listOf("open"), gate.calls)
    }

    @Test
    fun `starting fresh deletes the database and only opens the new one`() = runTest {
        gate.result = DatabaseOpenResult.Unreadable

        assertEquals(DesignStorageState.Ready, storage.startFresh())
        assertEquals(listOf("startFresh", "open"), gate.calls)
    }

    @Test
    fun `starting fresh after the storage was opened deletes nothing`() = runTest {
        storage.open()

        assertEquals(DesignStorageState.Ready, storage.startFresh())
        assertEquals(listOf("open"), gate.calls)
    }

    @Test
    fun `a second fresh start keeps what the first one opened`() = runTest {
        gate.result = DatabaseOpenResult.Unreadable
        storage.open()
        storage.startFresh()

        assertEquals(DesignStorageState.Ready, storage.startFresh())
        assertEquals(listOf("open", "startFresh", "open"), gate.calls)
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
