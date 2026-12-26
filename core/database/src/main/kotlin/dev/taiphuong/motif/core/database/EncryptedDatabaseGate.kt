package dev.taiphuong.motif.core.database

import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

private val sideFileEndings = listOf("-wal", "-shm", "-journal")

internal class EncryptedDatabaseGate(
    private val databaseFile: () -> File,
    private val passphrase: DatabasePassphrase,
    private val fileCheck: DatabaseFileCheck,
) : DatabaseGate {
    private val mutex = Mutex()

    override suspend fun open(): DatabaseOpenResult = oneAtATime { tryToOpen() }

    override suspend fun startFresh() = oneAtATime {
        deleteDatabase()
        passphrase.delete()
    }

    private fun tryToOpen(): DatabaseOpenResult {
        val file = databaseFile()
        if (file.exists() && !passphrase.exists()) return DatabaseOpenResult.Unreadable
        val key = passphrase.readOrCreate() ?: return DatabaseOpenResult.Unreadable
        file.parentFile?.mkdirs()
        return if (fileCheck.canRead(file, key)) DatabaseOpenResult.Ready else DatabaseOpenResult.Unreadable
    }

    private fun deleteDatabase() {
        val file = databaseFile()
        file.delete()
        sideFileEndings.forEach { file.resolveSibling(file.name + it).delete() }
    }

    private suspend fun <T> oneAtATime(block: () -> T): T =
        withContext(Dispatchers.IO) { mutex.withLock { block() } }
}
