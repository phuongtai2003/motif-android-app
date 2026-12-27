package dev.taiphuong.motif.data.design

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.taiphuong.motif.core.database.databaseModule
import dev.taiphuong.motif.domain.design.CollectionRepository
import dev.taiphuong.motif.domain.design.DesignRepository
import dev.taiphuong.motif.domain.design.DesignStorage
import dev.taiphuong.motif.domain.design.TemplateRepository
import javax.inject.Singleton
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

@Module
@InstallIn(SingletonComponent::class)
internal abstract class DesignDataModule {
    @Binds
    @Singleton
    abstract fun bindDesignRepository(repository: RoomDesignRepository): DesignRepository

    @Binds
    @Singleton
    abstract fun bindCollectionRepository(repository: RoomCollectionRepository): CollectionRepository

    @Binds
    @Singleton
    abstract fun bindDesignStorage(storage: EncryptedDesignStorage): DesignStorage

    @Binds
    @Singleton
    abstract fun bindTemplateRepository(repository: AssetTemplateRepository): TemplateRepository
}

val designDataModule: org.koin.core.module.Module = module {
    includes(databaseModule)
    single { RoomDesignRepository(get(), get()) } bind DesignRepository::class
    single { RoomCollectionRepository(get()) } bind CollectionRepository::class
    single { EncryptedDesignStorage(get(), get(), get()) } bind DesignStorage::class
    singleOf(::AssetTemplateRepository) bind TemplateRepository::class
}
