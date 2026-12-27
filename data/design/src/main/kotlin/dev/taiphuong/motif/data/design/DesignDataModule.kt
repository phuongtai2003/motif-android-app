package dev.taiphuong.motif.data.design

import dev.taiphuong.motif.core.database.databaseModule
import dev.taiphuong.motif.domain.design.CollectionRepository
import dev.taiphuong.motif.domain.design.DesignRepository
import dev.taiphuong.motif.domain.design.DesignStorage
import dev.taiphuong.motif.domain.design.TemplateRepository
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val designDataModule: Module = module {
    includes(databaseModule)
    single { RoomDesignRepository(get(), get()) } bind DesignRepository::class
    single { RoomCollectionRepository(get()) } bind CollectionRepository::class
    single { EncryptedDesignStorage(get(), get(), get()) } bind DesignStorage::class
    singleOf(::AssetTemplateRepository) bind TemplateRepository::class
}
