package dev.taiphuong.motif.data.generation.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import dev.taiphuong.motif.data.generation.device.PhoneMemory
import dev.taiphuong.motif.data.generation.download.DownloadFailures
import dev.taiphuong.motif.data.generation.download.DownloadSpace
import dev.taiphuong.motif.data.generation.download.FakeDownloadJobs
import dev.taiphuong.motif.data.generation.newTestFolder
import dev.taiphuong.motif.data.generation.storage.ModelChoiceStore
import dev.taiphuong.motif.data.generation.storage.ModelFiles
import dev.taiphuong.motif.data.generation.storage.openDataStore
import dev.taiphuong.motif.data.generation.writeModel
import dev.taiphuong.motif.domain.generation.model.ModelFile
import dev.taiphuong.motif.domain.generation.model.ModelId
import dev.taiphuong.motif.domain.generation.repository.ModelPickResult
import dev.taiphuong.motif.domain.generation.repository.ModelRepository
import dev.taiphuong.motif.domain.generation.repository.ModelState
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.job
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import okio.FileSystem
import okio.IOException

private const val BYTES_PER_GB = 1024L * 1024 * 1024

internal const val TWO_MODELS = """
    {
      "models": [
        {
          "name": "First model",
          "description": "For tests",
          "modelId": "motif/first",
          "commitHash": "cccccccccccccccccccccccccccccccccccccccc",
          "modelFile": "first.model",
          "sizeInBytes": 10,
          "cacheSizeInBytes": 10,
          "sha256": "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",
          "minDeviceMemoryInGb": 8,
          "recommended": true
        },
        {
          "name": "Second model",
          "description": "For tests",
          "modelId": "motif/second",
          "commitHash": "cccccccccccccccccccccccccccccccccccccccc",
          "modelFile": "second.model",
          "sizeInBytes": 20,
          "cacheSizeInBytes": 20,
          "sha256": "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb",
          "minDeviceMemoryInGb": 12
        }
      ]
    }
"""

class HuggingFaceModelRepositoryTest {
    private val folder = newTestFolder()
    private val catalog = ModelCatalog { TWO_MODELS }
    private val first = catalog.models.first()
    private val second = catalog.models.last()
    private val firstFile = folder / "models" / "first.model"
    private val secondFile = folder / "models" / "second.model"
    private val storeFile = folder / "models.preferences_pb"

    @AfterTest
    fun deleteFolder() = FileSystem.SYSTEM.deleteRecursively(folder)

    @Test
    fun `the only ready model is picked and stored and stays when an earlier one becomes ready`() = runTest {
        val store = openStore()
        val repository = openRepository(store)
        secondFile.writeModel(sizeBytes = 20)

        assertEquals(second.id, repository.pickedId())
        assertEquals(second.id, store.readPick())

        firstFile.writeModel(sizeBytes = 10)

        assertEquals(second.id, repository.pickedId())
    }

    @Test
    fun `a model that is not ready cannot be picked`() = runTest {
        val repository = openRepository()
        firstFile.writeModel(sizeBytes = 10)
        val modelsBefore = repository.models.first()

        val result = repository.pick(second.id)

        assertEquals(ModelPickResult.NotReady, result)
        assertEquals(modelsBefore, repository.models.first())
        assertEquals(listOf(ModelState.Ready, ModelState.NotInstalled()), modelsBefore.map { it.state })
    }

    @Test
    fun `a model that is not installed has the saved bytes of its partial file`() = runTest {
        (folder / "models" / "first.model.part").writeModel(sizeBytes = 7)

        val states = openRepository().models.first().map { it.state }

        assertEquals(listOf<ModelState>(ModelState.NotInstalled(savedBytes = 7), ModelState.NotInstalled()), states)
    }

    @Test
    fun `a new repository on the same store and folder has the same pick`() = runTest {
        firstFile.writeModel(sizeBytes = 10)
        secondFile.writeModel(sizeBytes = 20)
        val firstOpening = Job()
        assertEquals(ModelPickResult.Picked, openRepository(openStore(firstOpening)).pick(second.id))
        firstOpening.cancelAndJoin()

        val reopened = openRepository()

        assertEquals(second.id, reopened.pickedId())
        assertEquals(ModelFile(second, secondFile.toString()), reopened.pickedFile())
    }

    @Test
    fun `another ready model is picked when the file of the picked one is gone`() = runTest {
        firstFile.writeModel(sizeBytes = 10)
        secondFile.writeModel(sizeBytes = 20)
        val repository = openRepository()
        repository.pick(second.id)

        FileSystem.SYSTEM.delete(secondFile)

        assertEquals(first.id, repository.pickedId())
    }

    @Test
    fun `no model is picked when none is ready`() = runTest {
        firstFile.writeModel(sizeBytes = 10)
        val repository = openRepository()
        repository.pick(first.id)

        FileSystem.SYSTEM.delete(firstFile)

        assertNull(repository.pickedId())
        assertNull(repository.pickedFile())
    }

    @Test
    fun `the first ready model is picked when the stored one is not in the list`() = runTest {
        firstFile.writeModel(sizeBytes = 10)
        secondFile.writeModel(sizeBytes = 20)
        val store = openStore()
        store.savePick(ModelId("Removed model"))

        assertEquals(first.id, openRepository(store).pickedId())
    }

    @Test
    fun `a pick that cannot be written keeps the old pick`() = runTest {
        firstFile.writeModel(sizeBytes = 10)
        secondFile.writeModel(sizeBytes = 20)
        val dataStore = FakeFailingDataStore(openDataStore(storeFile))
        val store = ModelChoiceStore(dataStore)
        val repository = openRepository(store)
        assertEquals(ModelPickResult.Picked, repository.pick(second.id))
        assertEquals(second.id, store.readPick())
        dataStore.failsToWrite = true

        val result = repository.pick(first.id)

        assertEquals(ModelPickResult.NotSaved, result)
        assertEquals(second.id, repository.pickedId())
        assertEquals(ModelFile(second, secondFile.toString()), repository.pickedFile())
    }

    @Test
    fun `an answered model choice stays answered after a delete`() = runTest {
        firstFile.writeModel(sizeBytes = 10)
        val repository = openRepository()
        repository.answerModelChoice()
        assertTrue(repository.isModelChoiceAnswered.first())

        repository.delete(first.id)

        assertTrue(repository.isModelChoiceAnswered.first())
    }

    @Test
    fun `only the model that fits the memory of the phone is recommended`() = runTest {
        val items = openRepository(phoneMemoryGb = 8).models.first()

        assertEquals(listOf(first), items.filter { it.isRecommended }.map { it.info })
    }

    @Test
    fun `no model is recommended on a phone with too little memory`() = runTest {
        val items = openRepository(phoneMemoryGb = 7).models.first()

        assertTrue(items.none { it.isRecommended })
    }

    @Test
    fun `phones with 12 and 8 and 6 and 4 and 3 GB follow the table of recommended models`() = runTest {
        val store = openStore()

        val recommendedNames = listOf(12, 8, 6, 4, 3).map { memoryGb ->
            val items = openRepository(store, memoryGb, ModelCatalog()).models.first()
            items.singleOrNull { it.isRecommended }?.info?.name
        }

        assertEquals(listOf("Gemma 4 E2B", "Gemma 4 E2B", "Qwen2.5 1.5B", "Qwen2.5 1.5B", null), recommendedNames)
    }

    private suspend fun ModelRepository.pickedId(): ModelId? = models.first().singleOrNull { it.isPicked }?.info?.id

    private fun TestScope.openRepository(
        store: ModelChoiceStore = openStore(),
        phoneMemoryGb: Int = 8,
        catalog: ModelCatalog = this@HuggingFaceModelRepositoryTest.catalog,
    ) = HuggingFaceModelRepository(
        catalog = catalog,
        files = ModelFiles { folder },
        choiceStore = store,
        space = DownloadSpace { 0 },
        jobs = FakeDownloadJobs(),
        failures = DownloadFailures(),
        phoneMemory = PhoneMemory { phoneMemoryGb * BYTES_PER_GB },
    )

    private fun TestScope.openStore(job: Job = backgroundScope.coroutineContext.job) =
        ModelChoiceStore(openDataStore(storeFile, job))
}

private class FakeFailingDataStore(private val dataStore: DataStore<Preferences>) :
    DataStore<Preferences> by dataStore {
    var failsToWrite = false

    override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences {
        if (failsToWrite) throw IOException("The store cannot be written")
        return dataStore.updateData(transform)
    }
}
