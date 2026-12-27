package dev.taiphuong.motif.core.database

import androidx.room3.Room
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.bind
import org.koin.dsl.module

private const val DATABASE_FILE = "motif.db"

val databaseModule: Module = module {
    single {
        val context = androidContext()
        DatabasePassphrase({ context.noBackupFilesDir }, get())
    }
    single {
        val context = androidContext()
        EncryptedDatabaseGate({ context.getDatabasePath(DATABASE_FILE) }, get(), get())
    } bind DatabaseGate::class
    single {
        Room.databaseBuilder<MotifDatabase>(androidContext(), DATABASE_FILE)
            .setDriver(EncryptedDriver(get<DatabasePassphrase>()::read))
            .build()
    }
    factory { get<MotifDatabase>().designDao() }
    factory { get<MotifDatabase>().collectionDao() }
    factoryOf(::KeystorePassphraseCipher) bind PassphraseCipher::class
    factoryOf(::CipherFileCheck) bind DatabaseFileCheck::class
}
