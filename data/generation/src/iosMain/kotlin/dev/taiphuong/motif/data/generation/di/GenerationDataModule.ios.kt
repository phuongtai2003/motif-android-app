package dev.taiphuong.motif.data.generation.di

import dev.taiphuong.motif.data.generation.device.IosDevice
import dev.taiphuong.motif.data.generation.device.PhoneMemory
import dev.taiphuong.motif.data.generation.download.ActiveDownloadStore
import dev.taiphuong.motif.data.generation.download.CoroutineDownloadJobs
import dev.taiphuong.motif.data.generation.download.DownloadFailures
import dev.taiphuong.motif.data.generation.download.DownloadJobs
import dev.taiphuong.motif.data.generation.download.DownloadRun
import dev.taiphuong.motif.data.generation.download.DownloadSpace
import dev.taiphuong.motif.data.generation.download.ModelTransfer
import dev.taiphuong.motif.data.generation.download.UrlSessionModelTransfer
import dev.taiphuong.motif.data.generation.engine.EngineSpace
import dev.taiphuong.motif.data.generation.engine.LiteRtModelEngine
import dev.taiphuong.motif.data.generation.ioDispatcher
import dev.taiphuong.motif.data.generation.nightly.BackgroundTaskNightlyJob
import dev.taiphuong.motif.data.generation.nightly.BackgroundTaskNightlySchedule
import dev.taiphuong.motif.data.generation.nightly.NightlyNotification
import dev.taiphuong.motif.data.generation.nightly.NightlyTaskQueue
import dev.taiphuong.motif.data.generation.nightly.SystemNightlyTaskQueue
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
import dev.taiphuong.motif.domain.generation.nightly.NightlyJob
import dev.taiphuong.motif.domain.generation.nightly.NightlySchedule
import dev.taiphuong.motif.domain.generation.repository.BenchmarkRepository
import dev.taiphuong.motif.domain.generation.repository.ModelRepository
import kotlin.time.Clock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.qualifier.named
import org.koin.dsl.bind
import org.koin.dsl.module
import org.koin.dsl.onClose

private val generationScope = named("generation scope")
private val runHistoryFile = named("run history file")

val generationDataModule: Module = module {
    single { LiteRtModelEngine(get<IosDevice>()::engineCacheFolder, get()) } bind ModelEngine::class
    singleOf(::HuggingFaceModelRepository) bind ModelRepository::class
    single(generationScope) { CoroutineScope(ioDispatcher + SupervisorJob()) } onClose { it?.cancel() }
    single(runHistoryFile) { createRunHistoryDataStore(get(), get(generationScope)) }
    single { RunHistoryStore(get(runHistoryFile)) }
    single { ActiveDownloadStore(get(runHistoryFile)) }
    single { ModelChoiceStore(createModelChoiceDataStore(get(), get(generationScope))) }
    singleOf(::DownloadFailures)
    factory {
        val device = get<IosDevice>()
        FileBenchmarkRepository(device::benchmarksFolder, device::deviceInfo, device::saveTime)
    } bind BenchmarkRepository::class
    factory { IosDevice() }
    factory { PhoneMemory(get<IosDevice>()::totalMemoryBytes) }
    factory { PhoneCondition(get<IosDevice>()::reasonToRest) }
    factory {
        val device = get<IosDevice>()
        ModelFiles(cacheFolder = device::engineCacheFolder, filesFolder = device::filesFolder)
    }
    factory { ModelCatalog() }
    factory { EngineSpace(get(), get<IosDevice>()::freeBytes) }
    factory { DownloadSpace(cacheBytes = ModelInfo::cacheBytes, freeBytes = get<IosDevice>()::freeBytes) }
    factory { UrlSessionModelTransfer() } bind ModelTransfer::class
    factoryOf(::DownloadRun)
    single { CoroutineDownloadJobs(get(), get(), get(), get(), get(generationScope)) } bind DownloadJobs::class
    factory { SystemNightlyTaskQueue() } bind NightlyTaskQueue::class
    factoryOf(::NightlyNotification)
    single {
        val notification = get<NightlyNotification>()
        BackgroundTaskNightlySchedule(get(runHistoryFile), get(), notification::askForPermission, Clock.System::now)
    } bind NightlySchedule::class
    factory {
        val notification = get<NightlyNotification>()
        BackgroundTaskNightlyJob(get(), inject(), get<IosDevice>()::freeBytes, notification::show, get(generationScope))
    } bind NightlyJob::class
}
