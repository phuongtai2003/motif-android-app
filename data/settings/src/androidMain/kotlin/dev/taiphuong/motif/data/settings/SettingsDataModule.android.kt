package dev.taiphuong.motif.data.settings

import androidx.datastore.preferences.preferencesDataStoreFile
import dev.taiphuong.motif.domain.settings.AppearanceRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val settingsDataModule: Module = module {
    single {
        val context = androidContext()
        createSettingsDataStore(CoroutineScope(Dispatchers.IO + SupervisorJob())) {
            context.preferencesDataStoreFile("settings")
        }
    }
    singleOf(::DataStoreAppearanceRepository) bind AppearanceRepository::class
}
