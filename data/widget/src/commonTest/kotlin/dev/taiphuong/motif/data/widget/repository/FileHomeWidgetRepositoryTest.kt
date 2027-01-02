package dev.taiphuong.motif.data.widget.repository

import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.testing.fake.widget.FakeHomeScreen
import dev.taiphuong.motif.core.testing.fake.widget.FakeWeatherService
import dev.taiphuong.motif.core.testing.fake.widget.FakeWidgetPainter
import dev.taiphuong.motif.core.testing.fixture.sampleBlocks
import dev.taiphuong.motif.core.testing.fixture.sampleDesign
import dev.taiphuong.motif.core.testing.fixture.sampleWidgets
import dev.taiphuong.motif.core.testing.fixture.slowMonth
import dev.taiphuong.motif.core.testing.fixture.strawberryClock
import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.design.blocks.BlockLook
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.widget.model.City
import dev.taiphuong.motif.domain.widget.model.DayDesign
import dev.taiphuong.motif.domain.widget.model.DesignOfTheDay
import dev.taiphuong.motif.domain.widget.model.Forecast
import dev.taiphuong.motif.domain.widget.model.ForecastHour
import dev.taiphuong.motif.domain.widget.model.HomeWidget
import dev.taiphuong.motif.domain.widget.model.HomeWidgetId
import dev.taiphuong.motif.domain.widget.model.LiveText
import dev.taiphuong.motif.domain.widget.model.LiveTextName
import dev.taiphuong.motif.domain.widget.model.PageKey
import dev.taiphuong.motif.domain.widget.model.PlaceId
import dev.taiphuong.motif.domain.widget.model.Sky
import dev.taiphuong.motif.domain.widget.model.TextPicture
import dev.taiphuong.motif.domain.widget.model.TextPlate
import dev.taiphuong.motif.domain.widget.model.WidgetArea
import dev.taiphuong.motif.domain.widget.model.WidgetCopy
import dev.taiphuong.motif.domain.widget.model.WidgetDay
import dev.taiphuong.motif.domain.widget.model.WidgetDays
import dev.taiphuong.motif.domain.widget.model.WidgetPage
import dev.taiphuong.motif.domain.widget.model.WidgetSetup
import dev.taiphuong.motif.domain.widget.repository.WidgetAtPlace
import dev.taiphuong.motif.domain.widget.rule.pageKeyOn
import dev.taiphuong.motif.domain.widget.usecase.KeepForecastsFresh
import dev.taiphuong.motif.domain.widget.usecase.KeepWidgetsRight
import kotlin.random.Random
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okio.FileHandle
import okio.FileSystem
import okio.ForwardingFileSystem
import okio.IOException
import okio.Path
import okio.Sink
import okio.Source

private const val COUNTDOWN_OF_EARLIER_VERSION = """
    {
      "version": 1,
      "template": "arranged",
      "title": "Red Gate",
      "slots": {},
      "tokens": {
        "bg": "#FFD8C2", "surface": "#FFF7F0", "surfaceAlpha": 100, "primary": "#C2410C", "accent": "#E8587A",
        "text": "#3A150A", "radius": 20, "blur": 0, "space": 20, "borderWidth": 0, "font": "sans",
        "pressEase": "spring", "pressDuration": 220
      },
      "tags": ["playful", "warm"],
      "blocks": {
        "type": "WIDGET",
        "rows": [
          { "isOnPanel": false, "blocks": [{ "kind": "PICTURE", "lines": [["⛩️"]] }] },
          { "isOnPanel": false, "blocks": [{ "kind": "CAPTION", "lines": [["days until Japan"]] }] }
        ],
        "looks": { "BIG_VALUE": "BIG_VALUE_COLORED" },
        "widget": "COUNTDOWN"
      },
      "day": "2027-06-01"
    }
"""

private const val DAYS_OF_EARLIER_VERSION = """
    {
      "version": 1,
      "title": "Red Gate",
      "kind": "COUNTDOWN",
      "background": -1,
      "textColor": -16777216,
      "areas": [[160, 160]],
      "days": [
        {
          "day": "2027-05-14",
          "page": "always",
          "texts": { "DAYS_LEFT": ["1", "8"] },
          "sentence": "Countdown, 18 days until Japan"
        }
      ]
    }
"""

private const val PAGE_OF_EARLIER_VERSION = """
    {
      "version": 1,
      "texts": [
        {
          "name": "DAYS_LEFT", "left": 12.5, "baseline": 84.0, "width": 110.0, "size": 56.0, "isBold": true,
          "letterSpacing": -1.2, "color": -1, "isCentered": false, "isCapitals": false
        }
      ],
      "pieces": []
    }
"""

private const val FORECAST_OF_ONE_HOUR =
    """{"version":1,"loadedAt":1810281600,"hours":[{"start":1810281600,"celsius":8.4,"code":51,"isDay":true}]}"""

private val daysOfCountdown = WidgetDays(
    areas = listOf(WidgetArea(160, 160)),
    background = -1,
    textColor = -16777216,
    days = listOf(
        WidgetDay(
            day = LocalDate(2027, 5, 14),
            page = PageKey("always"),
            texts = mapOf(LiveTextName.DAYS_LEFT to listOf("1", "8")),
            sentence = "Countdown, 18 days until Japan",
        ),
    ),
)

class FileHomeWidgetRepositoryTest {
    private var failHomeRead = false
    private var unreadableFile: Path? = null
    private var failJsonWrite = false
    private var failDelete = false
    private val operations = mutableListOf<String>()
    private val openedFiles = mutableListOf<String>()
    private val rawFileSystem: FileSystem = FileSystem.SYSTEM
    private val firstDay = LocalDate(2027, 1, 2)
    private val dayDesigns = listOf(
        DayDesign(DesignId(12), sampleBlocks.first().recipe),
        DayDesign(DesignId(5), sampleDesign(5, "Quiet Tide").recipe),
    )
    private val lagoonWeather = sampleWidgets.single { it.blocks?.widget == WidgetKind.WEATHER }
    private val hoiAn = City("Hội An", "Quảng Nam", "Việt Nam", 15.88, 108.33, "Asia/Ho_Chi_Minh")
    private val forecast = Forecast(
        loadedAt = Instant.parse("2027-05-14T08:20:00Z"),
        hours = List(192) {
            ForecastHour(
                Instant.parse("2027-05-13T17:00:00Z") + it.hours,
                it / 4.0 - 20,
                code = it % 4,
                isDay =
                    it % 2 == 0,
            )
        },
    )
    private val folder: Path = newTestFolder()
    private val fileSystem: FileSystem = object : ForwardingFileSystem(rawFileSystem) {
        override fun source(file: Path): Source {
            if (failHomeRead && file == folder / "home.json") throw IOException("I/O error")
            if (file == unreadableFile) throw IOException("I/O error")
            openedFiles += file.name
            return super.source(file)
        }

        override fun sink(file: Path, mustCreate: Boolean): Sink {
            if (failJsonWrite && file.name.endsWith(".json.tmp")) throw IOException("No space left")
            operations += "sink:${file.name}"
            return super.sink(file, mustCreate)
        }

        override fun openReadWrite(file: Path, mustCreate: Boolean, mustExist: Boolean): FileHandle {
            val delegate = super.openReadWrite(file, mustCreate, mustExist)
            return object : FileHandle(readWrite = true) {
                override fun protectedRead(fileOffset: Long, array: ByteArray, arrayOffset: Int, byteCount: Int): Int =
                    delegate.read(fileOffset, array, arrayOffset, byteCount)

                override fun protectedWrite(fileOffset: Long, array: ByteArray, arrayOffset: Int, byteCount: Int) =
                    delegate.write(fileOffset, array, arrayOffset, byteCount)

                override fun protectedFlush() {
                    operations += "flush:${file.name}"
                    delegate.flush()
                }

                override fun protectedResize(size: Long) = delegate.resize(size)

                override fun protectedSize(): Long = delegate.size()

                override fun protectedClose() = delegate.close()
            }
        }

        override fun atomicMove(source: Path, target: Path) {
            operations += "move:${source.name}->${target.name}"
            super.atomicMove(source, target)
        }

        override fun delete(path: Path, mustExist: Boolean) {
            if (failDelete) throw IOException("Delete failed")
            operations += "delete:${path.name}"
            super.delete(path, mustExist)
        }
    }
    private val repository = FileHomeWidgetRepository(
        folder = { folder },
        fileSystem = fileSystem,
        dispatcher = Dispatchers.Unconfined,
    )

    @AfterTest
    fun cleanUp() {
        failHomeRead = false
        unreadableFile = null
        failJsonWrite = false
        failDelete = false
        rawFileSystem.deleteRecursively(folder)
    }

    @Test
    fun `stores and reads a ready widget and its pages with live texts`() = runTest {
        val setup = WidgetSetup.Countdown(LocalDate(2027, 6, 1))
        val widget = assertNotNull(repository.makeReady(strawberryClock, setup))
        val area = WidgetArea(406, 225)
        val key = PageKey("always")
        val text = LiveText(
            name = LiveTextName.TIME,
            left = 12.5f,
            baseline = 84f,
            width = 110f,
            size = 56f,
            isBold = true,
            letterSpacing = -1.2f,
            color = 0xFF33293F.toInt(),
            isCentered = true,
            isCapitals = false,
            plate = TextPlate(color = 0xFF6F5FA8.toInt(), radius = 8f, left = 6f, top = 20f, height = 72f),
        )
        val bytes = byteArrayOf(1, 2, 3, 4)

        assertTrue(repository.savePage(widget.id, WidgetPage(area, key, listOf(text), bytes)))
        assertEquals(WidgetAtPlace.Found(widget), repository.widgetAt(PlaceId(99)))
        assertEquals(setOf(key), repository.keysOf(widget.id, area))

        val loaded = assertNotNull(repository.page(widget.id, area, key))
        assertEquals(area, loaded.area)
        assertEquals(key, loaded.key)
        assertEquals(listOf(text), loaded.texts)
        assertContentEquals(bytes, loaded.picture)
    }

    @Test
    fun `half written and damaged files count as missing`() = runTest {
        val widget = assertNotNull(repository.makeReady(slowMonth, WidgetSetup.None))
        val area = WidgetArea(406, 225)
        val widgetFolder = folder / "${widget.id.value}"
        val halfKey = PageKey("2027-05-14")
        val damagedKey = PageKey("2027-05-15")
        rawFileSystem.write(widgetFolder / "406x225 ${halfKey.value}.png") { write(byteArrayOf(9, 8, 7)) }
        rawFileSystem.write(widgetFolder / "406x225 ${damagedKey.value}.png") { write(byteArrayOf(9, 8, 7)) }
        rawFileSystem.write(widgetFolder / "406x225 ${damagedKey.value}.json") { writeUtf8("{not valid json") }

        assertNull(repository.page(widget.id, area, halfKey))
        assertNull(repository.page(widget.id, area, damagedKey))
        assertEquals(emptySet(), repository.keysOf(widget.id, area))

        rawFileSystem.write(widgetFolder / "widget.json") { writeUtf8("damaged") }
        assertEquals(WidgetAtPlace.None, repository.widgetAt(PlaceId(1)))
    }

    @Test
    fun `removed places lose their files while kept places and ready widget keep theirs`() = runTest {
        val first = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))
        assertTrue(repository.put(first.id, PlaceId(10)))
        val second = assertNotNull(repository.makeReady(slowMonth, WidgetSetup.None))
        assertTrue(repository.put(second.id, PlaceId(20)))
        val ready = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))

        repository.keepOnly { setOf(PlaceId(20)) }

        assertFalse(rawFileSystem.exists(folder / "${first.id.value}"))
        assertTrue(rawFileSystem.exists(folder / "${second.id.value}"))
        assertTrue(rawFileSystem.exists(folder / "${ready.id.value}"))
        assertEquals(WidgetAtPlace.Found(second), repository.widgetAt(PlaceId(20)))
        assertEquals(WidgetAtPlace.Found(ready), repository.widgetAt(PlaceId(10)))
    }

    @Test
    fun `a version 1 file with an unknown member and look is read and survives without a design database`() = runTest {
        val version1Widget = """
            {
              "version": 1,
              "futureField": "ignored",
              "template": "arranged",
              "title": "Red Gate",
              "slots": {},
              "tokens": {
                "bg": "#FFD8C2",
                "surface": "#FFF7F0",
                "primary": "#C2410C",
                "accent": "#E8587A",
                "text": "#3A150A",
                "font": "sans",
                "unknownToken": 42
              },
              "tags": ["playful"],
              "blocks": {
                "type": "WIDGET",
                "widget": "COUNTDOWN",
                "extraBlockField": true,
                "rows": [
                  {
                    "isOnPanel": false,
                    "blocks": [
                      { "kind": "PICTURE", "lines": [["⛩️"]] },
                      { "kind": "CAPTION", "lines": [["days until Japan"]] }
                    ]
                  }
                ],
                "looks": {
                  "BIG_VALUE": "FUTURE_GLOW_LOOK",
                  "UNKNOWN_BLOCK": "SOMETHING"
                }
              },
              "day": "2027-06-01"
            }
        """.trimIndent()
        val homeJson = """{"version":1,"nextId":8,"ready":7,"places":{"5":7},"futureHome":"ignored"}"""
        rawFileSystem.createDirectories(folder / "7")
        rawFileSystem.write(folder / "home.json") { writeUtf8(homeJson) }
        rawFileSystem.write(folder / "7" / "widget.json") { writeUtf8(version1Widget) }

        val found = assertIs<WidgetAtPlace.Found>(repository.widgetAt(PlaceId(5)))

        val widget = assertIs<HomeWidget>(found.widget)
        assertEquals(7L, widget.id.value)
        assertEquals("Red Gate", widget.recipe.title)
        assertEquals(WidgetKind.COUNTDOWN, widget.kind)
        assertEquals(WidgetSetup.Countdown(LocalDate(2027, 6, 1)), widget.setup)
        assertEquals(BlockLook.BIG_VALUE_PLAIN, checkNotNull(widget.recipe.blocks).lookOf(BlockKind.BIG_VALUE))
    }

    @Test
    fun `keepPages deletes past days and removed areas while keeping widget json and wanted pages`() = runTest {
        val widget = assertNotNull(repository.makeReady(slowMonth, WidgetSetup.None))
        val keptArea = WidgetArea(406, 225)
        val oldArea = WidgetArea(195, 225)
        val pastKey = PageKey("2027-05-14")
        val todayKey = PageKey("2027-05-25")
        val futureKey = PageKey("2027-06-10")
        assertTrue(repository.savePage(widget.id, WidgetPage(keptArea, pastKey, emptyList(), byteArrayOf(1))))
        assertTrue(repository.savePage(widget.id, WidgetPage(keptArea, todayKey, emptyList(), byteArrayOf(2))))
        assertTrue(repository.savePage(widget.id, WidgetPage(keptArea, futureKey, emptyList(), byteArrayOf(3))))
        assertTrue(repository.savePage(widget.id, WidgetPage(oldArea, todayKey, emptyList(), byteArrayOf(4))))

        repository.keepPages(widget.id, mapOf(keptArea to setOf(todayKey, futureKey)))

        assertNull(repository.page(widget.id, keptArea, pastKey))
        assertNotNull(repository.page(widget.id, keptArea, todayKey))
        assertNotNull(repository.page(widget.id, keptArea, futureKey))
        assertNull(repository.page(widget.id, oldArea, todayKey))
        assertTrue(rawFileSystem.exists(folder / "${widget.id.value}" / "widget.json"))
    }

    @Test
    fun `an unknown place keeps the ready widget it took and a later put wins`() = runTest {
        val first = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))
        val place = PlaceId(42)

        assertEquals(WidgetAtPlace.Found(first), repository.widgetAt(place))

        val second = assertNotNull(repository.makeReady(slowMonth, WidgetSetup.None))
        assertEquals(WidgetAtPlace.Found(first), repository.widgetAt(place))

        assertTrue(repository.put(second.id, place))
        assertEquals(WidgetAtPlace.Found(second), repository.widgetAt(place))
    }

    @Test
    fun `keepOnly deletes nothing when home json is damaged`() = runTest {
        val first = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))
        assertTrue(repository.put(first.id, PlaceId(10)))
        val second = assertNotNull(repository.makeReady(slowMonth, WidgetSetup.None))
        rawFileSystem.write(folder / "home.json") { writeUtf8("{damaged") }

        repository.keepOnly { emptySet() }

        assertTrue(rawFileSystem.exists(folder / "${first.id.value}"))
        assertTrue(rawFileSystem.exists(folder / "${second.id.value}"))
    }

    @Test
    fun `an unreadable home json writes nothing and preserves installed widgets`() = runTest {
        val place = PlaceId(7)
        val first = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))
        assertTrue(repository.put(first.id, place))
        failHomeRead = true
        assertNull(repository.makeReady(slowMonth, WidgetSetup.None))
        assertFalse(repository.put(first.id, PlaceId(8)))
        assertEquals(WidgetAtPlace.NotReadable, repository.widgetAt(place))
        repository.keepOnly { emptySet() }
        failHomeRead = false

        repository.keepOnly { setOf(place) }

        assertEquals(WidgetAtPlace.Found(first), repository.widgetAt(place))
    }

    @Test
    fun `an unreadable widget json returns not readable`() = runTest {
        val place = PlaceId(7)
        val first = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))
        assertTrue(repository.put(first.id, place))
        unreadableFile = widgetFileOf(first)

        assertEquals(WidgetAtPlace.NotReadable, repository.widgetAt(place))

        unreadableFile = null
        assertEquals(WidgetAtPlace.Found(first), repository.widgetAt(place))
    }

    @Test
    fun `widgetAt for an unknown place returns the widget even when assignment cannot be written`() = runTest {
        val place = PlaceId(7)
        val first = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))
        failJsonWrite = true
        assertEquals(WidgetAtPlace.Found(first), repository.widgetAt(place))
        failJsonWrite = false
        val second = assertNotNull(repository.makeReady(slowMonth, WidgetSetup.None))

        assertEquals(WidgetAtPlace.Found(second), repository.widgetAt(place))
    }

    @Test
    fun `a delayed pin answer still gets its requested design after cleanup and put fails for deleted widgets`() =
        runTest {
            val place = PlaceId(7)
            val first = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))
            assertNotNull(repository.makeReady(slowMonth, WidgetSetup.None))
            repository.keepOnly { setOf(place) }
            assertTrue(repository.put(first.id, place))

            assertEquals(WidgetAtPlace.Found(first), repository.widgetAt(place))

            val gone = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))
            rawFileSystem.deleteRecursively(folder / "${gone.id.value}")
            assertFalse(repository.put(gone.id, PlaceId(99)))
        }

    @Test
    fun `a failed second paint never pairs the new picture with the old live text`() = runTest {
        val area = WidgetArea(406, 225)
        val widget = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))
        val key = PageKey("always")
        val time = LiveText(LiveTextName.TIME, 12f, 84f, 110f, 56f, true, -1.2f, -1, false, false, null)
        val first = WidgetPage(area, key, listOf(time), byteArrayOf(1))
        val second = WidgetPage(area, key, listOf(time.copy(left = 15f)), byteArrayOf(2))
        assertTrue(repository.savePage(widget.id, first))
        failJsonWrite = true
        assertFalse(repository.savePage(widget.id, second))
        failJsonWrite = false

        assertNull(repository.page(widget.id, area, key))
    }

    @Test
    fun `a zero length picture is excluded from keysOf and redrawn on the next update`() = runTest {
        val place = PlaceId(7)
        val area = WidgetArea(406, 225)
        val widget = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))
        val day = LocalDate(2027, 5, 14)
        val home = FakeHomeScreen(currentPlaces = mapOf(place to setOf(area)))
        val keepForecastsFresh = KeepForecastsFresh(home, repository, FakeWeatherService())
        val refresh = KeepWidgetsRight(home, repository, FakeWidgetPainter(), keepForecastsFresh) { day }
        refresh()
        val key = widget.pageKeyOn(day, home.language)
        assertNotNull(repository.page(widget.id, area, key))
        rawFileSystem.write(folder / "${widget.id.value}" / "406x225 always.png") {}
        assertEquals(emptySet(), repository.keysOf(widget.id, area))
        assertNull(repository.page(widget.id, area, key))

        refresh()

        assertNotNull(repository.page(widget.id, area, key))
    }

    @Test
    fun `concurrent savePage calls for the same page leave a valid file`() = runTest {
        val concurrentRepository = FileHomeWidgetRepository(
            folder = { folder },
            fileSystem = rawFileSystem,
            dispatcher = Dispatchers.Default,
        )
        val widget = assertNotNull(concurrentRepository.makeReady(strawberryClock, WidgetSetup.None))
        val area = WidgetArea(406, 225)
        val key = PageKey("always")

        val results = (1..12).map { index ->
            async(Dispatchers.Default) {
                concurrentRepository.savePage(
                    widget.id,
                    WidgetPage(area, key, emptyList(), ByteArray(16) { index.toByte() }),
                )
            }
        }.awaitAll()

        assertTrue(results.all { it })
        assertNotNull(concurrentRepository.page(widget.id, area, key))
    }

    @Test
    fun `atomic writes flush the temporary file to storage before renaming it`() = runTest {
        operations.clear()
        val widget = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))
        val area = WidgetArea(406, 225)
        val key = PageKey("always")
        assertTrue(repository.savePage(widget.id, WidgetPage(area, key, emptyList(), byteArrayOf(1, 2, 3))))

        listOf("widget.json", "home.json", "406x225 always.png", "406x225 always.json").forEach { name ->
            val sinkIndex = operations.indexOf("sink:$name.tmp")
            val flushIndex = operations.indexOf("flush:$name.tmp")
            val moveIndex = operations.indexOf("move:$name.tmp->$name")
            assertTrue(sinkIndex >= 0, "Missing sink for $name in $operations")
            assertTrue(flushIndex > sinkIndex, "Missing flush after sink for $name in $operations")
            assertTrue(moveIndex > flushIndex, "Move before flush for $name in $operations")
        }
    }

    @Test
    fun `keepOnly writes home json only when its content changes`() = runTest {
        val widget = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))
        assertTrue(repository.put(widget.id, PlaceId(10)))
        operations.clear()

        repository.keepOnly { setOf(PlaceId(10)) }
        assertFalse(operations.any { it.contains("home.json") }, "Unexpected home.json write: $operations")

        repository.keepOnly { emptySet() }
        assertTrue(operations.any { it == "move:home.json.tmp->home.json" }, "Missing home.json write: $operations")
    }

    @Test
    fun `areasOf names each area with a whole picture for the key`() = runTest {
        val widget = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))
        val wide = WidgetArea(406, 225)
        val turned = WidgetArea(860, 112)
        val key = PageKey("2027-05-14")
        listOf(wide, turned, WidgetArea(195, 225)).forEach {
            assertTrue(repository.savePage(widget.id, WidgetPage(it, key, emptyList(), byteArrayOf(1))))
        }
        assertTrue(
            repository.savePage(
                widget.id,
                WidgetPage(WidgetArea(300, 300), PageKey("2027-05-15"), emptyList(), byteArrayOf(1)),
            ),
        )
        rawFileSystem.write(folder / "${widget.id.value}" / "195x225 2027-05-14.png") {}

        assertEquals(setOf(wide, turned), repository.areasOf(widget.id, key))
        assertEquals(emptySet(), repository.areasOf(HomeWidgetId(99), key))
    }

    @Test
    fun `borrowing the ready widget for an unknown place does not remove it from asked`() = runTest {
        val first = assertNotNull(repository.makeReady(slowMonth, WidgetSetup.None))
        val second = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))
        val firstPlace = PlaceId(10)
        val secondPlace = PlaceId(20)

        assertEquals(WidgetAtPlace.Found(second), repository.widgetAt(firstPlace))
        assertTrue(repository.put(first.id, firstPlace))
        assertNotNull(repository.makeReady(slowMonth, WidgetSetup.None))
        repository.keepOnly { setOf(firstPlace) }

        assertTrue(repository.put(second.id, secondPlace))
        assertEquals(WidgetAtPlace.Found(second), repository.widgetAt(secondPlace))
    }

    @Test
    fun `deletePage removes json before png and ignores missing files and io errors`() = runTest {
        val widget = assertNotNull(repository.makeReady(slowMonth, WidgetSetup.None))
        val area = WidgetArea(406, 225)
        val removedKey = PageKey("2027-05-14")
        val keptKey = PageKey("2027-05-15")
        assertTrue(repository.savePage(widget.id, WidgetPage(area, removedKey, emptyList(), byteArrayOf(1, 2))))
        assertTrue(repository.savePage(widget.id, WidgetPage(area, keptKey, emptyList(), byteArrayOf(3, 4))))
        operations.clear()

        repository.deletePage(widget.id, area, removedKey)

        val deleteJson = operations.indexOf("delete:406x225 2027-05-14.json")
        val deletePng = operations.indexOf("delete:406x225 2027-05-14.png")
        assertTrue(deleteJson >= 0, "Missing json delete in $operations")
        assertTrue(deletePng > deleteJson, "Expected json delete before png delete in $operations")
        assertNull(repository.page(widget.id, area, removedKey))
        assertFalse(rawFileSystem.exists(folder / "${widget.id.value}" / "406x225 2027-05-14.json"))
        assertFalse(rawFileSystem.exists(folder / "${widget.id.value}" / "406x225 2027-05-14.png"))
        assertNotNull(repository.page(widget.id, area, keptKey))

        repository.deletePage(widget.id, area, removedKey)
        failDelete = true
        repository.deletePage(widget.id, area, keptKey)
        failDelete = false
        assertNotNull(repository.page(widget.id, area, keptKey))
    }

    @Test
    fun `pieces are stored before json and replaced cleanly while pages without json lose their pieces`() = runTest {
        val widget = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))
        val area = WidgetArea(338, 160)
        val key = PageKey("always")
        val firstPieces = listOf(
            TextPicture(
                name = LiveTextName.TIME,
                text = "1",
                left = -4f,
                top = -20f,
                width = 18f,
                height = 30f,
                advance = 14f,
                advances = mapOf("1" to 12.5f, ":" to 13f),
                picture = byteArrayOf(10, 11),
            ),
            TextPicture(
                name = LiveTextName.TIME,
                text = ":",
                left = -4f,
                top = -20f,
                width = 12f,
                height = 30f,
                advance = 8f,
                advances = mapOf("1" to 7.5f),
                picture = byteArrayOf(20, 21),
            ),
        )
        operations.clear()

        assertTrue(repository.savePage(widget.id, WidgetPage(area, key, emptyList(), byteArrayOf(1, 2), firstPieces)))

        val pieceMove = operations.indexOf("move:1.png.tmp->1.png")
        val jsonMove = operations.indexOf("move:338x160 always.json.tmp->338x160 always.json")
        assertTrue(pieceMove >= 0, "Missing piece move in $operations")
        assertTrue(jsonMove > pieceMove, "Expected json move after pieces in $operations")

        val loaded = assertNotNull(repository.page(widget.id, area, key))
        assertEquals(2, loaded.pieces.size)
        assertEquals("1", loaded.pieces[0].text)
        assertEquals(mapOf("1" to 12.5f, ":" to 13f), loaded.pieces[0].advances)
        assertContentEquals(byteArrayOf(10, 11), loaded.pieces[0].picture)
        assertEquals(":", loaded.pieces[1].text)
        assertContentEquals(byteArrayOf(20, 21), loaded.pieces[1].picture)

        val replacement = listOf(
            TextPicture(LiveTextName.TIME, "9", -4f, -20f, 18f, 30f, 15f, emptyMap(), byteArrayOf(30)),
        )
        assertTrue(repository.savePage(widget.id, WidgetPage(area, key, emptyList(), byteArrayOf(3, 4), replacement)))

        val replaced = assertNotNull(repository.page(widget.id, area, key))
        assertEquals(1, replaced.pieces.size)
        assertEquals("9", replaced.pieces.single().text)
        assertContentEquals(byteArrayOf(30), replaced.pieces.single().picture)
        val piecesFolder = folder / "${widget.id.value}" / "338x160 always"
        assertFalse(rawFileSystem.exists(piecesFolder / "1.png"))

        rawFileSystem.delete(folder / "${widget.id.value}" / "338x160 always.json")
        assertNull(repository.page(widget.id, area, key))
        assertEquals(emptySet(), repository.keysOf(widget.id, area))

        repository.keepPages(widget.id, emptyMap())
        assertFalse(rawFileSystem.exists(piecesFolder))

        assertTrue(repository.savePage(widget.id, WidgetPage(area, key, emptyList(), byteArrayOf(5), replacement)))
        assertTrue(rawFileSystem.exists(piecesFolder / "0.png"))
        repository.deletePage(widget.id, area, key)
        assertFalse(rawFileSystem.exists(piecesFolder))
    }

    @Test
    fun `days are stored and replaced and kept by keepPages`() = runTest {
        val widget = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))
        val first = WidgetDays(
            areas = listOf(WidgetArea(160, 160), WidgetArea(338, 160)),
            background = -1,
            textColor = -16777216,
            days = listOf(
                WidgetDay(
                    day = LocalDate(2027, 5, 14),
                    page = PageKey("always"),
                    texts = mapOf(LiveTextName.DAY to listOf("1", "4")),
                    sentence = "Friday, 14 May",
                ),
            ),
        )

        assertTrue(repository.saveDays(widget.id, first))
        assertFalse(repository.saveDays(HomeWidgetId(999), first))

        val daysFile = folder / "${widget.id.value}" / "days.json"
        val firstJson = Json.parseToJsonElement(rawFileSystem.read(daysFile) { readUtf8() }).jsonObject
        assertEquals("Strawberry O'Clock", firstJson["title"]?.jsonPrimitive?.content)
        assertEquals("CLOCK", firstJson["kind"]?.jsonPrimitive?.content)
        assertEquals(2, firstJson["areas"]?.jsonArray?.size)
        assertEquals(
            "2027-05-14",
            firstJson["days"]?.jsonArray?.single()?.jsonObject?.get("day")?.jsonPrimitive?.content,
        )

        val second = first.copy(
            days = listOf(
                WidgetDay(LocalDate(2027, 5, 15), PageKey("always"), emptyMap(), "Saturday, 15 May"),
            ),
        )
        assertTrue(repository.saveDays(widget.id, second))
        val secondJson = Json.parseToJsonElement(rawFileSystem.read(daysFile) { readUtf8() }).jsonObject
        assertEquals(
            "2027-05-15",
            secondJson["days"]?.jsonArray?.single()?.jsonObject?.get("day")?.jsonPrimitive?.content,
        )

        repository.keepPages(widget.id, emptyMap())
        assertTrue(rawFileSystem.exists(daysFile))
    }

    @Test
    fun `the city of a weather widget is stored with the copy`() = runTest {
        val widget = assertNotNull(repository.makeReady(lagoonWeather, WidgetSetup.Weather(hoiAn)))

        assertEquals(listOf<WidgetCopy>(widget), repository.widgets())
        assertEquals(WidgetAtPlace.Found(widget), repository.widgetAt(PlaceId(7)))
    }

    @Test
    fun `the days of a weather widget name its city and the sky of each weather code`() = runTest {
        val widget = assertNotNull(repository.makeReady(lagoonWeather, WidgetSetup.Weather(hoiAn)))

        assertTrue(repository.saveDays(widget.id, WidgetDays(emptyList(), -1, -16777216, emptyList(), weather = hoiAn)))

        val weather = assertNotNull(
            jsonIn(folder / "${widget.id.value}" / "days.json").jsonObject["weather"],
        ).jsonObject
        val skies = assertNotNull(weather["skies"]).jsonArray
        assertEquals(
            Json.parseToJsonElement(
                """{"name": "Hội An", "latitude": 15.88, "longitude": 108.33, "timeZone": "Asia/Ho_Chi_Minh"}""",
            ),
            JsonObject(weather - "skies"),
        )
        assertEquals(Sky.entries.size, skies.size)
        assertEquals(
            Json.parseToJsonElement("""{"codes": [45, 48], "day": "🌫️", "night": "🌫️", "words": "fog"}"""),
            skies[Sky.FOG.ordinal],
        )
    }

    @Test
    fun `a damaged city never costs the widget copy`() = runTest {
        val widget = assertNotNull(repository.makeReady(lagoonWeather, WidgetSetup.Weather(hoiAn)))
        val whole = rawFileSystem.read(widgetFileOf(widget)) { readUtf8() }
        val city = whole.substring(whole.indexOf("\"city\":"))

        listOf(
            "\"city\":null}",
            "\"city\":{}}",
            "\"city\":\"Hoi An\"}",
            city.replace("15.88", "915.88"),
            city.replace("108.33", "null"),
            city.replace("\"name\"", "\"title\""),
        ).forEach { damaged ->
            rawFileSystem.write(widgetFileOf(widget)) { writeUtf8(whole.replace(city, damaged)) }

            assertEquals(listOf<WidgetCopy>(widget.copy(setup = WidgetSetup.None)), repository.widgets(), damaged)
        }
    }

    @Test
    fun `a page of an earlier version is read and the number of a text is stored`() = runTest {
        val widget = assertNotNull(repository.makeReady(lagoonWeather, WidgetSetup.Weather(hoiAn)))
        val area = WidgetArea(406, 225)
        val key = PageKey("always")
        val widgetFolder = folder / "${widget.id.value}"
        rawFileSystem.write(widgetFolder / "406x225 always.png") { write(byteArrayOf(9, 8, 7)) }
        rawFileSystem.write(widgetFolder / "406x225 always.json") { writeUtf8(PAGE_OF_EARLIER_VERSION) }

        val text = assertNotNull(repository.page(widget.id, area, key)).texts.single()
        val third = text.copy(name = LiveTextName.HOUR, number = 2)
        assertTrue(repository.savePage(widget.id, WidgetPage(area, key, listOf(third), byteArrayOf(1))))

        assertEquals(0, text.number)
        assertEquals(listOf(third), assertNotNull(repository.page(widget.id, area, key)).texts)
    }

    @Test
    fun `a forecast is stored and replaced and deleted with the copy`() = runTest {
        val widget = assertNotNull(repository.makeReady(lagoonWeather, WidgetSetup.Weather(hoiAn)))
        assertNull(repository.forecastOf(widget.id))

        assertTrue(repository.saveForecast(widget.id, forecast))
        assertEquals(forecast, repository.forecastOf(widget.id))

        val newer = Forecast(forecast.loadedAt + 3.hours, forecast.hours.drop(1))
        assertTrue(repository.saveForecast(widget.id, newer))
        repository.keepPages(widget.id, emptyMap())
        assertEquals(newer, repository.forecastOf(widget.id))

        repository.makeReady(strawberryClock, WidgetSetup.None)
        repeat(3) { repository.makeReady(strawberryClock, WidgetSetup.None) }
        repository.keepOnly { emptySet() }
        assertNull(repository.forecastOf(widget.id))
        assertFalse(rawFileSystem.exists(folder / "${widget.id.value}"))
        assertFalse(repository.saveForecast(widget.id, forecast))
        assertFalse(rawFileSystem.exists(folder / "${widget.id.value}"))
    }

    @Test
    fun `a forecast that can not be written leaves the old one whole`() = runTest {
        val widget = assertNotNull(repository.makeReady(lagoonWeather, WidgetSetup.Weather(hoiAn)))
        assertTrue(repository.saveForecast(widget.id, forecast))
        failJsonWrite = true

        assertFalse(repository.saveForecast(widget.id, Forecast(forecast.loadedAt + 3.hours, emptyList())))

        assertEquals(forecast, repository.forecastOf(widget.id))
    }

    @Test
    fun `a damaged forecast is none`() = runTest {
        val widget = assertNotNull(repository.makeReady(lagoonWeather, WidgetSetup.Weather(hoiAn)))
        val file = folder / "${widget.id.value}" / "forecast.json"
        rawFileSystem.write(file) { writeUtf8(FORECAST_OF_ONE_HOUR) }
        assertEquals(8.4, assertNotNull(repository.forecastOf(widget.id)).hours.single().celsius)

        listOf(
            "",
            "{half",
            "[]",
            FORECAST_OF_ONE_HOUR.replace("8.4", "null"),
            FORECAST_OF_ONE_HOUR.replace("8.4", "1e999"),
            FORECAST_OF_ONE_HOUR.replace("8.4", "\"8.4\""),
            FORECAST_OF_ONE_HOUR.replace("51", "5.1"),
            FORECAST_OF_ONE_HOUR.replace("\"loadedAt\":1810281600", "\"loadedAt\":1e300"),
            FORECAST_OF_ONE_HOUR.replace("\"start\":1810281600", "\"start\":-1"),
            FORECAST_OF_ONE_HOUR.replace("\"version\":1", "\"version\":2"),
            FORECAST_OF_ONE_HOUR.replace("\"version\":1,", ""),
            """{"version":1,"loadedAt":1810281600,"hours":[]}""",
        ).forEach { damaged ->
            rawFileSystem.write(file) { writeUtf8(damaged) }

            assertNull(repository.forecastOf(widget.id), damaged)
        }
        unreadableFile = file
        assertNull(repository.forecastOf(widget.id))
    }

    @Test
    fun `a forecast file over 64 KB is none and is not opened`() = runTest {
        val widget = assertNotNull(repository.makeReady(lagoonWeather, WidgetSetup.Weather(hoiAn)))
        val file = folder / "${widget.id.value}" / "forecast.json"
        val spaces = " ".repeat(64 * 1024 - FORECAST_OF_ONE_HOUR.length)
        rawFileSystem.write(file) { writeUtf8(FORECAST_OF_ONE_HOUR + spaces) }
        assertNotNull(repository.forecastOf(widget.id))
        openedFiles.clear()

        rawFileSystem.write(file) { writeUtf8("$FORECAST_OF_ONE_HOUR$spaces ") }

        assertNull(repository.forecastOf(widget.id))
        assertEquals(emptyList(), openedFiles)
    }

    @Test
    fun `widgets lists copies newest first and works inside keepOnly without deadlocking`() = runTest {
        assertEquals(emptyList(), repository.widgets())
        val first = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))
        val second = assertNotNull(repository.makeReady(slowMonth, WidgetSetup.None))
        val third = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))
        listOf(first, second, third).forEach { assertTrue(repository.put(it.id, PlaceId(it.id.value.toInt()))) }

        assertEquals(listOf(third, second, first), repository.widgets())

        repository.keepOnly {
            repository.widgets().take(2).map { PlaceId(it.id.value.toInt()) }.toSet()
        }

        assertEquals(listOf(third, second), repository.widgets())
    }

    @Test
    fun `widgets lists the readable copies when one cannot be read`() = runTest {
        val first = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))
        val second = assertNotNull(repository.makeReady(slowMonth, WidgetSetup.None))
        val third = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))
        unreadableFile = widgetFileOf(second)

        assertEquals(listOf(third, first), repository.widgets())
    }

    @Test
    fun `unreachable folder fails without throwing`() = runTest {
        val unreachable = FileHomeWidgetRepository(
            folder = { throw IOException("No shared folder") },
            fileSystem = rawFileSystem,
            dispatcher = Dispatchers.Unconfined,
        )
        val id = HomeWidgetId(1)
        val area = WidgetArea(160, 160)
        val key = PageKey("always")

        assertNull(unreachable.makeReady(strawberryClock, WidgetSetup.None))
        assertEquals(emptyList(), unreachable.widgets())
        assertEquals(WidgetAtPlace.NotReadable, unreachable.widgetAt(PlaceId(1)))
        assertFalse(unreachable.put(id, PlaceId(1)))
        unreachable.keepOnly { emptySet() }
        unreachable.keepCopies(10, emptySet())
        assertNull(unreachable.page(id, area, key))
        assertEquals(emptySet(), unreachable.keysOf(id, area))
        assertEquals(emptySet(), unreachable.areasOf(id, key))
        assertFalse(unreachable.savePage(id, WidgetPage(area, key, emptyList(), byteArrayOf(1))))
        assertFalse(unreachable.saveDays(id, WidgetDays(listOf(area), -1, -16777216, emptyList())))
        assertFalse(unreachable.saveForecast(id, forecast))
        assertNull(unreachable.forecastOf(id))
        unreachable.deletePage(id, area, key)
        unreachable.keepPages(id, emptyMap())
    }

    @Test
    fun `stored pages skip files whose width or height overflows Int`() = runTest {
        val widget = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))
        val area = WidgetArea(406, 225)
        val key = PageKey("always")
        assertTrue(repository.savePage(widget.id, WidgetPage(area, key, emptyList(), byteArrayOf(1))))
        val widgetFolder = folder / "${widget.id.value}"
        rawFileSystem.write(widgetFolder / "99999999999x225 always.json") { writeUtf8("{}") }
        rawFileSystem.write(widgetFolder / "406x99999999999 always.json") { writeUtf8("{}") }

        assertEquals(setOf(key), repository.keysOf(widget.id, area))
        assertEquals(setOf(area), repository.areasOf(widget.id, key))
    }

    @Test
    fun `keepOnly deletes readable missing and damaged copies while keeping one whose widget json cannot be read`() =
        runTest {
            val readable = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))
            assertTrue(repository.put(readable.id, PlaceId(10)))
            val unreadable = assertNotNull(repository.makeReady(slowMonth, WidgetSetup.None))
            assertTrue(repository.put(unreadable.id, PlaceId(20)))
            val missing = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))
            assertTrue(repository.put(missing.id, PlaceId(30)))
            val damaged = assertNotNull(repository.makeReady(slowMonth, WidgetSetup.None))
            assertTrue(repository.put(damaged.id, PlaceId(40)))
            val kept = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))
            assertTrue(repository.put(kept.id, PlaceId(50)))
            rawFileSystem.delete(widgetFileOf(missing))
            rawFileSystem.write(widgetFileOf(damaged)) { writeUtf8("{damaged") }
            unreadableFile = widgetFileOf(unreadable)

            repository.keepOnly { setOf(PlaceId(50)) }

            assertFalse(rawFileSystem.exists(folder / "${readable.id.value}"))
            assertTrue(rawFileSystem.exists(folder / "${unreadable.id.value}"))
            assertFalse(rawFileSystem.exists(folder / "${missing.id.value}"))
            assertFalse(rawFileSystem.exists(folder / "${damaged.id.value}"))
            assertTrue(rawFileSystem.exists(folder / "${kept.id.value}"))
        }

    @Test
    fun `keepCopies keeps picked and newest copies even after home json was damaged and rebuilt`() = runTest {
        val copies = List(12) {
            assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None)).also { widget ->
                assertTrue(repository.put(widget.id, PlaceId(widget.id.value.toInt())))
            }
        }
        rawFileSystem.write(folder / "home.json") { writeUtf8("{damaged") }
        val newest = assertNotNull(repository.makeReady(slowMonth, WidgetSetup.None))
        assertTrue(repository.put(newest.id, PlaceId(newest.id.value.toInt())))

        repository.keepCopies(newest = 10, picked = setOf(copies.first().id))

        assertTrue(rawFileSystem.exists(folder / "${copies.first().id.value}"))
        assertFalse(rawFileSystem.exists(folder / "${copies[1].id.value}"))
        assertFalse(rawFileSystem.exists(folder / "${copies[2].id.value}"))
        (3..11).forEach { index ->
            assertTrue(rawFileSystem.exists(folder / "${copies[index].id.value}"))
        }
        assertTrue(rawFileSystem.exists(folder / "${newest.id.value}"))
        assertEquals(WidgetAtPlace.Found(copies.first()), repository.widgetAt(PlaceId(copies.first().id.value.toInt())))
    }

    @Test
    fun `keepCopies deletes nothing while home json is damaged and keeps unreadable widget json`() = runTest {
        val readableOld = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))
        val unreadableOld = assertNotNull(repository.makeReady(slowMonth, WidgetSetup.None))
        val missingOld = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))
        val damagedOld = assertNotNull(repository.makeReady(slowMonth, WidgetSetup.None))
        val newestTwo = List(2) { assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None)) }
        (listOf(readableOld, unreadableOld, missingOld, damagedOld) + newestTwo).forEach { widget ->
            assertTrue(repository.put(widget.id, PlaceId(widget.id.value.toInt())))
        }
        rawFileSystem.delete(widgetFileOf(missingOld))
        rawFileSystem.write(widgetFileOf(damagedOld)) { writeUtf8("{damaged") }
        unreadableFile = widgetFileOf(unreadableOld)

        repository.keepCopies(newest = 2, picked = emptySet())

        assertFalse(rawFileSystem.exists(folder / "${readableOld.id.value}"))
        assertTrue(rawFileSystem.exists(folder / "${unreadableOld.id.value}"))
        assertFalse(rawFileSystem.exists(folder / "${missingOld.id.value}"))
        assertFalse(rawFileSystem.exists(folder / "${damagedOld.id.value}"))
        newestTwo.forEach { assertTrue(rawFileSystem.exists(folder / "${it.id.value}")) }

        unreadableFile = null
        rawFileSystem.write(folder / "home.json") { writeUtf8("{damaged") }
        repository.keepCopies(newest = 1, picked = emptySet())

        assertTrue(rawFileSystem.exists(folder / "${unreadableOld.id.value}"))
        newestTwo.forEach { assertTrue(rawFileSystem.exists(folder / "${it.id.value}")) }
    }

    @Test
    fun `a countdown that an earlier version wrote is read and both of its files are still written the same`() =
        runTest {
            val countdown = HomeWidget(
                id = HomeWidgetId(1),
                recipe = sampleWidgets.first { it.blocks?.widget == WidgetKind.COUNTDOWN },
                setup = WidgetSetup.Countdown(LocalDate(2027, 6, 1)),
            )
            rawFileSystem.createDirectories(folder / "1")
            rawFileSystem.write(folder / "home.json") { writeUtf8("""{"version":1,"nextId":2,"ready":1}""") }
            rawFileSystem.write(folder / "1" / "widget.json") { writeUtf8(COUNTDOWN_OF_EARLIER_VERSION) }

            assertEquals(WidgetAtPlace.Found(countdown), repository.widgetAt(PlaceId(5)))

            val written = assertNotNull(repository.makeReady(countdown.recipe, countdown.setup))
            assertTrue(repository.saveDays(written.id, daysOfCountdown))
            assertEquals(
                Json.parseToJsonElement(COUNTDOWN_OF_EARLIER_VERSION),
                jsonIn(folder / "${written.id.value}" / "widget.json"),
            )
            assertEquals(
                Json.parseToJsonElement(DAYS_OF_EARLIER_VERSION),
                jsonIn(folder / "${written.id.value}" / "days.json"),
            )
        }

    @Test
    fun `the design of the day is stored and read again`() = runTest {
        val stored = assertNotNull(repository.makeDesignOfTheDayReady(dayDesigns, firstDay))

        assertEquals(DesignOfTheDay(HomeWidgetId(1), dayDesigns, firstDay), stored)
        assertEquals(WidgetAtPlace.Found(stored), repository.widgetAt(PlaceId(3)))
        assertEquals(listOf<WidgetCopy>(stored), repository.widgets())
    }

    @Test
    fun `the design of the day keeps its changed designs also when none is left`() = runTest {
        val stored = assertNotNull(repository.makeDesignOfTheDayReady(dayDesigns, firstDay))
        val changed = stored.copy(designs = dayDesigns.take(1), firstDay = LocalDate(2027, 1, 9))
        val empty = stored.copy(designs = emptyList())

        assertTrue(repository.changeDesigns(changed))
        assertEquals(listOf<WidgetCopy>(changed), repository.widgets())
        assertTrue(repository.changeDesigns(empty))
        assertEquals(listOf<WidgetCopy>(empty), repository.widgets())
    }

    @Test
    fun `made ready again the design of the day is the same copy and the next widget gets a new number`() = runTest {
        val first = assertNotNull(repository.makeDesignOfTheDayReady(dayDesigns, firstDay))
        val clock = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))
        rawFileSystem.deleteRecursively(folder / "${clock.id.value}")

        val again = repository.makeDesignOfTheDayReady(dayDesigns.take(1), LocalDate(2027, 1, 9))

        assertEquals(first, again)
        assertEquals(WidgetAtPlace.Found(first), repository.widgetAt(PlaceId(8)))
        assertEquals(HomeWidgetId(3), repository.makeReady(strawberryClock, WidgetSetup.None)?.id)
    }

    @Test
    fun `a design of the day that is gone is not written`() = runTest {
        val gone = DesignOfTheDay(HomeWidgetId(4), dayDesigns, firstDay)

        assertFalse(repository.changeDesigns(gone))

        assertFalse(rawFileSystem.exists(folder / "4"))
    }

    @Test
    fun `the design of the day answers without throwing when nothing can be written`() = runTest {
        val stored = assertNotNull(repository.makeDesignOfTheDayReady(dayDesigns, firstDay))
        failJsonWrite = true

        assertFalse(repository.changeDesigns(stored.copy(designs = emptyList())))
        assertNull(repository.makeDesignOfTheDayReady(dayDesigns, firstDay))

        assertEquals(listOf<WidgetCopy>(stored), repository.widgets())
    }

    @Test
    fun `the days of the design of the day name it and its kind`() = runTest {
        val widget = assertNotNull(repository.makeDesignOfTheDayReady(dayDesigns, firstDay))
        val days = WidgetDays(listOf(WidgetArea(160, 160)), background = -1, textColor = -16777216, days = emptyList())

        assertTrue(repository.saveDays(widget.id, days))

        val json = jsonIn(folder / "${widget.id.value}" / "days.json").jsonObject
        assertEquals("Design of the day", json["title"]?.jsonPrimitive?.content)
        assertEquals("DESIGN_OF_THE_DAY", json["kind"]?.jsonPrimitive?.content)
    }

    @Test
    fun `a removed design loses the days first and then its pictures before the copy is written`() = runTest {
        val widget = storeDesignsWithPictures()
        rawFileSystem.write(folderOf(widget) / "160x160 design 5.png.tmp") { writeUtf8("half") }
        operations.clear()

        assertTrue(repository.changeDesigns(widget.copy(designs = dayDesigns.take(1))))

        assertEquals("delete:days.json", operations.first())
        assertEquals("move:widget.json.tmp->widget.json", operations.last())
        assertEquals(
            setOf("widget.json", "160x160 design 12.json", "160x160 design 12.png") +
                setOf("338x354 design 12.json", "338x354 design 12.png"),
            filesOf(widget),
        )
    }

    @Test
    fun `a removal that stops before the copy is written can be made again`() = runTest {
        val widget = storeDesignsWithPictures()
        val smaller = widget.copy(designs = dayDesigns.take(1))
        failJsonWrite = true

        assertFalse(repository.changeDesigns(smaller))

        assertEquals(listOf<WidgetCopy>(widget), repository.widgets())
        assertFalse(filesOf(widget).any { it == "days.json" || "design 5" in it })
        failJsonWrite = false
        assertTrue(repository.changeDesigns(smaller))
        assertEquals(listOf<WidgetCopy>(smaller), repository.widgets())
    }

    @Test
    fun `a removed design stays in the copy while its pictures can not be deleted`() = runTest {
        val widget = storeDesignsWithPictures()
        failDelete = true

        assertFalse(repository.changeDesigns(widget.copy(designs = dayDesigns.take(1))))

        assertEquals(listOf<WidgetCopy>(widget), repository.widgets())
    }

    @Test
    fun `an added design keeps the days and all pictures`() = runTest {
        val widget = storeDesignsWithPictures()
        val files = filesOf(widget)
        val added = DayDesign(DesignId(20), sampleDesign(20, "Tidal Glass").recipe)

        assertTrue(repository.changeDesigns(widget.copy(designs = listOf(added) + dayDesigns)))

        assertEquals(files, filesOf(widget))
    }

    @Test
    fun `a late picture of a removed design is not stored`() = runTest {
        val widget = storeDesignsWithPictures()
        repository.changeDesigns(widget.copy(designs = dayDesigns.take(1)))

        assertFalse(repository.savePage(widget.id, pageOf("design 5", WidgetArea(160, 160))))

        assertEquals(emptySet(), repository.areasOf(widget.id, PageKey("design 5")))
    }

    @Test
    fun `the picture without a design is stored only while the copy has none`() = runTest {
        val widget = storeDesignsWithPictures()
        val page = pageOf("none", WidgetArea(160, 160))

        assertFalse(repository.savePage(widget.id, page))
        repository.changeDesigns(widget.copy(designs = emptyList()))
        assertTrue(repository.savePage(widget.id, page))

        assertEquals(setOf(WidgetArea(160, 160)), repository.areasOf(widget.id, PageKey("none")))
    }

    @Test
    fun `late days that name a removed design are not stored`() = runTest {
        val widget = storeDesignsWithPictures()
        repository.changeDesigns(widget.copy(designs = dayDesigns.take(1)))

        assertFalse(repository.saveDays(widget.id, daysOf("design 12", "design 5")))

        assertFalse("days.json" in filesOf(widget))
        assertTrue(repository.saveDays(widget.id, daysOf("design 12")))
    }

    @Test
    fun `keepCopies keeps a picked copy whose days are gone`() = runTest {
        val widget = storeDesignsWithPictures()
        repeat(2) { repository.makeReady(strawberryClock, WidgetSetup.None) }
        val smaller = widget.copy(designs = dayDesigns.take(1))
        repository.changeDesigns(smaller)
        assertFalse("days.json" in filesOf(widget))

        repository.keepCopies(newest = 1, picked = setOf(widget.id))

        assertEquals(WidgetAtPlace.Found(smaller), repository.widgetAt(PlaceId(widget.id.value.toInt())))
    }

    private suspend fun storeDesignsWithPictures(): DesignOfTheDay {
        val widget = assertNotNull(repository.makeDesignOfTheDayReady(dayDesigns, firstDay))
        listOf("design 12", "design 5").forEach { key ->
            listOf(WidgetArea(160, 160), WidgetArea(338, 354)).forEach { area ->
                assertTrue(repository.savePage(widget.id, pageOf(key, area)))
            }
        }
        assertTrue(repository.saveDays(widget.id, daysOf("design 12", "design 5")))
        return widget
    }

    private fun pageOf(key: String, area: WidgetArea) = WidgetPage(area, PageKey(key), emptyList(), byteArrayOf(1))

    private fun daysOf(vararg keys: String) = WidgetDays(
        areas = listOf(WidgetArea(160, 160)),
        background = -1,
        textColor = -16777216,
        days = keys.mapIndexed { index, key ->
            WidgetDay(LocalDate(2027, 1, 2 + index), PageKey(key), texts = emptyMap(), sentence = key)
        },
    )

    private fun folderOf(widget: WidgetCopy): Path = folder / "${widget.id.value}"

    private fun filesOf(widget: WidgetCopy): Set<String> =
        rawFileSystem.list(folderOf(widget)).map { it.name }.toSet()

    private fun jsonIn(file: Path): JsonElement = Json.parseToJsonElement(rawFileSystem.read(file) { readUtf8() })

    private fun widgetFileOf(widget: HomeWidget): Path = folder / "${widget.id.value}" / "widget.json"

    private fun newTestFolder(): Path {
        val path = FileSystem.SYSTEM_TEMPORARY_DIRECTORY / "motif-widget-test-${Random.nextInt(Int.MAX_VALUE)}"
        rawFileSystem.createDirectories(path, mustCreate = true)
        return path
    }
}
