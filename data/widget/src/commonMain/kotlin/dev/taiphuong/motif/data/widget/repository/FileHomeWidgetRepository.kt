package dev.taiphuong.motif.data.widget.repository

import dev.taiphuong.motif.data.widget.ioDispatcher
import dev.taiphuong.motif.data.widget.mapper.HomeIndex
import dev.taiphuong.motif.data.widget.mapper.StoredPiece
import dev.taiphuong.motif.data.widget.mapper.daysToJson
import dev.taiphuong.motif.data.widget.mapper.pageToJson
import dev.taiphuong.motif.data.widget.mapper.parseForecast
import dev.taiphuong.motif.data.widget.mapper.parseHomeIndex
import dev.taiphuong.motif.data.widget.mapper.parsePage
import dev.taiphuong.motif.data.widget.mapper.parseWidgetCopy
import dev.taiphuong.motif.data.widget.mapper.toJson
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.widget.model.DayDesign
import dev.taiphuong.motif.domain.widget.model.DesignOfTheDay
import dev.taiphuong.motif.domain.widget.model.Forecast
import dev.taiphuong.motif.domain.widget.model.HomeWidget
import dev.taiphuong.motif.domain.widget.model.HomeWidgetId
import dev.taiphuong.motif.domain.widget.model.PageKey
import dev.taiphuong.motif.domain.widget.model.PlaceId
import dev.taiphuong.motif.domain.widget.model.TextPicture
import dev.taiphuong.motif.domain.widget.model.WidgetArea
import dev.taiphuong.motif.domain.widget.model.WidgetCopy
import dev.taiphuong.motif.domain.widget.model.WidgetDays
import dev.taiphuong.motif.domain.widget.model.WidgetPage
import dev.taiphuong.motif.domain.widget.model.WidgetSetup
import dev.taiphuong.motif.domain.widget.repository.HomeWidgetRepository
import dev.taiphuong.motif.domain.widget.repository.WidgetAtPlace
import dev.taiphuong.motif.domain.widget.rule.canHavePage
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDate
import okio.BufferedSink
import okio.FileSystem
import okio.IOException
import okio.Path

private const val HOME_FILE = "home.json"
private const val WIDGET_FILE = "widget.json"
private const val DAYS_FILE = "days.json"
private const val FORECAST_FILE = "forecast.json"
private const val MAX_FORECAST_BYTES = 64L * 1024
private const val PNG_EXTENSION = ".png"
private const val JSON_EXTENSION = ".json"
private const val TEMP_EXTENSION = ".tmp"
private val pageFileName = Regex("""([1-9]\d*)x([1-9]\d*) (.+)\.json""")

private class StoredPage(val area: WidgetArea, val key: PageKey)

private enum class WidgetFileState { READABLE, MISSING_OR_DAMAGED, UNREADABLE }

private class ScannedCopies(
    val folders: List<Pair<Long, Path>>,
    val readable: List<Long>,
    val unreadable: Set<Long>,
)

internal class FileHomeWidgetRepository(
    private val folder: () -> Path,
    private val fileSystem: FileSystem = FileSystem.SYSTEM,
    private val dispatcher: CoroutineDispatcher = ioDispatcher,
    private val flush: (Path) -> Unit = { flushToStorage(fileSystem, it) },
) : HomeWidgetRepository {
    private val lock = Mutex()

    override suspend fun makeReady(recipe: Recipe, setup: WidgetSetup): HomeWidget? =
        storeReady { _, newId -> HomeWidget(newId, recipe, setup) }

    override suspend fun makeDesignOfTheDayReady(designs: List<DayDesign>, firstDay: LocalDate): DesignOfTheDay? =
        storeReady { root, newId ->
            copiesIn(root).filterIsInstance<DesignOfTheDay>().firstOrNull() ?: DesignOfTheDay(newId, designs, firstDay)
        }

    private suspend fun <T : WidgetCopy> storeReady(makeCopy: (Path, HomeWidgetId) -> T): T? = withContext(dispatcher) {
        lock.withLock {
            try {
                val root = folder()
                fileSystem.createDirectories(root)
                val index = readIndex(root) ?: HomeIndex()
                val newId = nextAvailableId(root, index)
                val widget = makeCopy(root, HomeWidgetId(newId))
                val widgetFolder = root / "${widget.id.value}"
                fileSystem.createDirectories(widgetFolder)
                writeTextAtomically(widgetFolder / WIDGET_FILE, widget.toJson())
                writeTextAtomically(root / HOME_FILE, index.copy(nextId = newId).withReady(widget.id).toJson())
                widget
            } catch (_: IOException) {
                null
            }
        }
    }

    override suspend fun changeDesigns(widget: DesignOfTheDay): Boolean = withContext(dispatcher) {
        lock.withLock {
            try {
                val root = folder()
                val stored = readWidget(root, widget.id) as? DesignOfTheDay ?: return@withLock false
                val widgetFolder = root / "${widget.id.value}"
                if (!widget.designs.containsAll(stored.designs)) deleteRemovedDesigns(widget, widgetFolder)
                writeTextAtomically(widgetFolder / WIDGET_FILE, widget.toJson())
                true
            } catch (_: IOException) {
                false
            }
        }
    }

    override suspend fun widgetAt(place: PlaceId): WidgetAtPlace = withContext(dispatcher) {
        lock.withLock {
            try {
                val root = folder()
                val index = readIndex(root) ?: return@withLock WidgetAtPlace.None
                val assigned = index.places[place]
                val id = assigned ?: index.ready ?: return@withLock WidgetAtPlace.None
                val widget = readWidget(root, id) ?: return@withLock WidgetAtPlace.None
                if (assigned == null) saveBorrowedPlace(root, index, id, place)
                WidgetAtPlace.Found(widget)
            } catch (_: IOException) {
                WidgetAtPlace.NotReadable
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

    override suspend fun keepCopies(newest: Int, picked: Set<HomeWidgetId>) {
        withContext(dispatcher) {
            lock.withLock {
                try {
                    keepCopiesLocked(folder(), newest, picked)
                } catch (_: IOException) {
                    return@withLock
                }
            }
        }
    }

    override suspend fun page(id: HomeWidgetId, area: WidgetArea, key: PageKey): WidgetPage? = withContext(dispatcher) {
        val root = rootOrNull() ?: return@withContext null
        val base = pageBase(root, id, area, key)
        val parsed = readTextOrNull(base.withSuffix(JSON_EXTENSION))?.let(::parsePage) ?: return@withContext null
        val picture = readBytesOrNull(base.withSuffix(PNG_EXTENSION))?.takeIf { it.isNotEmpty() }
            ?: return@withContext null
        val pieces = readPiecesOrNull(base, parsed.pieces) ?: return@withContext null
        WidgetPage(area, key, parsed.texts, picture, pieces)
    }

    override suspend fun keysOf(id: HomeWidgetId, area: WidgetArea): Set<PageKey> = withContext(dispatcher) {
        val root = rootOrNull() ?: return@withContext emptySet()
        storedPages(root, id).filter { it.area == area && isWhole(root, id, it) }.map { it.key }.toSet()
    }

    override suspend fun areasOf(id: HomeWidgetId, key: PageKey): Set<WidgetArea> = withContext(dispatcher) {
        val root = rootOrNull() ?: return@withContext emptySet()
        storedPages(root, id).filter { it.key == key && isWhole(root, id, it) }.map { it.area }.toSet()
    }

    override suspend fun savePage(id: HomeWidgetId, page: WidgetPage): Boolean = withContext(dispatcher) {
        lock.withLock {
            try {
                val root = folder()
                if (readWidget(root, id)?.canHavePage(page.key) == false) return@withLock false
                val widgetFolder = root / "${id.value}"
                fileSystem.createDirectories(widgetFolder)
                val base = pageBase(root, id, page.area, page.key)
                val pngPath = base.withSuffix(PNG_EXTENSION)
                val jsonPath = base.withSuffix(JSON_EXTENSION)
                fileSystem.delete(jsonPath, mustExist = false)
                writeBytesAtomically(pngPath, page.picture)
                writePieces(base, page.pieces)
                writeTextAtomically(jsonPath, pageToJson(page))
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
                    if (fileSystem.exists(base)) fileSystem.deleteRecursively(base)
                } catch (_: IOException) {
                    return@withLock
                }
            }
        }
    }

    override suspend fun keepPages(id: HomeWidgetId, pages: Map<WidgetArea, Set<PageKey>>) {
        withContext(dispatcher) {
            lock.withLock {
                val widgetFolder = (rootOrNull() ?: return@withLock) / "${id.value}"
                if (!fileSystem.exists(widgetFolder)) return@withLock
                val keptNames = keptEntryNames(pages)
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

    override suspend fun widgets(): List<WidgetCopy> = withContext(dispatcher) {
        try {
            val root = folder()
            if (fileSystem.exists(root)) copiesIn(root) else emptyList()
        } catch (_: IOException) {
            emptyList()
        }
    }

    override suspend fun saveDays(id: HomeWidgetId, days: WidgetDays): Boolean = withContext(dispatcher) {
        lock.withLock {
            try {
                val root = folder()
                val widget = readWidget(root, id) ?: return@withLock false
                if (days.days.any { !widget.canHavePage(it.page) }) return@withLock false
                writeTextAtomically(root / "${id.value}" / DAYS_FILE, daysToJson(widget, days))
                true
            } catch (_: IOException) {
                false
            }
        }
    }

    override suspend fun saveForecast(id: HomeWidgetId, forecast: Forecast): Boolean = withContext(dispatcher) {
        lock.withLock {
            try {
                val root = folder()
                readWidget(root, id) ?: return@withLock false
                writeTextAtomically(root / "${id.value}" / FORECAST_FILE, forecast.toJson())
                true
            } catch (_: IOException) {
                false
            }
        }
    }

    override suspend fun forecastOf(id: HomeWidgetId): Forecast? = withContext(dispatcher) {
        try {
            val file = folder() / "${id.value}" / FORECAST_FILE
            val size = fileSystem.metadataOrNull(file)?.size ?: return@withContext null
            if (size > MAX_FORECAST_BYTES) null else parseForecast(fileSystem.read(file) { readUtf8() })
        } catch (_: IOException) {
            null
        }
    }

    private fun copiesIn(root: Path): List<WidgetCopy> = fileSystem.list(root)
        .mapNotNull { it.name.toLongOrNull() }
        .sortedDescending()
        .mapNotNull { readWidgetOrNull(root, HomeWidgetId(it)) }

    private fun deleteRemovedDesigns(widget: DesignOfTheDay, widgetFolder: Path) {
        fileSystem.delete(widgetFolder / DAYS_FILE, mustExist = false)
        fileSystem.list(widgetFolder)
            .filterNot { it.name == WIDGET_FILE || widget.canHavePage(pageKeyIn(it.name)) }
            .forEach { fileSystem.deleteRecursively(it) }
    }

    private fun pageKeyIn(fileName: String): PageKey =
        PageKey(fileName.substringAfter(' ').removeSuffix(PNG_EXTENSION).removeSuffix(JSON_EXTENSION))

    private fun rootOrNull(): Path? = try {
        folder()
    } catch (_: IOException) {
        null
    }

    private fun writePieces(base: Path, pieces: List<TextPicture>) {
        if (fileSystem.exists(base)) fileSystem.deleteRecursively(base)
        if (pieces.isEmpty()) return
        fileSystem.createDirectories(base)
        pieces.forEachIndexed { index, piece -> writeBytesAtomically(base / "$index$PNG_EXTENSION", piece.picture) }
    }

    private fun readPiecesOrNull(base: Path, stored: List<StoredPiece>): List<TextPicture>? = stored.map { piece ->
        val bytes = readBytesOrNull(base / piece.file)?.takeIf { it.isNotEmpty() } ?: return null
        TextPicture(
            name = piece.name,
            text = piece.text,
            left = piece.left,
            top = piece.top,
            width = piece.width,
            height = piece.height,
            advance = piece.advance,
            advances = piece.advances,
            picture = bytes,
        )
    }

    private fun keptEntryNames(pages: Map<WidgetArea, Set<PageKey>>): Set<String> = buildSet {
        add(WIDGET_FILE)
        add(DAYS_FILE)
        add(FORECAST_FILE)
        pages.forEach { (area, keys) ->
            keys.forEach { key ->
                val base = "${area.width}x${area.height} ${key.value}"
                add(base)
                add("$base$PNG_EXTENSION")
                add("$base$JSON_EXTENSION")
            }
        }
    }

    private fun readIndex(root: Path): HomeIndex? {
        val path = root / HOME_FILE
        if (!fileSystem.exists(path)) return null
        return parseHomeIndex(fileSystem.read(path) { readUtf8() })
    }

    private fun saveBorrowedPlace(root: Path, index: HomeIndex, id: HomeWidgetId, place: PlaceId) {
        try {
            writeTextAtomically(root / HOME_FILE, index.borrowed(id, place).toJson())
        } catch (_: IOException) {
            Unit
        }
    }

    private fun readWidget(root: Path, id: HomeWidgetId): WidgetCopy? {
        val path = root / "${id.value}" / WIDGET_FILE
        if (!fileSystem.exists(path)) return null
        return parseWidgetCopy(id, fileSystem.read(path) { readUtf8() })
    }

    private fun readWidgetOrNull(root: Path, id: HomeWidgetId): WidgetCopy? = try {
        readWidget(root, id)
    } catch (_: IOException) {
        null
    }

    private fun storedPages(root: Path, id: HomeWidgetId): List<StoredPage> {
        val files = try {
            fileSystem.list(root / "${id.value}")
        } catch (_: IOException) {
            return emptyList()
        }
        return files.mapNotNull { file ->
            val (widthText, heightText, key) = pageFileName.matchEntire(file.name)?.destructured
                ?: return@mapNotNull null
            val width = widthText.toIntOrNull() ?: return@mapNotNull null
            val height = heightText.toIntOrNull() ?: return@mapNotNull null
            StoredPage(WidgetArea(width, height), PageKey(key))
        }
    }

    private fun isWhole(root: Path, id: HomeWidgetId, page: StoredPage): Boolean {
        val base = pageBase(root, id, page.area, page.key)
        val pictureSize = fileSystem.metadataOrNull(base.withSuffix(PNG_EXTENSION))?.size ?: 0L
        if (pictureSize <= 0L) return false
        val parsed = readTextOrNull(base.withSuffix(JSON_EXTENSION))?.let(::parsePage) ?: return false
        return parsed.pieces.all { (fileSystem.metadataOrNull(base / it.file)?.size ?: 0L) > 0L }
    }

    private fun nextAvailableId(root: Path, index: HomeIndex): Long {
        val existingMax = try {
            fileSystem.list(root).mapNotNull { it.name.toLongOrNull() }.maxOrNull() ?: 0L
        } catch (_: IOException) {
            0L
        }
        return maxOf(index.nextId, existingMax + 1L)
    }

    private fun keepCopiesLocked(root: Path, newest: Int, picked: Set<HomeWidgetId>) {
        if (!fileSystem.exists(root)) return
        val homeFile = root / HOME_FILE
        val index = if (fileSystem.exists(homeFile)) readIndex(root) ?: return else null
        val copies = scanCopies(root)
        val keptIds = copies.keptIds(newest, picked, index)
        val updated = index?.withKeptCopies(copies.readable, keptIds)
        if (updated != null && updated != index) writeTextAtomically(homeFile, updated.toJson())
        deleteFoldersOutside(copies.folders, keptIds)
    }

    private fun scanCopies(root: Path): ScannedCopies {
        val folders = fileSystem.list(root)
            .mapNotNull { path -> path.name.toLongOrNull()?.let { it to path } }
            .sortedByDescending { it.first }
        val readable = mutableListOf<Long>()
        val unreadable = mutableSetOf<Long>()
        folders.forEach { (id, _) ->
            when (inspectWidget(root, HomeWidgetId(id))) {
                WidgetFileState.READABLE -> readable += id
                WidgetFileState.MISSING_OR_DAMAGED -> Unit
                WidgetFileState.UNREADABLE -> unreadable += id
            }
        }
        return ScannedCopies(folders, readable, unreadable)
    }

    private fun ScannedCopies.keptIds(newest: Int, picked: Set<HomeWidgetId>, index: HomeIndex?): Set<Long> =
        buildSet {
            addAll(readable.take(newest))
            picked.forEach { add(it.value) }
            addAll(unreadable)
            index?.ready?.let { add(it.value) }
            index?.asked?.forEach { add(it.value) }
        }

    private fun HomeIndex.withKeptCopies(readable: List<Long>, keptIds: Set<Long>): HomeIndex {
        val restored = readable
            .filter { it in keptIds && it in 1L..Int.MAX_VALUE }
            .associate { PlaceId(it.toInt()) to HomeWidgetId(it) }
        return copy(places = places.filterValues { it.value in keptIds } + restored)
    }

    private fun inspectWidget(root: Path, id: HomeWidgetId): WidgetFileState = try {
        if (readWidget(root, id) != null) WidgetFileState.READABLE else WidgetFileState.MISSING_OR_DAMAGED
    } catch (_: IOException) {
        WidgetFileState.UNREADABLE
    }

    private fun deleteUnusedFolders(root: Path, usedIds: Set<Long>) {
        val children = try {
            fileSystem.list(root)
        } catch (_: IOException) {
            return
        }
        children.forEach { child ->
            val numericId = child.name.toLongOrNull()
            if (numericId != null && numericId !in usedIds && canDeleteFolder(root, numericId)) {
                deleteRecursivelyIgnoringError(child)
            }
        }
    }

    private fun canDeleteFolder(root: Path, id: Long): Boolean =
        inspectWidget(root, HomeWidgetId(id)) != WidgetFileState.UNREADABLE

    private fun deleteFoldersOutside(folders: List<Pair<Long, Path>>, keptIds: Set<Long>) {
        folders.forEach { (id, path) ->
            if (id !in keptIds) deleteRecursivelyIgnoringError(path)
        }
    }

    private fun deleteRecursivelyIgnoringError(path: Path) {
        try {
            fileSystem.deleteRecursively(path)
        } catch (_: IOException) {
            return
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
        flush(temp)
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
