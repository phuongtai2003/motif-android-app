package dev.taiphuong.motif.data.generation

import androidx.work.WorkManager
import dev.taiphuong.motif.domain.generation.engine.ModelEngine
import dev.taiphuong.motif.domain.generation.repository.BenchmarkRepository
import dev.taiphuong.motif.domain.generation.repository.ModelRepository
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
    single { RunHistoryStore(createRunHistoryDataStore(androidContext())) }
    single { ModelChoiceStore(createModelChoiceDataStore(androidContext())) }
    singleOf(::DownloadFailures)
    factory {
        val device = get<AndroidDevice>()
        FileBenchmarkRepository(device::benchmarksFolder, device::deviceInfo, device::saveTime)
    } bind BenchmarkRepository::class
    factoryOf(::AndroidDevice)
    factory { PhoneMemory(get<AndroidDevice>()::totalMemoryBytes) }
    factory {
        val device = get<AndroidDevice>()
        ModelFiles(cacheFolder = device::cacheFolder, filesFolder = device::filesFolder)
    }
    factory { ModelCatalog() }
    factory { DownloadSpace(freeBytes = get<AndroidDevice>()::freeBytes) }
    factory { HttpModelTransfer() } bind ModelTransfer::class
    factoryOf(::DownloadRun)
    factory { WorkManagerDownloadJobs(inject()) } bind DownloadJobs::class
    factoryOf(::DownloadNotification)
    factory { WorkManager.getInstance(androidContext()) }
    workerOf(::ModelDownloadWorker)
}
