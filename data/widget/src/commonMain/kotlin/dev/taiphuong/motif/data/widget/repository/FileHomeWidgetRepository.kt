package dev.taiphuong.motif.data.widget.repository

import dev.taiphuong.motif.data.widget.ioDispatcher
import dev.taiphuong.motif.data.widget.mapper.HomeIndex
import dev.taiphuong.motif.data.widget.mapper.liveTextsToJson
import dev.taiphuong.motif.data.widget.mapper.parseHomeIndex
import dev.taiphuong.motif.data.widget.mapper.parseHomeWidget
import dev.taiphuong.motif.data.widget.mapper.parseLiveTexts
import dev.taiphuong.motif.data.widget.mapper.toJson
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.widget.model.HomeWidget
import dev.taiphuong.motif.domain.widget.model.HomeWidgetId
import dev.taiphuong.motif.domain.widget.model.PageKey
import dev.taiphuong.motif.domain.widget.model.PlaceId
import dev.taiphuong.motif.domain.widget.model.WidgetArea
import dev.taiphuong.motif.domain.widget.model.WidgetPage
import dev.taiphuong.motif.domain.widget.model.WidgetSetup
import dev.taiphuong.motif.domain.widget.repository.HomeWidgetRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okio.BufferedSink
import okio.FileSystem
import okio.IOException
import okio.Path
import okio.use

private const val HOME_FILE = "home.json"
private const val WIDGET_FILE = "widget.json"
private const val PNG_EXTENSION = ".png"
private const val JSON_EXTENSION = ".json"
private const val TEMP_EXTENSION = ".tmp"
private val pageFileName = Regex("""([1-9]\d*)x([1-9]\d*) (.+)\.json""")

private class StoredPage(val area: WidgetArea, val key: PageKey)

internal class FileHomeWidgetRepository(
    private val folder: () -> Path,
    private val fileSystem: FileSystem = FileSystem.SYSTEM,
    private val dispatcher: CoroutineDispatcher = ioDispatcher,
) : HomeWidgetRepository {
    private val lock = Mutex()

    override suspend fun makeReady(recipe: Recipe, setup: WidgetSetup): HomeWidget? = withContext(dispatcher) {
        lock.withLock {
            try {
                val root = folder()
                fileSystem.createDirectories(root)
                val index = readIndex(root) ?: HomeIndex()
                val id = HomeWidgetId(nextAvailableId(root, index))
                val widget = HomeWidget(id, recipe, setup)
                val widgetFolder = root / "${id.value}"
                fileSystem.createDirectories(widgetFolder)
                writeTextAtomically(widgetFolder / WIDGET_FILE, widget.toJson())
                writeTextAtomically(root / HOME_FILE, index.withReady(id).toJson())
                widget
            } catch (_: IOException) {
                null
            }
        }
    }

    override suspend fun widgetAt(place: PlaceId): HomeWidget? = withContext(dispatcher) {
        lock.withLock {
            try {
                val root = folder()
                val index = readIndex(root) ?: return@withLock null
                val assigned = index.places[place]
                val id = assigned ?: index.ready ?: return@withLock null
                val widget = readWidget(root, id) ?: return@withLock null
                if (assigned == null) writeTextAtomically(root / HOME_FILE, index.borrowed(id, place).toJson())
                widget
            } catch (_: IOException) {
                null
            }
        }
    }

    override suspend fun put(id: HomeWidgetId, place: PlaceId): Boolean = withContext(dispatcher) {
        lock.withLock {
            try {
                val root = folder()
                val index = readIndex(root) ?: HomeIndex()
                readWidget(root, id) ?: return@withLock false
                fileSystem.createDirectories(root)
                writeTextAtomically(root / HOME_FILE, index.assigned(id, place).toJson())
                true
            } catch (_: IOException) {
                false
            }
        }
    }

    override suspend fun keepOnly(places: suspend () -> Set<PlaceId>) {
        withContext(dispatcher) {
            lock.withLock {
                try {
                    val root = folder()
                    val index = readIndex(root) ?: return@withLock
                    val active = places()
                    val kept = index.copy(places = index.places.filterKeys { it in active })
                    if (kept != index) writeTextAtomically(root / HOME_FILE, kept.toJson())
                    deleteUnusedFolders(root, kept.usedIds())
                } catch (_: IOException) {
                    return@withLock
                }
            }
        }
    }

    override suspend fun page(id: HomeWidgetId, area: WidgetArea, key: PageKey): WidgetPage? = withContext(dispatcher) {
        val base = pageBase(folder(), id, area, key)
        val jsonPath = base.withSuffix(JSON_EXTENSION)
        val pngPath = base.withSuffix(PNG_EXTENSION)
        val jsonText = readTextOrNull(jsonPath) ?: return@withContext null
        val texts = parseLiveTexts(jsonText) ?: return@withContext null
        val picture = readBytesOrNull(pngPath) ?: return@withContext null
        if (picture.isEmpty()) return@withContext null
        WidgetPage(area, key, texts, picture)
    }

    override suspend fun keysOf(id: HomeWidgetId, area: WidgetArea): Set<PageKey> = withContext(dispatcher) {
        storedPages(id).filter { it.area == area && isWhole(id, it) }.map { it.key }.toSet()
    }

    override suspend fun areasOf(id: HomeWidgetId, key: PageKey): Set<WidgetArea> = withContext(dispatcher) {
        storedPages(id).filter { it.key == key && isWhole(id, it) }.map { it.area }.toSet()
    }

    override suspend fun savePage(id: HomeWidgetId, page: WidgetPage): Boolean = withContext(dispatcher) {
        lock.withLock {
            try {
                val widgetFolder = folder() / "${id.value}"
                fileSystem.createDirectories(widgetFolder)
                val base = pageBase(folder(), id, page.area, page.key)
                val pngPath = base.withSuffix(PNG_EXTENSION)
                val jsonPath = base.withSuffix(JSON_EXTENSION)
                fileSystem.delete(jsonPath, mustExist = false)
                writeBytesAtomically(pngPath, page.picture)
                writeTextAtomically(jsonPath, liveTextsToJson(page.texts))
                true
            } catch (_: IOException) {
                false
            }
        }
    }

    override suspend fun deletePage(id: HomeWidgetId, area: WidgetArea, key: PageKey) {
        withContext(dispatcher) {
            lock.withLock {
                try {
                    val base = pageBase(folder(), id, area, key)
                    fileSystem.delete(base.withSuffix(JSON_EXTENSION), mustExist = false)
                    fileSystem.delete(base.withSuffix(PNG_EXTENSION), mustExist = false)
                } catch (_: IOException) {
                    return@withLock
                }
            }
        }
    }

    override suspend fun keepPages(id: HomeWidgetId, pages: Map<WidgetArea, Set<PageKey>>) {
        withContext(dispatcher) {
            lock.withLock {
                val widgetFolder = folder() / "${id.value}"
                if (!fileSystem.exists(widgetFolder)) return@withLock
                val keptNames = buildSet {
                    add(WIDGET_FILE)
                    pages.forEach { (area, keys) ->
                        keys.forEach { key ->
                            val base = "${area.width}x${area.height} ${key.value}"
                            add("$base$PNG_EXTENSION")
                            add("$base$JSON_EXTENSION")
                        }
                    }
                }
                val entries = try {
                    fileSystem.list(widgetFolder)
                } catch (_: IOException) {
                    return@withLock
                }
                entries.forEach { entry ->
                    if (entry.name !in keptNames) {
                        try {
                            fileSystem.deleteRecursively(entry)
                        } catch (_: IOException) {
                            return@forEach
                        }
                    }
                }
            }
        }
    }

    private fun readIndex(root: Path): HomeIndex? {
        val path = root / HOME_FILE
        if (!fileSystem.exists(path)) return null
        return parseHomeIndex(fileSystem.read(path) { readUtf8() })
    }

    private fun readWidget(root: Path, id: HomeWidgetId): HomeWidget? {
        val text = readTextOrNull(root / "${id.value}" / WIDGET_FILE) ?: return null
        return parseHomeWidget(id, text)
    }

    private fun storedPages(id: HomeWidgetId): List<StoredPage> {
        val files = try {
            fileSystem.list(folder() / "${id.value}")
        } catch (_: IOException) {
            return emptyList()
        }
        return files.mapNotNull { file ->
            val (width, height, key) = pageFileName.matchEntire(file.name)?.destructured ?: return@mapNotNull null
            StoredPage(WidgetArea(width.toInt(), height.toInt()), PageKey(key))
        }
    }

    private fun isWhole(id: HomeWidgetId, page: StoredPage): Boolean {
        val base = pageBase(folder(), id, page.area, page.key)
        val pictureSize = fileSystem.metadataOrNull(base.withSuffix(PNG_EXTENSION))?.size ?: 0L
        return pictureSize > 0L && readTextOrNull(base.withSuffix(JSON_EXTENSION))?.let(::parseLiveTexts) != null
    }

    private fun nextAvailableId(root: Path, index: HomeIndex): Long {
        val existingMax = try {
            fileSystem.list(root).mapNotNull { it.name.toLongOrNull() }.maxOrNull() ?: 0L
        } catch (_: IOException) {
            0L
        }
        return maxOf(index.nextId, existingMax + 1L)
    }

    private fun deleteUnusedFolders(root: Path, usedIds: Set<Long>) {
        val children = try {
            fileSystem.list(root)
        } catch (_: IOException) {
            return
        }
        children.forEach { child ->
            val numericId = child.name.toLongOrNull()
            if (numericId != null && numericId !in usedIds) {
                try {
                    fileSystem.deleteRecursively(child)
                } catch (_: IOException) {
                    return@forEach
                }
            }
        }
    }

    private fun pageBase(root: Path, id: HomeWidgetId, area: WidgetArea, key: PageKey): Path =
        root / "${id.value}" / "${area.width}x${area.height} ${key.value}"

    private fun Path.withSuffix(suffix: String): Path = checkNotNull(parent) / "$name$suffix"

    private fun writeTextAtomically(target: Path, text: String) = writeAtomically(target) { writeUtf8(text) }

    private fun writeBytesAtomically(target: Path, bytes: ByteArray) = writeAtomically(target) { write(bytes) }

    private fun writeAtomically(target: Path, write: BufferedSink.() -> Unit) {
        val temp = target.withSuffix(TEMP_EXTENSION)
        fileSystem.write(temp, writerAction = write)
        fileSystem.openReadWrite(temp).use { it.flush() }
        fileSystem.atomicMove(temp, target)
    }

    private fun readTextOrNull(path: Path): String? = try {
        if (!fileSystem.exists(path)) null else fileSystem.read(path) { readUtf8() }
    } catch (_: IOException) {
        null
    }

    private fun readBytesOrNull(path: Path): ByteArray? = try {
        if (!fileSystem.exists(path)) null else fileSystem.read(path) { readByteArray() }
    } catch (_: IOException) {
        null
    }
}
