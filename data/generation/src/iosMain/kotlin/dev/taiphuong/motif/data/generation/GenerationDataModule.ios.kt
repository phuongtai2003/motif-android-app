package dev.taiphuong.motif.data.generation

import dev.taiphuong.motif.domain.generation.engine.ModelEngine
import dev.taiphuong.motif.domain.generation.model.ModelInfo
import dev.taiphuong.motif.domain.generation.repository.BenchmarkRepository
import dev.taiphuong.motif.domain.generation.repository.ModelRepository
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
    single { LiteRtModelEngine(get<IosDevice>()::engineCacheFolder) } bind ModelEngine::class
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
    factory {
        val device = get<IosDevice>()
        ModelFiles(cacheFolder = device::engineCacheFolder, filesFolder = device::filesFolder)
    }
    factory { ModelCatalog() }
    factory { DownloadSpace(cacheBytes = ModelInfo::sizeBytes, freeBytes = get<IosDevice>()::freeBytes) }
    factory { UrlSessionModelTransfer() } bind ModelTransfer::class
    factoryOf(::DownloadRun)
    single { CoroutineDownloadJobs(get(), get(), get(), get(), get(generationScope)) } bind DownloadJobs::class
}
