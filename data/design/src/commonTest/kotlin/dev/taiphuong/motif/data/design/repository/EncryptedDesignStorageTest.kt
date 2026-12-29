package dev.taiphuong.motif.data.design.repository

import dev.taiphuong.motif.core.database.gate.DatabaseGate
import dev.taiphuong.motif.core.database.gate.DatabaseOpenResult
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.data.design.mapper.toDesign
import dev.taiphuong.motif.data.design.readManifests
import dev.taiphuong.motif.domain.design.repository.DesignStorageState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.test.runTest

private const val NOW = 1_800_000_000_000

class EncryptedDesignStorageTest {
    private val gate = FakeDatabaseGate()
    private val designDao = FakeDesignDao()
    private val storage =
        EncryptedDesignStorage(gate, designDao, FakeTemplateRepository(readManifests()), currentTimeMillis = { NOW })

    @Test
    fun `an open gate makes the storage ready`() = runTest {
        assertEquals(DesignStorageState.Ready, storage.open())
    }

    @Test
    fun `an unreadable database makes the storage unreadable and nothing is deleted or written`() = runTest {
        gate.result = DatabaseOpenResult.Unreadable

        assertEquals(DesignStorageState.Unreadable, storage.open())
        assertEquals(listOf("open"), gate.calls)
        assertEquals(emptyList(), designDao.rows)
    }

    @Test
    fun `starting fresh opens the storage again`() = runTest {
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

    @Test
    fun `the first open puts in the sample designs in their order`() = runTest {
        storage.open()

        assertEquals(sampleRecipes, designDao.rows.map { it.toDesign()?.recipe })
        assertEquals((0L..9L).toList(), designDao.rows.map { it.position })
        assertEquals(1, designDao.insertCalls)
    }

    @Test
    fun `a sample design is in feed 1 with its source and the time of the insert`() = runTest {
        storage.open()

        assertEquals(setOf<Long?>(1L), designDao.rows.map { it.feedId }.toSet())
        assertEquals(setOf("SAMPLE"), designDao.rows.map { it.source }.toSet())
        assertEquals(setOf(NOW), designDao.rows.map { it.createdAt }.toSet())
    }

    @Test
    fun `a sample design has the component type of its template`() = runTest {
        storage.open()

        assertEquals(
            readManifests().associate { it.id to it.type.name },
            designDao.rows.associate { it.templateId to it.componentType },
        )
    }

    @Test
    fun `a second open adds nothing`() = runTest {
        storage.open()

        storage.open()

        assertEquals(10, designDao.rows.size)
    }

    @Test
    fun `two opens at the same time put the sample designs in once`() = runTest {
        listOf(async { storage.open() }, async { storage.open() }).awaitAll()

        assertEquals(10, designDao.rows.size)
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
