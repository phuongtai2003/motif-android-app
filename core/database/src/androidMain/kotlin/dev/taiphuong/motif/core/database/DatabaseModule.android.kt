package dev.taiphuong.motif.core.database

import androidx.room3.Room
import kotlinx.coroutines.Dispatchers
import okio.Path.Companion.toOkioPath
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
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
    single {
        Room.databaseBuilder<MotifDatabase>(androidContext(), DATABASE_FILE)
            .setDriver(EncryptedDriver(get<PassphraseStore>()::read))
            .build()
    }
    factory { get<MotifDatabase>().designDao() }
    factory { get<MotifDatabase>().collectionDao() }
    factoryOf(::KeystorePassphraseCipher) bind PassphraseCipher::class
    factory { CipherFileCheck(::EncryptedDriver) } bind DatabaseFileCheck::class
}
