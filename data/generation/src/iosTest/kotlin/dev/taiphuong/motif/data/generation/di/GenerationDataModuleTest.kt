package dev.taiphuong.motif.data.generation.di

import dev.taiphuong.motif.core.testing.fixture.smallModel
import dev.taiphuong.motif.data.generation.device.IosDevice
import dev.taiphuong.motif.data.generation.download.ActiveDownloadStore
import dev.taiphuong.motif.data.generation.download.DownloadFailures
import dev.taiphuong.motif.data.generation.download.DownloadJobs
import dev.taiphuong.motif.data.generation.download.DownloadSpace
import dev.taiphuong.motif.data.generation.engine.LiteRtModelEngine
import dev.taiphuong.motif.data.generation.newTestFolder
import dev.taiphuong.motif.data.generation.repository.ModelCatalog
import dev.taiphuong.motif.data.generation.storage.ModelChoiceStore
import dev.taiphuong.motif.data.generation.storage.RunHistoryStore
import dev.taiphuong.motif.domain.generation.engine.ModelEngine
import dev.taiphuong.motif.domain.generation.model.ModelId
import dev.taiphuong.motif.domain.generation.nightly.NightlySchedule
import dev.taiphuong.motif.domain.generation.repository.ModelRepository
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertSame
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import okio.FileSystem
import org.koin.dsl.koinApplication
import org.koin.dsl.module

class GenerationDataModuleTest {
    private val folder = newTestFolder()
    private val testDeviceModule = module {
        factory { IosDevice(folder / "Application Support", cachesFolder = folder / "Caches") }
    }
    private val application = koinApplication { modules(generationDataModule, testDeviceModule) }
    private val koin = application.koin

    @AfterTest
    fun closeKoinAndDeleteFolder() {
        application.close()
        FileSystem.SYSTEM.deleteRecursively(folder)
    }

    @Test
    fun `the repository reads the list of models and the engine is built`() = runTest {
        val models = koin.get<ModelRepository>().models.first()

        assertEquals(ModelCatalog().models, models.map { it.info })
        assertIs<LiteRtModelEngine>(koin.get<ModelEngine>())
    }

    @Test
    fun `a model is recommended for the memory of the simulator`() = runTest {
        val models = koin.get<ModelRepository>().models.first()

        assertTrue(models.any { it.isRecommended })
    }

    @Test
    fun `the space check counts the cache of the engine`() {
        val model = smallModel.copy(sizeBytes = 1_000_000_000_000_000, cacheBytes = 1_000_000_000_000_000)

        assertTrue(koin.get<DownloadSpace>().missingBytes(model, savedBytes = 0) > model.sizeBytes)
    }

    @Test
    fun `the parts that keep a state are one instance`() {
        assertSame(koin.get<ModelEngine>(), koin.get<ModelEngine>())
        assertSame(koin.get<ModelRepository>(), koin.get<ModelRepository>())
        assertSame(koin.get<DownloadJobs>(), koin.get<DownloadJobs>())
        assertSame(koin.get<RunHistoryStore>(), koin.get<RunHistoryStore>())
        assertSame(koin.get<ActiveDownloadStore>(), koin.get<ActiveDownloadStore>())
        assertSame(koin.get<ModelChoiceStore>(), koin.get<ModelChoiceStore>())
        assertSame(koin.get<DownloadFailures>(), koin.get<DownloadFailures>())
        assertSame(koin.get<NightlySchedule>(), koin.get<NightlySchedule>())
    }

    @Test
    fun `the run history and the active download share one file and the model choice has its own`() = runTest {
        val id = ModelId("Small model")

        koin.get<ActiveDownloadStore>().remember(id)
        koin.get<RunHistoryStore>().addLoadedBytes(id, 5)
        koin.get<ModelChoiceStore>().savePick(id)

        assertEquals(id, koin.get<ActiveDownloadStore>().read())
        assertEquals(5, koin.get<RunHistoryStore>().loadedBytes(id))
        assertEquals(id, koin.get<ModelChoiceStore>().readPick())
        assertEquals(
            listOf("models.preferences_pb", "run_history.preferences_pb"),
            FileSystem.SYSTEM.list(folder / "Application Support" / "datastore").map { it.name },
        )
    }
}
