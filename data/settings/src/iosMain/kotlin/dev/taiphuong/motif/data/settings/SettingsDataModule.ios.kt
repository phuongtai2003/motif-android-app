package dev.taiphuong.motif.data.settings

import dev.taiphuong.motif.core.datastore.applicationSupportFolder
import dev.taiphuong.motif.core.datastore.createPreferencesDataStore
import dev.taiphuong.motif.domain.settings.AppearanceRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.core.qualifier.named
import org.koin.dsl.bind
import org.koin.dsl.module
import org.koin.dsl.onClose

private val settingsScope = named("settings scope")

val settingsDataModule: Module = module {
    single(settingsScope) { CoroutineScope(Dispatchers.IO + SupervisorJob()) } onClose { it?.cancel() }
    single {
        createPreferencesDataStore(applicationSupportFolder(), "settings.preferences_pb", get(settingsScope))
    }
    singleOf(::DataStoreAppearanceRepository) bind AppearanceRepository::class
}
