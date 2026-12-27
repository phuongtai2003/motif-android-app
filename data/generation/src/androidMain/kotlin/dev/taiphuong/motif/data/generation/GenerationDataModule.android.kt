package dev.taiphuong.motif.data.generation

import androidx.work.WorkManager
import dev.taiphuong.motif.domain.generation.BenchmarkRepository
import dev.taiphuong.motif.domain.generation.ModelEngine
import dev.taiphuong.motif.domain.generation.ModelRepository
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.workmanager.dsl.workerOf
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val generationDataModule: Module = module {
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
    factory { DownloadJobs(inject()) }
    factoryOf(::DownloadNotification)
    factory { WorkManager.getInstance(androidContext()) }
    workerOf(::ModelDownloadWorker)
}
