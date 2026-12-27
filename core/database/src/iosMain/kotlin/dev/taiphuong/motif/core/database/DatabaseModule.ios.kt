package dev.taiphuong.motif.core.database

import androidx.room3.Room
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import org.koin.core.module.Module
import org.koin.dsl.bind
import org.koin.dsl.module
import org.koin.dsl.onClose

private const val KEYCHAIN_SERVICE = "dev.taiphuong.motif.database"

actual val databaseModule: Module = module {
    single { KeychainPassphrase(KEYCHAIN_SERVICE) } bind PassphraseStore::class
    single {
        EncryptedDatabaseGate(get<DatabaseFiles>()::databaseFile, get(), get(), Dispatchers.IO)
    } bind DatabaseGate::class
    single {
        Room.databaseBuilder<MotifDatabase>(name = get<DatabaseFiles>().databaseFile().toString())
            .setDriver(EncryptedDriver(get<PassphraseStore>()::read))
            .build()
    } onClose { it?.close() }
    factory { get<MotifDatabase>().designDao() }
    factory { get<MotifDatabase>().collectionDao() }
    factory { DatabaseFiles() }
    factory { CipherFileCheck(::EncryptedDriver) } bind DatabaseFileCheck::class
}
