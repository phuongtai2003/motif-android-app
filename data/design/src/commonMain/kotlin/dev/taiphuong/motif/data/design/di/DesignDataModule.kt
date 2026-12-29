package dev.taiphuong.motif.data.design.di

import dev.taiphuong.motif.core.database.di.databaseModule
import dev.taiphuong.motif.data.design.repository.AssetTemplateRepository
import dev.taiphuong.motif.data.design.repository.EncryptedDesignStorage
import dev.taiphuong.motif.data.design.repository.RoomCollectionRepository
import dev.taiphuong.motif.data.design.repository.RoomDesignRepository
import dev.taiphuong.motif.domain.design.repository.CollectionRepository
import dev.taiphuong.motif.domain.design.repository.DesignRepository
import dev.taiphuong.motif.domain.design.repository.DesignStorage
import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val designDataModule: Module = module {
    includes(databaseModule)
    single { RoomDesignRepository(get(), get(), get()) } bind DesignRepository::class
    single { RoomCollectionRepository(get()) } bind CollectionRepository::class
    single { EncryptedDesignStorage(get(), get(), get()) } bind DesignStorage::class
    singleOf(::AssetTemplateRepository) bind TemplateRepository::class
}
