package dev.taiphuong.motif.data.design

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.taiphuong.motif.domain.design.CollectionRepository
import dev.taiphuong.motif.domain.design.DesignRepository
import dev.taiphuong.motif.domain.design.DesignStorage
import dev.taiphuong.motif.domain.design.TemplateRepository
import javax.inject.Singleton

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
