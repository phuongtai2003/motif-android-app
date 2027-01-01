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
import okio.FileSystem
import okio.IOException
import okio.Path

private const val HOME_FILE = "home.json"
private const val WIDGET_FILE = "widget.json"
private const val PNG_EXTENSION = ".png"
private const val JSON_EXTENSION = ".json"
private const val TEMP_EXTENSION = ".tmp"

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
                val index = readIndex(root)
                val id = HomeWidgetId(nextAvailableId(root, index))
                val widget = HomeWidget(id, recipe, setup)
                val widgetFolder = root / "${id.value}"
                fileSystem.createDirectories(widgetFolder)
                writeTextAtomically(widgetFolder / WIDGET_FILE, widget.toJson())
                val updated = index.copy(nextId = id.value + 1L, ready = id)
                writeTextAtomically(root / HOME_FILE, updated.toJson())
                widget
            } catch (_: IOException) {
                null
            }
        }
    }

    override suspend fun widgetAt(place: PlaceId): HomeWidget? = withContext(dispatcher) {
        lock.withLock {
            val root = folder()
            val index = readIndexOrNull(root) ?: return@withLock null
            val assigned = index.places[place]
            val id = assigned ?: index.ready ?: return@withLock null
            val text = readTextOrNull(root / "${id.value}" / WIDGET_FILE) ?: return@withLock null
            val widget = parseHomeWidget(id, text) ?: return@withLock null
            if (assigned == null) {
                try {
                    writeTextAtomically(root / HOME_FILE, index.copy(places = index.places + (place to id)).toJson())
                } catch (_: IOException) {
                    return@withLock widget
                }
            }
            widget
        }
    }

    override suspend fun put(id: HomeWidgetId, place: PlaceId): Boolean = withContext(dispatcher) {
        lock.withLock {
            try {
                val root = folder()
                fileSystem.createDirectories(root)
                val index = readIndex(root)
                val updated = index.copy(places = index.places + (place to id))
                writeTextAtomically(root / HOME_FILE, updated.toJson())
                true
            } catch (_: IOException) {
                false
            }
        }
    }

    override suspend fun keepOnly(places: Set<PlaceId>) {
        withContext(dispatcher) {
            lock.withLock {
                val root = folder()
                if (!fileSystem.exists(root)) return@withLock
                val index = readIndexOrNull(root) ?: return@withLock
                val keptPlaces = index.places.filterKeys { it in places }
                val updated = index.copy(places = keptPlaces)
                try {
                    writeTextAtomically(root / HOME_FILE, updated.toJson())
                } catch (_: IOException) {
                    return@withLock
                }
                val keptIds = (keptPlaces.values + listOfNotNull(updated.ready)).map { it.value }.toSet()
                deleteUnusedFolders(root, keptIds)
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
        val widgetFolder = folder() / "${id.value}"
        if (!fileSystem.exists(widgetFolder)) return@withContext emptySet()
        val prefix = "${area.width}x${area.height} "
        val entries = try {
            fileSystem.list(widgetFolder)
        } catch (_: IOException) {
            return@withContext emptySet()
        }
        entries.mapNotNull { path ->
            val name = path.name
            if (!name.startsWith(prefix) || !name.endsWith(JSON_EXTENSION)) return@mapNotNull null
            val keyText = name.removePrefix(prefix).removeSuffix(JSON_EXTENSION)
            if (keyText.isBlank()) return@mapNotNull null
            val pngPath = widgetFolder / "$prefix$keyText$PNG_EXTENSION"
            if (!fileSystem.exists(pngPath)) return@mapNotNull null
            val jsonText = readTextOrNull(path) ?: return@mapNotNull null
            parseLiveTexts(jsonText) ?: return@mapNotNull null
            PageKey(keyText)
        }.toSet()
    }

    override suspend fun savePage(id: HomeWidgetId, page: WidgetPage): Boolean = withContext(dispatcher) {
        lock.withLock {
            try {
                val widgetFolder = folder() / "${id.value}"
                fileSystem.createDirectories(widgetFolder)
                val base = pageBase(folder(), id, page.area, page.key)
                writeBytesAtomically(base.withSuffix(PNG_EXTENSION), page.picture)
                writeTextAtomically(base.withSuffix(JSON_EXTENSION), liveTextsToJson(page.texts))
                true
            } catch (_: IOException) {
                false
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

    private fun readIndex(root: Path): HomeIndex = readIndexOrNull(root) ?: HomeIndex()

    private fun readIndexOrNull(root: Path): HomeIndex? {
        val path = root / HOME_FILE
        if (!fileSystem.exists(path)) return HomeIndex()
        val text = readTextOrNull(path) ?: return null
        return parseHomeIndex(text)
    }

    private fun nextAvailableId(root: Path, index: HomeIndex): Long {
        val existingMax = try {
            fileSystem.list(root).mapNotNull { it.name.toLongOrNull() }.maxOrNull() ?: 0L
        } catch (_: IOException) {
            0L
        }
        return maxOf(index.nextId, existingMax + 1L)
    }

    private fun deleteUnusedFolders(root: Path, keptIds: Set<Long>) {
        val children = try {
            fileSystem.list(root)
        } catch (_: IOException) {
            return
        }
        children.forEach { child ->
            val numericId = child.name.toLongOrNull()
            if (numericId != null && numericId !in keptIds) {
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

    private fun writeTextAtomically(target: Path, text: String) {
        val temp = target.withSuffix(TEMP_EXTENSION)
        fileSystem.write(temp) { writeUtf8(text) }
        fileSystem.atomicMove(temp, target)
    }

    private fun writeBytesAtomically(target: Path, bytes: ByteArray) {
        val temp = target.withSuffix(TEMP_EXTENSION)
        fileSystem.write(temp) { write(bytes) }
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
