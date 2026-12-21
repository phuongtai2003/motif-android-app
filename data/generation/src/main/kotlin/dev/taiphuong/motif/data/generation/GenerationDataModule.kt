package dev.taiphuong.motif.data.generation

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.taiphuong.motif.domain.generation.BenchmarkRepository
import dev.taiphuong.motif.domain.generation.ModelEngine

@Module
@InstallIn(SingletonComponent::class)
internal abstract class GenerationDataModule {
    @Binds
    abstract fun bindModelEngine(engine: LiteRtModelEngine): ModelEngine

    @Binds
    abstract fun bindBenchmarkRepository(repository: FileBenchmarkRepository): BenchmarkRepository
}
