package dev.taiphuong.motif.data.taste.di

import dev.taiphuong.motif.core.database.di.databaseModule
import dev.taiphuong.motif.data.taste.repository.RoomTasteRepository
import dev.taiphuong.motif.domain.taste.repository.TasteRepository
import org.koin.core.module.Module
import org.koin.dsl.bind
import org.koin.dsl.module

val tasteDataModule: Module = module {
    includes(databaseModule, tasteSettingsModule)
    single { RoomTasteRepository(get()) } bind TasteRepository::class
}
