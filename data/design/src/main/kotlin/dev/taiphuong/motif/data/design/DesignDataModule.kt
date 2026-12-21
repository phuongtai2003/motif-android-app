package dev.taiphuong.motif.data.design

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.taiphuong.motif.domain.design.DesignRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class DesignDataModule {
    @Binds
    @Singleton
    abstract fun bindDesignRepository(repository: InMemoryDesignRepository): DesignRepository
}
