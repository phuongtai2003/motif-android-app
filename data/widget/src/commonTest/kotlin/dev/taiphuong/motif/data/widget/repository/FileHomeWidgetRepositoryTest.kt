package dev.taiphuong.motif.data.widget.repository

import dev.taiphuong.motif.core.testing.fixture.slowMonth
import dev.taiphuong.motif.core.testing.fixture.strawberryClock
import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.design.blocks.BlockLook
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.widget.model.LiveText
import dev.taiphuong.motif.domain.widget.model.LiveTextName
import dev.taiphuong.motif.domain.widget.model.PageKey
import dev.taiphuong.motif.domain.widget.model.PlaceId
import dev.taiphuong.motif.domain.widget.model.TextPlate
import dev.taiphuong.motif.domain.widget.model.WidgetArea
import dev.taiphuong.motif.domain.widget.model.WidgetPage
import dev.taiphuong.motif.domain.widget.model.WidgetSetup
import kotlin.random.Random
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import okio.FileSystem
import okio.Path

class FileHomeWidgetRepositoryTest {
    private val fileSystem: FileSystem = FileSystem.SYSTEM
    private val folder: Path = newTestFolder()
    private val repository = FileHomeWidgetRepository(
        folder = { folder },
        fileSystem = fileSystem,
        dispatcher = Dispatchers.Unconfined,
    )

    @AfterTest
    fun cleanUp() {
        fileSystem.deleteRecursively(folder)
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
        assertEquals(widget, repository.widgetAt(PlaceId(99)))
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
        fileSystem.write(widgetFolder / "406x225 ${halfKey.value}.png") { write(byteArrayOf(9, 8, 7)) }
        fileSystem.write(widgetFolder / "406x225 ${damagedKey.value}.png") { write(byteArrayOf(9, 8, 7)) }
        fileSystem.write(widgetFolder / "406x225 ${damagedKey.value}.json") { writeUtf8("{not valid json") }

        assertNull(repository.page(widget.id, area, halfKey))
        assertNull(repository.page(widget.id, area, damagedKey))
        assertEquals(emptySet(), repository.keysOf(widget.id, area))

        fileSystem.write(widgetFolder / "widget.json") { writeUtf8("damaged") }
        assertNull(repository.widgetAt(PlaceId(1)))
    }

    @Test
    fun `removed places lose their files while kept places and ready widget keep theirs`() = runTest {
        val first = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))
        repository.put(first.id, PlaceId(10))
        val second = assertNotNull(repository.makeReady(slowMonth, WidgetSetup.None))
        repository.put(second.id, PlaceId(20))
        val ready = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))

        repository.keepOnly(setOf(PlaceId(20)))

        assertFalse(fileSystem.exists(folder / "${first.id.value}"))
        assertTrue(fileSystem.exists(folder / "${second.id.value}"))
        assertTrue(fileSystem.exists(folder / "${ready.id.value}"))
        assertEquals(second, repository.widgetAt(PlaceId(20)))
        assertEquals(ready, repository.widgetAt(PlaceId(10)))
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
        fileSystem.createDirectories(folder / "7")
        fileSystem.write(folder / "home.json") { writeUtf8(homeJson) }
        fileSystem.write(folder / "7" / "widget.json") { writeUtf8(version1Widget) }

        val widget = assertNotNull(repository.widgetAt(PlaceId(5)))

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
        assertTrue(fileSystem.exists(folder / "${widget.id.value}" / "widget.json"))
    }

    @Test
    fun `an unknown place keeps the ready widget it took and a later put wins`() = runTest {
        val first = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))
        val place = PlaceId(42)

        assertEquals(first, repository.widgetAt(place))

        val second = assertNotNull(repository.makeReady(slowMonth, WidgetSetup.None))
        assertEquals(first, repository.widgetAt(place))

        assertTrue(repository.put(second.id, place))
        assertEquals(second, repository.widgetAt(place))
    }

    @Test
    fun `keepOnly deletes nothing when home json is damaged`() = runTest {
        val first = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))
        assertTrue(repository.put(first.id, PlaceId(10)))
        val second = assertNotNull(repository.makeReady(slowMonth, WidgetSetup.None))
        fileSystem.write(folder / "home.json") { writeUtf8("{damaged") }

        repository.keepOnly(emptySet())

        assertTrue(fileSystem.exists(folder / "${first.id.value}"))
        assertTrue(fileSystem.exists(folder / "${second.id.value}"))
    }

    @Test
    fun `concurrent savePage calls for the same page leave a valid file`() = runTest {
        val concurrentRepository = FileHomeWidgetRepository(
            folder = { folder },
            fileSystem = fileSystem,
            dispatcher = Dispatchers.Default,
        )
        val widget = assertNotNull(concurrentRepository.makeReady(strawberryClock, WidgetSetup.None))
        val area = WidgetArea(406, 225)
        val key = PageKey("always")

        val results = (1..12).map { index ->
            async(Dispatchers.Default) {
                concurrentRepository.savePage(
                    widget.id,
                    WidgetPage(
                        area,
                        key,
                        emptyList(),
                        ByteArray(16) {
                            index.toByte()
                        },
                    ),
                )
            }
        }.awaitAll()

        assertTrue(results.all { it })
        assertNotNull(concurrentRepository.page(widget.id, area, key))
    }

    private fun newTestFolder(): Path {
        val path = FileSystem.SYSTEM_TEMPORARY_DIRECTORY / "motif-widget-test-${Random.nextInt(Int.MAX_VALUE)}"
        fileSystem.createDirectories(path, mustCreate = true)
        return path
    }
}
