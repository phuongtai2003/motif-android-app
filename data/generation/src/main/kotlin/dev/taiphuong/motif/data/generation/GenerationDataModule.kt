package dev.taiphuong.motif.data.generation

import android.content.Context
import androidx.work.WorkManager
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dev.taiphuong.motif.domain.generation.BenchmarkRepository
import dev.taiphuong.motif.domain.generation.ModelEngine
import dev.taiphuong.motif.domain.generation.ModelRepository

@Module
@InstallIn(SingletonComponent::class)
internal abstract class GenerationDataModule {
    @Binds
    abstract fun bindModelEngine(engine: LiteRtModelEngine): ModelEngine

    @Binds
    abstract fun bindBenchmarkRepository(repository: FileBenchmarkRepository): BenchmarkRepository

    @Binds
    abstract fun bindModelRepository(repository: HuggingFaceModelRepository): ModelRepository

    companion object {
        @Provides
        fun provideWorkManager(@ApplicationContext context: Context): WorkManager = WorkManager.getInstance(context)
    }
}
