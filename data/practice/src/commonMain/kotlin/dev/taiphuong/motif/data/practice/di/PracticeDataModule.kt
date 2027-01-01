package dev.taiphuong.motif.data.practice.di

import dev.taiphuong.motif.core.database.di.databaseModule
import dev.taiphuong.motif.data.practice.repository.RoomGuessRepository
import dev.taiphuong.motif.domain.practice.repository.GuessRepository
import org.koin.core.module.Module
import org.koin.dsl.bind
import org.koin.dsl.module

val practiceDataModule: Module = module {
    includes(databaseModule)
    single { RoomGuessRepository(get()) } bind GuessRepository::class
}
