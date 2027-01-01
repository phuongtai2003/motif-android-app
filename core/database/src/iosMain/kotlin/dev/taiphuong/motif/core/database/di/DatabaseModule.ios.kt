package dev.taiphuong.motif.core.database.di

import androidx.room3.Room
import dev.taiphuong.motif.core.database.MotifDatabase
import dev.taiphuong.motif.core.database.gate.DatabaseFileCheck
import dev.taiphuong.motif.core.database.gate.DatabaseFiles
import dev.taiphuong.motif.core.database.gate.DatabaseGate
import dev.taiphuong.motif.core.database.gate.EncryptedDatabaseGate
import dev.taiphuong.motif.core.database.gate.EncryptedDriver
import dev.taiphuong.motif.core.database.gate.WholeFileCheck
import dev.taiphuong.motif.core.database.passphrase.KeychainPassphrase
import dev.taiphuong.motif.core.database.passphrase.PassphraseStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import org.koin.core.module.Module
import org.koin.core.scope.Scope
import org.koin.dsl.bind
import org.koin.dsl.module
import org.koin.dsl.onClose

private const val KEYCHAIN_SERVICE = "dev.taiphuong.motif.database"

actual val databaseModule: Module = module {
    single { KeychainPassphrase(KEYCHAIN_SERVICE) } bind PassphraseStore::class
    single {
        EncryptedDatabaseGate(get<DatabaseFiles>()::databaseFile, get(), get(), Dispatchers.IO)
    } bind DatabaseGate::class
    single { newDatabase() } onClose { it?.close() }
    factory { get<MotifDatabase>().designDao() }
    factory { get<MotifDatabase>().collectionDao() }
    factory { get<MotifDatabase>().tasteDao() }
    factory { get<MotifDatabase>().guessDao() }
    factory { DatabaseFiles() }
    factory { WholeFileCheck { newDatabase() } } bind DatabaseFileCheck::class
}

private fun Scope.newDatabase(): MotifDatabase =
    Room.databaseBuilder<MotifDatabase>(name = get<DatabaseFiles>().databaseFile().toString())
        .setDriver(EncryptedDriver(get<PassphraseStore>()::read))
        .build()
