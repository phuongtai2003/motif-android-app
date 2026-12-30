package dev.taiphuong.motif.data.taste.di

import dev.taiphuong.motif.core.datastore.applicationSupportFolder
import dev.taiphuong.motif.core.datastore.createPreferencesDataStore
import dev.taiphuong.motif.data.taste.repository.DataStoreTasteSettingsRepository
import dev.taiphuong.motif.data.taste.repository.damagedTasteFileHandler
import dev.taiphuong.motif.domain.taste.repository.TasteSettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.dsl.bind
import org.koin.dsl.module
import org.koin.dsl.onClose

private val tasteScope = named("taste scope")

internal actual val tasteSettingsModule: Module = module {
    single(tasteScope) { CoroutineScope(Dispatchers.IO + SupervisorJob()) } onClose { it?.cancel() }
    single {
        DataStoreTasteSettingsRepository(
            createPreferencesDataStore(
                supportFolder = applicationSupportFolder(),
                fileName = "tastes.preferences_pb",
                scope = get(tasteScope),
                corruptionHandler = damagedTasteFileHandler,
            ),
        )
    } bind TasteSettingsRepository::class
}
