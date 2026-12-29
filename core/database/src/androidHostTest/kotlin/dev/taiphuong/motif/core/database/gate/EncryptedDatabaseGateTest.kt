package dev.taiphuong.motif.core.database.gate

import dev.taiphuong.motif.core.database.passphrase.DatabasePassphrase
import dev.taiphuong.motif.core.database.passphrase.FakePassphraseCipher
import java.io.File
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import okio.Path.Companion.toOkioPath
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class EncryptedDatabaseGateTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val cipher = FakePassphraseCipher()
    private var fileIsReadable = true

    private lateinit var passphraseFile: File
    private lateinit var databaseFile: File
    private lateinit var gate: DatabaseGate

    @Before
    fun createGate() {
        passphraseFile = folder.root.resolve("database-passphrase")
        databaseFile = folder.root.resolve("motif.db")
        gate = EncryptedDatabaseGate(
            databaseFile = { databaseFile.toOkioPath() },
            passphrase = DatabasePassphrase({ folder.root }, cipher),
            fileCheck = { _, _ -> fileIsReadable },
            dispatcher = Dispatchers.IO,
        )
    }

    @Test
    fun `a first start is ready`() = runTest {
        assertEquals(DatabaseOpenResult.Ready, gate.open())
    }

    @Test
    fun `a database without its passphrase file is unreadable, and nothing changes`() = runTest {
        databaseFile.writeText("rows")

        assertEquals(DatabaseOpenResult.Unreadable, gate.open())
        assertEquals(listOf("motif.db"), folder.root.list()?.toList())
        assertEquals("rows", databaseFile.readText())
    }

    @Test
    fun `a passphrase file without a database is ready`() = runTest {
        gate.open()

        assertEquals(DatabaseOpenResult.Ready, gate.open())
    }

    @Test
    fun `a damaged passphrase file is unreadable, and nothing changes`() = runTest {
        val damaged = byteArrayOf(1, 2, 3)
        passphraseFile.writeBytes(damaged)
        databaseFile.writeText("rows")

        assertEquals(DatabaseOpenResult.Unreadable, gate.open())
        assertContentEquals(damaged, passphraseFile.readBytes())
        assertEquals("rows", databaseFile.readText())
    }

    @Test
    fun `a file that SQLCipher can't read is unreadable, and nothing changes`() = runTest {
        gate.open()
        val sealed = passphraseFile.readBytes()
        databaseFile.writeText("rows")
        fileIsReadable = false

        assertEquals(DatabaseOpenResult.Unreadable, gate.open())
        assertContentEquals(sealed, passphraseFile.readBytes())
        assertEquals("rows", databaseFile.readText())
    }

    @Test
    fun `a broken Keystore is unreadable`() = runTest {
        cipher.keystoreIsBroken = true

        assertEquals(DatabaseOpenResult.Unreadable, gate.open())
    }

    @Test
    fun `a first open makes the folder of the database`() = runTest {
        databaseFile = folder.root.resolve("databases/motif.db")

        gate.open()

        assertTrue(folder.root.resolve("databases").isDirectory)
    }

    @Test
    fun `starting fresh finishes when the key can't be deleted`() = runTest {
        gate.open()
        databaseFile.writeText("rows")
        cipher.keyCanBeDeleted = false

        gate.startFresh()

        assertEquals(emptyList(), folder.root.list()?.toList())
    }

    @Test
    fun `starting fresh deletes the database, the passphrase file and the key, and nothing else`() = runTest {
        gate.open()
        listOf("motif.db", "motif.db-wal", "motif.db-shm", "motif.db-journal", "settings").forEach {
            folder.root.resolve(it).writeText("content")
        }

        gate.startFresh()

        assertEquals(listOf("settings"), folder.root.list()?.toList())
        assertFalse(cipher.hasKey)
        assertEquals(DatabaseOpenResult.Ready, gate.open())
    }

    @Test
    fun `a start fresh that was cut after the first delete leaves a gate that is ready`() = runTest {
        gate.open()
        databaseFile.writeText("rows")
        databaseFile.delete()

        assertEquals(DatabaseOpenResult.Ready, gate.open())
    }
}
