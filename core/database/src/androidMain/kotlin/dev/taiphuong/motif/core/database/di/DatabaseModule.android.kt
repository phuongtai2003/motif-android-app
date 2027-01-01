package dev.taiphuong.motif.core.database.di

import androidx.room3.Room
import dev.taiphuong.motif.core.database.MotifDatabase
import dev.taiphuong.motif.core.database.gate.DatabaseFileCheck
import dev.taiphuong.motif.core.database.gate.DatabaseGate
import dev.taiphuong.motif.core.database.gate.EncryptedDatabaseGate
import dev.taiphuong.motif.core.database.gate.EncryptedDriver
import dev.taiphuong.motif.core.database.gate.WholeFileCheck
import dev.taiphuong.motif.core.database.passphrase.DatabasePassphrase
import dev.taiphuong.motif.core.database.passphrase.KeystorePassphraseCipher
import dev.taiphuong.motif.core.database.passphrase.PassphraseCipher
import dev.taiphuong.motif.core.database.passphrase.PassphraseStore
import kotlinx.coroutines.Dispatchers
import okio.Path.Companion.toOkioPath
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.core.scope.Scope
import org.koin.dsl.bind
import org.koin.dsl.module

private const val DATABASE_FILE = "motif.db"

actual val databaseModule: Module = module {
    single {
        val context = androidContext()
        DatabasePassphrase({ context.noBackupFilesDir }, get())
    } bind PassphraseStore::class
    single {
        val context = androidContext()
        EncryptedDatabaseGate(
            { context.getDatabasePath(DATABASE_FILE).toOkioPath() },
            get(),
            get(),
            Dispatchers.IO,
        )
    } bind DatabaseGate::class
    single { newDatabase() }
    factory { get<MotifDatabase>().designDao() }
    factory { get<MotifDatabase>().collectionDao() }
    factory { get<MotifDatabase>().tasteDao() }
    factory { get<MotifDatabase>().guessDao() }
    factoryOf(::KeystorePassphraseCipher) bind PassphraseCipher::class
    factory { WholeFileCheck { newDatabase() } } bind DatabaseFileCheck::class
}

private fun Scope.newDatabase(): MotifDatabase =
    Room.databaseBuilder<MotifDatabase>(androidContext(), DATABASE_FILE)
        .setDriver(EncryptedDriver(get<PassphraseStore>()::read))
        .build()
