package dev.taiphuong.motif.data.generation.di

import androidx.work.WorkManager
import dev.taiphuong.motif.data.generation.DailyDropWorker
import dev.taiphuong.motif.data.generation.ModelDownloadWorker
import dev.taiphuong.motif.data.generation.device.AndroidDevice
import dev.taiphuong.motif.data.generation.device.PhoneMemory
import dev.taiphuong.motif.data.generation.download.DownloadFailures
import dev.taiphuong.motif.data.generation.download.DownloadJobs
import dev.taiphuong.motif.data.generation.download.DownloadNotification
import dev.taiphuong.motif.data.generation.download.DownloadRun
import dev.taiphuong.motif.data.generation.download.DownloadSpace
import dev.taiphuong.motif.data.generation.download.HttpModelTransfer
import dev.taiphuong.motif.data.generation.download.ModelTransfer
import dev.taiphuong.motif.data.generation.download.WorkManagerDownloadJobs
import dev.taiphuong.motif.data.generation.engine.EngineSpace
import dev.taiphuong.motif.data.generation.engine.LiteRtModelEngine
import dev.taiphuong.motif.data.generation.nightly.NightlyNotification
import dev.taiphuong.motif.data.generation.nightly.WorkManagerNightlySchedule
import dev.taiphuong.motif.data.generation.repository.FileBenchmarkRepository
import dev.taiphuong.motif.data.generation.repository.HuggingFaceModelRepository
import dev.taiphuong.motif.data.generation.repository.ModelCatalog
import dev.taiphuong.motif.data.generation.storage.ModelChoiceStore
import dev.taiphuong.motif.data.generation.storage.ModelFiles
import dev.taiphuong.motif.data.generation.storage.RunHistoryStore
import dev.taiphuong.motif.data.generation.storage.createModelChoiceDataStore
import dev.taiphuong.motif.data.generation.storage.createRunHistoryDataStore
import dev.taiphuong.motif.domain.generation.engine.ModelEngine
import dev.taiphuong.motif.domain.generation.engine.PhoneCondition
import dev.taiphuong.motif.domain.generation.model.ModelInfo
import dev.taiphuong.motif.domain.generation.nightly.NightlySchedule
import dev.taiphuong.motif.domain.generation.repository.BenchmarkRepository
import dev.taiphuong.motif.domain.generation.repository.ModelRepository
import kotlin.time.Clock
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
    factory { PhoneCondition(get<AndroidDevice>()::reasonToRest) }
    factory {
        val device = get<AndroidDevice>()
        ModelFiles(cacheFolder = device::cacheFolder, filesFolder = device::filesFolder)
    }
    factory { ModelCatalog() }
    factory { EngineSpace(get(), get<AndroidDevice>()::freeBytes) }
    factory { DownloadSpace(cacheBytes = ModelInfo::cacheBytes, freeBytes = get<AndroidDevice>()::freeBytes) }
    factory { HttpModelTransfer() } bind ModelTransfer::class
    factoryOf(::DownloadRun)
    factory { WorkManagerDownloadJobs(inject()) } bind DownloadJobs::class
    factoryOf(::DownloadNotification)
    factory { WorkManager.getInstance(androidContext()) }
    workerOf(::ModelDownloadWorker)
    factory { WorkManagerNightlySchedule(inject(), Clock.System::now) } bind NightlySchedule::class
    factoryOf(::NightlyNotification)
    workerOf(::DailyDropWorker)
}
