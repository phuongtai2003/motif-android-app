package dev.taiphuong.motif.data.taste.di

import dev.taiphuong.motif.data.taste.repository.DataStoreTasteSettingsRepository
import dev.taiphuong.motif.data.taste.repository.createTasteDataStore
import dev.taiphuong.motif.domain.taste.repository.TasteSettingsRepository
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.bind
import org.koin.dsl.module

internal actual val tasteSettingsModule: Module = module {
    single { DataStoreTasteSettingsRepository(createTasteDataStore(androidContext())) } bind
        TasteSettingsRepository::class
}
