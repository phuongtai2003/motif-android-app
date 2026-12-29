package dev.taiphuong.motif.core.database.gate

import androidx.room3.Room
import dev.taiphuong.motif.core.database.MotifDatabase
import dev.taiphuong.motif.core.database.dao.designRow
import dev.taiphuong.motif.core.database.newTestFolder
import dev.taiphuong.motif.core.database.passphrase.FakePassphraseStore
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.test.runTest
import okio.ByteString
import okio.FileSystem

class EncryptedDatabaseGateOnIosTest {
    private val folder = newTestFolder()
    private val file = folder / "motif.db"
    private val passphrase = FakePassphraseStore()
    private val gate = EncryptedDatabaseGate({ file }, passphrase, WholeFileCheck(::openDatabase), Dispatchers.IO)

    @AfterTest
    fun deleteFolder() = FileSystem.SYSTEM.deleteRecursively(folder)

    @Test
    fun `a file without its passphrase is unreadable and keeps its bytes until a start fresh`() = runTest {
        writeDesign()
        val bytes = bytesOfFile()
        passphrase.stored = null

        assertEquals(DatabaseOpenResult.Unreadable, gate.open())
        assertEquals(bytes, bytesOfFile())
        assertFalse(passphrase.exists())

        assertStartFreshLeavesNothing()
    }

    @Test
    fun `a file with another passphrase is unreadable and keeps its bytes until a start fresh`() = runTest {
        writeDesign()
        val bytes = bytesOfFile()
        passphrase.stored = ByteArray(32) { 1 }

        assertEquals(DatabaseOpenResult.Unreadable, gate.open())
        assertEquals(bytes, bytesOfFile())

        assertStartFreshLeavesNothing()
    }

    private suspend fun assertStartFreshLeavesNothing() {
        gate.startFresh()

        assertFalse(FileSystem.SYSTEM.exists(file))
        assertFalse(passphrase.exists())
        assertEquals(DatabaseOpenResult.Ready, gate.open())
    }

    private suspend fun writeDesign() {
        assertEquals(DatabaseOpenResult.Ready, gate.open())
        val database = openDatabase()
        database.designDao().insert(designRow(title = "Kept"))
        database.close()
    }

    private fun openDatabase(): MotifDatabase = Room.databaseBuilder<MotifDatabase>(name = file.toString())
        .setDriver(EncryptedDriver(passphrase::read))
        .build()

    private fun bytesOfFile(): ByteString = FileSystem.SYSTEM.read(file) { readByteString() }
}
