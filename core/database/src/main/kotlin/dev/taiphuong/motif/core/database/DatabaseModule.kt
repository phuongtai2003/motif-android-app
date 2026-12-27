package dev.taiphuong.motif.core.database

import android.content.Context
import androidx.room3.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.bind
import org.koin.dsl.module

private const val DATABASE_FILE = "motif.db"

@Module
@InstallIn(SingletonComponent::class)
internal object DatabaseModule {
    @Provides
    @Singleton
    fun providePassphrase(@ApplicationContext context: Context): DatabasePassphrase =
        DatabasePassphrase({ context.noBackupFilesDir }, KeystorePassphraseCipher())

    @Provides
    @Singleton
    fun provideGate(@ApplicationContext context: Context, passphrase: DatabasePassphrase): DatabaseGate =
        EncryptedDatabaseGate({ context.getDatabasePath(DATABASE_FILE) }, passphrase, CipherFileCheck())

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context, passphrase: DatabasePassphrase): MotifDatabase =
        Room.databaseBuilder<MotifDatabase>(context, DATABASE_FILE)
            .setDriver(EncryptedDriver(passphrase::read))
            .build()

    @Provides
    fun provideDesignDao(database: MotifDatabase): DesignDao = database.designDao()

    @Provides
    fun provideCollectionDao(database: MotifDatabase): CollectionDao = database.collectionDao()
}

val databaseModule: org.koin.core.module.Module = module {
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
