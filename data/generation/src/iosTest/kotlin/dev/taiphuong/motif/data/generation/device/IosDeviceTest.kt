package dev.taiphuong.motif.data.generation.device

import dev.taiphuong.motif.data.generation.newTestFolder
import dev.taiphuong.motif.data.generation.storage.ModelChoiceStore
import dev.taiphuong.motif.data.generation.storage.RunHistoryStore
import dev.taiphuong.motif.data.generation.storage.createModelChoiceDataStore
import dev.taiphuong.motif.data.generation.storage.createRunHistoryDataStore
import dev.taiphuong.motif.data.generation.writeBytes
import dev.taiphuong.motif.domain.generation.engine.RestReason
import dev.taiphuong.motif.domain.generation.model.ModelId
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.test.runTest
import okio.FileSystem
import okio.Path
import platform.Foundation.NSProcessInfoThermalState
import platform.Foundation.NSURL
import platform.Foundation.NSURLIsExcludedFromBackupKey

private const val LOADED_BYTES = 3_500_000_000L

class IosDeviceTest {
    private val folder = newTestFolder()
    private val supportFolder = folder / "Application Support"
    private val device = IosDevice(supportFolder, cachesFolder = folder / "Caches")
    private val modelsFolder = supportFolder / "models"
    private val dataStoreFolder = supportFolder / "datastore"
    private val foldersWithoutBackup = listOf(modelsFolder, supportFolder / "benchmarks")
    private val id = ModelId("Small model")

    @AfterTest
    fun deleteFolder() = FileSystem.SYSTEM.deleteRecursively(folder)

    @Test
    fun `the folders of the models and the benchmarks are left out of the backup`() {
        makeFolders()

        foldersWithoutBackup.forEach { assertTrue(it.isLeftOutOfBackup(), "$it") }
        assertFalse(supportFolder.isLeftOutOfBackup())
    }

    @Test
    fun `a folder that was deleted is left out of the backup again`() {
        makeFolders()
        foldersWithoutBackup.forEach { FileSystem.SYSTEM.deleteRecursively(it) }

        makeFolders()

        foldersWithoutBackup.forEach { assertTrue(it.isLeftOutOfBackup(), "$it") }
    }

    @Test
    fun `a plain file with the name of a folder makes room for the folder`() {
        FileSystem.SYSTEM.createDirectory(supportFolder)
        modelsFolder.writeBytes(ByteArray(1))

        device.filesFolder()

        assertTrue(FileSystem.SYSTEM.metadata(modelsFolder).isDirectory)
    }

    @Test
    fun `the cache folder of the engine is made`() {
        assertTrue(FileSystem.SYSTEM.metadata(device.engineCacheFolder()).isDirectory)
    }

    @Test
    fun `each store has its own file and reads it after a restart`() = runTest {
        val firstOpening = Job()
        ModelChoiceStore(createModelChoiceDataStore(device, this + firstOpening)).savePick(id)
        RunHistoryStore(createRunHistoryDataStore(device, this + firstOpening)).addLoadedBytes(id, LOADED_BYTES)
        firstOpening.cancelAndJoin()

        val modelChoice = ModelChoiceStore(createModelChoiceDataStore(device, backgroundScope))
        val runHistory = RunHistoryStore(createRunHistoryDataStore(device, backgroundScope))

        assertEquals(id, modelChoice.readPick())
        assertEquals(LOADED_BYTES, runHistory.loadedBytes(id))
        assertEquals(
            listOf("models.preferences_pb", "run_history.preferences_pb"),
            FileSystem.SYSTEM.list(dataStoreFolder).map { it.name },
        )
    }

    @Test
    fun `a damaged store file is replaced by an empty one`() = runTest {
        FileSystem.SYSTEM.createDirectories(dataStoreFolder)
        (dataStoreFolder / "run_history.preferences_pb").writeBytes(ByteArray(100) { -1 })
        val runHistory = RunHistoryStore(createRunHistoryDataStore(device, backgroundScope))

        assertEquals(0, runHistory.loadedBytes(id))
        runHistory.addLoadedBytes(id, LOADED_BYTES)

        assertEquals(LOADED_BYTES, runHistory.loadedBytes(id))
    }

    @Test
    fun `the free space and the memory of the device are read`() {
        assertTrue(device.freeBytes() > 0)
        assertTrue(device.totalMemoryBytes() > 0)
    }

    @Test
    fun `the time and the system have the form of the benchmark file`() {
        val time = device.saveTime()

        assertTrue(Regex("""\d{8}-\d{6}""").matches(time.forFileName), time.forFileName)
        assertTrue(
            Regex("""\d{4}-\d\d-\d\dT\d\d:\d\d:\d\d\.\d{3}(Z|[+-]\d\d:\d\d)""").matches(time.withOffset),
            time.withOffset,
        )
        assertTrue(Regex("""iOS \d+\.\d+\.\d+""").matches(device.deviceInfo().android), device.deviceInfo().android)
        assertTrue(device.deviceInfo().model.isNotBlank())
    }

    @Test
    fun `the phone is too hot from the serious level on`() {
        val reasons = listOf(
            NSProcessInfoThermalState.NSProcessInfoThermalStateNominal to null,
            NSProcessInfoThermalState.NSProcessInfoThermalStateFair to null,
            NSProcessInfoThermalState.NSProcessInfoThermalStateSerious to RestReason.TOO_HOT,
            NSProcessInfoThermalState.NSProcessInfoThermalStateCritical to RestReason.TOO_HOT,
        )

        assertEquals(reasons, reasons.map { (heat, _) -> heat to restReasonFor(isBatterySaverOn = false, heat) })
    }

    @Test
    fun `battery saver is a reason to rest and is named before the heat`() {
        val levels = listOf(
            NSProcessInfoThermalState.NSProcessInfoThermalStateNominal,
            NSProcessInfoThermalState.NSProcessInfoThermalStateCritical,
        )

        levels.forEach { assertEquals(RestReason.BATTERY_SAVER, restReasonFor(isBatterySaverOn = true, it)) }
    }

    private fun makeFolders() {
        device.filesFolder()
        device.benchmarksFolder()
    }
}

private operator fun CoroutineScope.plus(job: Job) = CoroutineScope(coroutineContext + job)

@OptIn(ExperimentalForeignApi::class)
private fun Path.isLeftOutOfBackup(): Boolean {
    val values = NSURL.fileURLWithPath(toString())
        .resourceValuesForKeys(listOf(NSURLIsExcludedFromBackupKey), error = null)
    return checkNotNull(values)[NSURLIsExcludedFromBackupKey] == true
}
