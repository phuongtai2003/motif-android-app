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
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.workmanager.dsl.workerOf
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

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

val generationDataModule: org.koin.core.module.Module = module {
    singleOf(::LiteRtModelEngine) bind ModelEngine::class
    singleOf(::HuggingFaceModelRepository) bind ModelRepository::class
    single { RunHistoryStore(androidContext()) }
    single { ModelChoiceStore(androidContext()) }
    singleOf(::DownloadFailures)
    factoryOf(::FileBenchmarkRepository) bind BenchmarkRepository::class
    factory { PhoneMemory(androidContext()) }
    factory { ModelFiles(androidContext()) }
    factory { ModelCatalog(androidContext()) }
    factory { DownloadSpace(androidContext()) }
    factory { ModelTransfer() }
    factoryOf(::DownloadJobs)
    factoryOf(::DownloadNotification)
    factory { WorkManager.getInstance(androidContext()) }
    workerOf(::ModelDownloadWorker)
}
