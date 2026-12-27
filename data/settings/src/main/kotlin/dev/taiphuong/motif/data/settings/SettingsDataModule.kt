package dev.taiphuong.motif.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dev.taiphuong.motif.domain.settings.AppearanceRepository
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

@Module
@InstallIn(SingletonComponent::class)
internal abstract class SettingsDataModule {
    @Binds
    @Singleton
    abstract fun bindAppearanceRepository(repository: DataStoreAppearanceRepository): AppearanceRepository

    companion object {
        @Provides
        @Singleton
        fun provideSettingsDataStore(@ApplicationContext context: Context): DataStore<Preferences> =
            createSettingsDataStore(CoroutineScope(Dispatchers.IO + SupervisorJob())) {
                context.preferencesDataStoreFile("settings")
            }
    }
}

val settingsDataModule: org.koin.core.module.Module = module {
    single {
        val context = androidContext()
        createSettingsDataStore(CoroutineScope(Dispatchers.IO + SupervisorJob())) {
            context.preferencesDataStoreFile("settings")
        }
    }
    singleOf(::DataStoreAppearanceRepository) bind AppearanceRepository::class
}
