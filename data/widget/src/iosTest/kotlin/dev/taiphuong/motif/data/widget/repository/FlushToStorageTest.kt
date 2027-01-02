package dev.taiphuong.motif.data.widget.repository

import dev.taiphuong.motif.core.testing.fixture.strawberryClock
import dev.taiphuong.motif.data.widget.di.ensureWidgetFolder
import dev.taiphuong.motif.domain.widget.model.PageKey
import dev.taiphuong.motif.domain.widget.model.WidgetArea
import dev.taiphuong.motif.domain.widget.model.WidgetDay
import dev.taiphuong.motif.domain.widget.model.WidgetDays
import dev.taiphuong.motif.domain.widget.model.WidgetSetup
import kotlin.random.Random
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.convert
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import okio.FileSystem
import okio.IOException
import okio.Path
import platform.Foundation.NSURL
import platform.Foundation.NSURLIsExcludedFromBackupKey
import platform.posix.chmod

private const val READ_ONLY = "500"
private const val READ_AND_WRITE = "700"

class FlushToStorageTest {
    private val fileSystem = FileSystem.SYSTEM
    private val folder = newTestFolder()

    @AfterTest
    fun cleanUp() {
        fileSystem.deleteRecursively(folder)
    }

    @Test
    fun `the flushed file keeps its content and an unreadable target fails`() {
        val file = folder / "sample.json"
        fileSystem.write(file) { writeUtf8("""{"ready":1}""") }

        flushToStorage(fileSystem, file)

        assertEquals("""{"ready":1}""", fileSystem.read(file) { readUtf8() })
        assertFailsWith<IOException> { flushToStorage(fileSystem, folder / "missing.json") }
        assertFailsWith<IOException> { flushToStorage(fileSystem, folder) }
    }

    @Test
    fun `a failed flush keeps the old file untouched`() = runTest {
        var shouldFailFlush = false
        val repository = FileHomeWidgetRepository(
            folder = { folder },
            fileSystem = fileSystem,
            dispatcher = Dispatchers.Unconfined,
            flush = { path ->
                if (shouldFailFlush) throw IOException("Flush failed")
                flushToStorage(fileSystem, path)
            },
        )
        val widget = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))
        val first = WidgetDays(
            areas = listOf(WidgetArea(160, 160)),
            background = -1,
            textColor = -16777216,
            days = listOf(WidgetDay(LocalDate(2027, 5, 14), PageKey("always"), emptyMap(), "")),
        )
        assertTrue(repository.saveDays(widget.id, first))
        val daysFile = folder / "${widget.id.value}" / "days.json"
        val original = fileSystem.read(daysFile) { readUtf8() }

        shouldFailFlush = true
        val replacement = first.copy(
            days = listOf(WidgetDay(LocalDate(2027, 5, 15), PageKey("always"), emptyMap(), "")),
        )
        assertFalse(repository.saveDays(widget.id, replacement))
        assertEquals(original, fileSystem.read(daysFile) { readUtf8() })
    }

    @OptIn(ExperimentalForeignApi::class)
    @Test
    fun `ensureWidgetFolder creates widgets folder excluded from backup`() {
        val widgetsFolder = ensureWidgetFolder(folder)

        assertEquals(folder / "widgets", widgetsFolder)
        assertTrue(fileSystem.exists(widgetsFolder))
        val values = NSURL.fileURLWithPath(widgetsFolder.toString())
            .resourceValuesForKeys(listOf(NSURLIsExcludedFromBackupKey), error = null)
        assertEquals(true, values?.get(NSURLIsExcludedFromBackupKey))
    }

    @Test
    fun `a folder that can not be kept out of the backup counts as missing until it can`() {
        val widgetsFolder = folder / "widgets"
        fileSystem.createDirectories(widgetsFolder)
        setPermissions(widgetsFolder, READ_ONLY)

        assertFailsWith<IOException> { ensureWidgetFolder(folder) }

        setPermissions(widgetsFolder, READ_AND_WRITE)
        assertEquals(widgetsFolder, ensureWidgetFolder(folder))
    }

    @Test
    fun `a folder that is out of the backup already is found when nothing can be written`() {
        val widgetsFolder = ensureWidgetFolder(folder)
        setPermissions(widgetsFolder, READ_ONLY)

        assertEquals(widgetsFolder, ensureWidgetFolder(folder))

        setPermissions(widgetsFolder, READ_AND_WRITE)
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun setPermissions(path: Path, permissions: String) {
        assertEquals(0, chmod("$path", permissions.toInt(radix = 8).convert()))
    }

    private fun newTestFolder(): Path {
        val path = FileSystem.SYSTEM_TEMPORARY_DIRECTORY / "motif-flush-test-${Random.nextInt(Int.MAX_VALUE)}"
        fileSystem.createDirectories(path, mustCreate = true)
        return path
    }
}
