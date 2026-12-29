package dev.taiphuong.motif.core.database.gate

import dev.taiphuong.motif.core.database.passphrase.PassphraseStore
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okio.FileSystem
import okio.IOException
import okio.Path
import okio.Path.Companion.toPath
import okio.SYSTEM

private val sideFileEndings = listOf("-wal", "-shm", "-journal")

internal class EncryptedDatabaseGate(
    private val databaseFile: () -> Path,
    private val passphrase: PassphraseStore,
    private val fileCheck: DatabaseFileCheck,
    private val dispatcher: CoroutineDispatcher,
) : DatabaseGate {
    private val mutex = Mutex()
    private val files = FileSystem.SYSTEM

    override suspend fun open(): DatabaseOpenResult = oneAtATime { tryToOpen() }

    override suspend fun startFresh() = oneAtATime {
        deleteDatabase()
        passphrase.delete()
    }

    private suspend fun tryToOpen(): DatabaseOpenResult {
        val file = databaseFile()
        if (files.exists(file) && !passphrase.exists()) return DatabaseOpenResult.Unreadable
        if (passphrase.readOrCreate() == null) return DatabaseOpenResult.Unreadable
        file.parent?.let { folder -> goOnWhenItFails { files.createDirectories(folder) } }
        return if (fileCheck.canRead()) DatabaseOpenResult.Ready else DatabaseOpenResult.Unreadable
    }

    private fun deleteDatabase() {
        val file = databaseFile()
        goOnWhenItFails { files.delete(file) }
        sideFileEndings.forEach { ending -> goOnWhenItFails { files.delete("$file$ending".toPath()) } }
    }

    private fun goOnWhenItFails(fileWork: () -> Unit) = try {
        fileWork()
    } catch (_: IOException) {
    }

    private suspend fun <T> oneAtATime(block: suspend () -> T): T =
        withContext(dispatcher) { mutex.withLock { block() } }
}
