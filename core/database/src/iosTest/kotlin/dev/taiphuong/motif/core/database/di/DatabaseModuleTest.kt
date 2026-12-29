package dev.taiphuong.motif.core.database.di

import dev.taiphuong.motif.core.database.MotifDatabase
import dev.taiphuong.motif.core.database.gate.DatabaseFiles
import dev.taiphuong.motif.core.database.gate.DatabaseGate
import dev.taiphuong.motif.core.database.newTestFolder
import dev.taiphuong.motif.core.database.passphrase.PassphraseStore
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertSame
import okio.FileSystem
import org.koin.dsl.koinApplication
import org.koin.dsl.module

class DatabaseModuleTest {
    private val folder = newTestFolder()
    private val testFilesModule = module { factory { DatabaseFiles(folder) } }
    private val application = koinApplication { modules(databaseModule, testFilesModule) }
    private val koin = application.koin

    @AfterTest
    fun closeKoinAndDeleteFolder() {
        application.close()
        FileSystem.SYSTEM.deleteRecursively(folder)
    }

    @Test
    fun `the passphrase is one instance`() {
        assertSame(koin.get<PassphraseStore>(), koin.get<PassphraseStore>())
    }

    @Test
    fun `the gate is one instance`() {
        assertSame(koin.get<DatabaseGate>(), koin.get<DatabaseGate>())
    }

    @Test
    fun `the database is one instance`() {
        assertSame(koin.get<MotifDatabase>(), koin.get<MotifDatabase>())
    }
}
