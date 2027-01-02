package dev.taiphuong.motif.feature.widget.impl.homescreen

import dev.taiphuong.motif.core.testing.fake.widget.FakeHomeWidgetRepository
import dev.taiphuong.motif.core.testing.fake.widget.FakeWeatherService
import dev.taiphuong.motif.core.testing.fake.widget.FakeWidgetPainter
import dev.taiphuong.motif.core.testing.fixture.copenhagen
import dev.taiphuong.motif.core.testing.fixture.forecastLoadedAt
import dev.taiphuong.motif.core.testing.fixture.sampleWidgets
import dev.taiphuong.motif.core.testing.fixture.slowMonth
import dev.taiphuong.motif.core.testing.fixture.strawberryClock
import dev.taiphuong.motif.domain.design.blocks.ARRANGED_TEMPLATE
import dev.taiphuong.motif.domain.design.blocks.defaultTokens
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.design.widget.readWidget
import dev.taiphuong.motif.domain.widget.model.HomeWidgetId
import dev.taiphuong.motif.domain.widget.model.LiveTextName
import dev.taiphuong.motif.domain.widget.model.PageKey
import dev.taiphuong.motif.domain.widget.model.PlaceId
import dev.taiphuong.motif.domain.widget.model.WidgetArea
import dev.taiphuong.motif.domain.widget.model.WidgetCopy
import dev.taiphuong.motif.domain.widget.model.WidgetDay
import dev.taiphuong.motif.domain.widget.model.WidgetPage
import dev.taiphuong.motif.domain.widget.model.WidgetSetup
import dev.taiphuong.motif.domain.widget.repository.HomeWidgetRepository
import dev.taiphuong.motif.domain.widget.repository.WidgetAtPlace
import dev.taiphuong.motif.domain.widget.rule.pageKeyOn
import dev.taiphuong.motif.domain.widget.rule.weatherAt
import dev.taiphuong.motif.domain.widget.usecase.KeepForecastsFresh
import dev.taiphuong.motif.domain.widget.usecase.KeepWidgetsRight
import dev.taiphuong.motif.feature.widget.api.PhoneWidgets
import dev.taiphuong.motif.feature.widget.impl.savedDesigns
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import platform.Foundation.NSLocale

class IosHomeScreenTest {
    private val expectedAreas = setOf(WidgetArea(160, 160), WidgetArea(338, 160), WidgetArea(338, 354))
    private val dateRecipe = Recipe(
        template = ARRANGED_TEMPLATE,
        title = "Olive Day",
        slots = emptyMap(),
        tokens = defaultTokens,
        tags = listOf("earthy"),
        blocks = checkNotNull(readWidget("art: 🌿", WidgetKind.DATE)),
    )
    private val sampleDay = LocalDate(2027, 5, 14)
    private val countdownRecipe = sampleWidgets.first { it.blocks?.widget == WidgetKind.COUNTDOWN }
    private val progressRecipe = sampleWidgets.first { it.blocks?.widget == WidgetKind.PROGRESS }
    private val quoteRecipe = Recipe(
        template = ARRANGED_TEMPLATE,
        title = "Ember Pages",
        slots = emptyMap(),
        tokens = defaultTokens,
        tags = listOf("editorial"),
        blocks = checkNotNull(
            readWidget(
                "art: 📖\nlabel: Today's line\ntitle: Ink brings imagination alive\ntitle: Quiet pages hold bright ideas",
                WidgetKind.QUOTE,
            ),
        ),
    )

    @Test
    fun `shows all widget kinds and asks by hand`() = runTest {
        val repository = FakeHomeWidgetRepository()
        val phoneWidgets = FakePhoneWidgets()
        val homeScreen = IosHomeScreen(repository, phoneWidgets, today = { LocalDate(2027, 5, 14) })
        val widget = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))
        val preview = WidgetPage(WidgetArea(338, 160), PageKey("always"), emptyList(), byteArrayOf(1))

        assertEquals(WidgetKind.entries.toSet(), homeScreen.kinds)
        assertFalse(homeScreen.askToAdd(widget, preview))
        assertEquals(WidgetAtPlace.Found(widget), repository.widgetAt(PlaceId(widget.id.value.toInt())))

        homeScreen.showUpdates()
        assertEquals(1, phoneWidgets.reloads)
    }

    @Test
    fun `the days of a weather widget name its city and other kinds name none`() = runTest {
        val repository = FakeHomeWidgetRepository()
        val homeScreen = IosHomeScreen(repository, FakePhoneWidgets(), today = { sampleDay })
        val lagoonWeather = sampleWidgets.first { it.blocks?.widget == WidgetKind.WEATHER }
        val weather = assertNotNull(repository.makeReady(lagoonWeather, WidgetSetup.Weather(copenhagen)))
        val clock = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))
        listOf(weather, clock).forEach {
            repository.put(it.id, PlaceId(it.id.value.toInt()))
            storeAllAreas(repository, it, sampleDay, homeScreen.language)
            homeScreen.update(PlaceId(it.id.value.toInt()))
        }

        assertEquals(copenhagen, assertNotNull(repository.savedDays[weather.id]).weather)
        assertNull(assertNotNull(repository.savedDays[clock.id]).weather)
    }

    @Test
    fun `Motif leaves the forecasts to the widgets and shows the weather of now as the phone writes it`() {
        val now = Instant.parse("2027-05-14T12:10:00Z")
        val homeScreen = IosHomeScreen(FakeHomeWidgetRepository(), FakePhoneWidgets(), now = { now })
        val forecast = forecastLoadedAt(now)

        assertTrue(homeScreen.widgetsLoadForecasts)
        assertEquals(
            weatherAt(now, forecast, copenhagen, phoneUsesFahrenheit(), phoneUsesTwelveHours()),
            homeScreen.weatherNow(copenhagen, forecast),
        )
    }

    @Test
    fun `the unit and the clock follow the country of the phone`() {
        val countries = listOf("en_US", "en_GB", "de_DE", "fr_CA").map(::NSLocale)

        assertEquals(listOf(true, false, false, false), countries.map(::phoneUsesFahrenheit))
        assertEquals(listOf(true, false, false, false), countries.map(::phoneUsesTwelveHours))
    }

    @Test
    fun `days of each kind cross 31 December and 29 February 2028 accurately`() = runTest {
        val repository = FakeHomeWidgetRepository()
        val newYearsEve = LocalDate(2027, 12, 31)
        val leapDay = LocalDate(2028, 2, 29)
        var currentDay = newYearsEve
        val homeScreen =
            IosHomeScreen(repository, FakePhoneWidgets(), today = { currentDay }, currentLanguage = { "en-US" })

        val clock = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))
        val date = assertNotNull(repository.makeReady(dateRecipe, WidgetSetup.None))
        val countdown =
            assertNotNull(repository.makeReady(countdownRecipe, WidgetSetup.Countdown(LocalDate(2028, 1, 1))))
        val month = assertNotNull(repository.makeReady(slowMonth, WidgetSetup.None))
        val progress = assertNotNull(repository.makeReady(progressRecipe, WidgetSetup.None))
        val quote = assertNotNull(repository.makeReady(quoteRecipe, WidgetSetup.None))
        listOf(clock, date, countdown, month, progress, quote).forEach {
            repository.put(it.id, PlaceId(it.id.value.toInt()))
            storeAllAreas(repository, it, newYearsEve, "en-US")
            homeScreen.update(PlaceId(it.id.value.toInt()))
        }

        val clockDays = assertNotNull(repository.savedDays[clock.id])
        assertEquals(402, clockDays.days.size)
        assertEquals(LocalDate(2027, 12, 29), clockDays.days[0].day)
        assertEquals(LocalDate(2027, 12, 30), clockDays.days[1].day)
        assertEquals(LocalDate(2027, 12, 31), clockDays.days[2].day)
        assertEquals(LocalDate(2028, 1, 1), clockDays.days[3].day)
        assertEquals(PageKey("always"), clockDays.days[2].page)
        assertEquals("", clockDays.days[2].sentence)

        val dateDays = assertNotNull(repository.savedDays[date.id])
        assertEquals(402, dateDays.days.size)
        assertEquals(LocalDate(2027, 12, 29), dateDays.days[0].day)
        assertEquals(LocalDate(2027, 12, 30), dateDays.days[1].day)
        assertEquals(PageKey("en-US"), dateDays.days[2].page)
        assertEquals(
            mapOf(
                LiveTextName.WEEKDAY to listOf("5"),
                LiveTextName.MONTH to listOf("12"),
                LiveTextName.DAY to listOf("3", "1"),
            ),
            dateDays.days[2].texts,
        )
        assertEquals(
            mapOf(
                LiveTextName.WEEKDAY to listOf("6"),
                LiveTextName.MONTH to listOf("1"),
                LiveTextName.DAY to listOf("1"),
            ),
            dateDays.days[3].texts,
        )
        assertEquals(LocalDate(2028, 2, 29), dateDays.days[62].day)
        assertEquals(
            mapOf(
                LiveTextName.WEEKDAY to listOf("2"),
                LiveTextName.MONTH to listOf("2"),
                LiveTextName.DAY to listOf("2", "9"),
            ),
            dateDays.days[62].texts,
        )
        assertEquals(LocalDate(2028, 3, 1), dateDays.days[63].day)

        val countdownDays = assertNotNull(repository.savedDays[countdown.id])
        assertEquals(402, countdownDays.days.size)
        assertEquals(listOf("3"), countdownDays.days[0].texts[LiveTextName.DAYS_LEFT])
        assertEquals(listOf("2"), countdownDays.days[1].texts[LiveTextName.DAYS_LEFT])
        assertEquals(listOf("1"), countdownDays.days[2].texts[LiveTextName.DAYS_LEFT])
        assertEquals(listOf("0"), countdownDays.days[3].texts[LiveTextName.DAYS_LEFT])
        assertEquals(listOf("0"), countdownDays.days[4].texts[LiveTextName.DAYS_LEFT])
        assertEquals("Countdown, 2 days until Japan", countdownDays.days[1].sentence)
        assertEquals("Countdown, 1 day until Japan", countdownDays.days[2].sentence)
        assertEquals("Countdown, 0 days until Japan", countdownDays.days[3].sentence)

        val monthDays = assertNotNull(repository.savedDays[month.id])
        assertEquals(42, monthDays.days.size)
        assertEquals(LocalDate(2027, 12, 29), monthDays.days[0].day)
        assertEquals(LocalDate(2027, 12, 30), monthDays.days[1].day)
        assertEquals(PageKey("2027-12-31"), monthDays.days[2].page)
        assertEquals(PageKey("2028-01-01"), monthDays.days[3].page)
        assertEquals("Month, December 31, 2027", monthDays.days[2].sentence)
        assertEquals("Month, January 1, 2028", monthDays.days[3].sentence)
        assertEquals(LocalDate(2028, 2, 8), monthDays.days.last().day)

        val progressDays = assertNotNull(repository.savedDays[progress.id])
        assertEquals(42, progressDays.days.size)
        assertEquals(PageKey("2027-12-31"), progressDays.days[2].page)
        assertEquals("Progress, 100% of 2027", progressDays.days[2].sentence)
        assertEquals("Progress, 0% of 2028", progressDays.days[3].sentence)

        val quoteDays = assertNotNull(repository.savedDays[quote.id])
        assertEquals(402, quoteDays.days.size)
        assertEquals(PageKey("line 1"), quoteDays.days[2].page)
        assertEquals(PageKey("line 0"), quoteDays.days[3].page)
        assertEquals("Quote, Quiet pages hold bright ideas", quoteDays.days[2].sentence)
        assertEquals("Quote, Ink brings imagination alive", quoteDays.days[3].sentence)

        currentDay = leapDay
        storeAllAreas(repository, month, leapDay, "en-US")
        storeAllAreas(repository, date, leapDay, "en-US")
        homeScreen.update(PlaceId(month.id.value.toInt()))
        homeScreen.update(PlaceId(date.id.value.toInt()))
        val leapMonth = assertNotNull(repository.savedDays[month.id])
        assertEquals(LocalDate(2028, 2, 27), leapMonth.days[0].day)
        assertEquals(LocalDate(2028, 2, 28), leapMonth.days[1].day)
        assertEquals(LocalDate(2028, 2, 29), leapMonth.days[2].day)
        assertEquals(LocalDate(2028, 3, 1), leapMonth.days[3].day)
        assertEquals(PageKey("2028-02-29"), leapMonth.days[2].page)
        assertEquals(PageKey("2028-03-01"), leapMonth.days[3].page)
    }

    @Test
    fun `days of the design of the day name another design each day for 400 days`() = runTest {
        val repository = FakeHomeWidgetRepository()
        val today = LocalDate(2027, 5, 14)
        val homeScreen = IosHomeScreen(repository, FakePhoneWidgets(), today = { today })
        val widget = assertNotNull(repository.makeDesignOfTheDayReady(savedDesigns, today))
        storeAllAreas(repository, widget, today, "en-US")

        homeScreen.askToAdd(widget, WidgetPage(WidgetArea(338, 160), PageKey("design 7"), emptyList(), byteArrayOf(1)))
        homeScreen.update(PlaceId(widget.id.value.toInt()))

        val saved = assertNotNull(repository.savedDays[widget.id])
        assertEquals(0xFF1B1431.toInt(), saved.background)
        assertEquals(0xFFF4EEFF.toInt(), saved.textColor)
        assertEquals(402, saved.days.size)
        assertEquals(WidgetDay(today, PageKey("design 7"), emptyMap(), "Design of the day, Night Train"), saved.days[2])
        assertEquals(
            WidgetDay(LocalDate(2027, 5, 15), PageKey("design 6"), emptyMap(), "Design of the day, Biscuit Alert"),
            saved.days[3],
        )
        assertEquals(saved.days[2].page, saved.days[9].page)
        assertEquals(7, saved.days.map { it.page }.toSet().size)
    }

    @Test
    fun `the design of the day without a design has the colors of an empty widget`() = runTest {
        val repository = FakeHomeWidgetRepository()
        val today = LocalDate(2027, 5, 14)
        val homeScreen = IosHomeScreen(repository, FakePhoneWidgets(), today = { today })
        val widget = assertNotNull(repository.makeDesignOfTheDayReady(emptyList(), today))
        val place = PlaceId(widget.id.value.toInt())
        repository.put(widget.id, place)
        storeAllAreas(repository, widget, today, "en-US")

        homeScreen.update(place)

        val saved = assertNotNull(repository.savedDays[widget.id])
        assertEquals(0xFFFFFFFF.toInt(), saved.background)
        assertEquals(0xFF000000.toInt(), saved.textColor)
        assertEquals(setOf(PageKey("none")), saved.days.map { it.page }.toSet())
        assertEquals(setOf("Save a design first"), saved.days.map { it.sentence }.toSet())
    }

    @Test
    fun `date words follow Vietnamese phone language`() = runTest {
        val repository = FakeHomeWidgetRepository()
        val today = LocalDate(2027, 1, 2)
        val homeScreen = IosHomeScreen(
            repository = repository,
            phoneWidgets = FakePhoneWidgets(),
            today = { today },
            currentLanguage = { "vi-VN" },
        )
        val date = assertNotNull(repository.makeReady(dateRecipe, WidgetSetup.None))
        val place = PlaceId(date.id.value.toInt())
        repository.put(date.id, place)
        storeAllAreas(repository, date, today, "vi-VN")

        homeScreen.update(place)

        val days = assertNotNull(repository.savedDays[date.id])
        val names = phoneDayNames("vi-VN")
        assertEquals("vi-VN", homeScreen.language)
        assertEquals(PageKey("vi-VN"), days.days[2].page)
        assertTrue(names.weekdays[5].startsWith("Thứ"), "Unexpected Vietnamese Saturday: ${names.weekdays[5]}")
        assertTrue(names.months[0].startsWith("Tháng"), "Unexpected Vietnamese January: ${names.months[0]}")
        assertEquals("${names.weekdays[5]}, 2 ${names.months[0]}", days.days[2].sentence)
    }

    @Test
    fun `phoneDayNames uses Gregorian months across non-Gregorian locales`() {
        val arabic = phoneDayNames("ar-SA")
        val persian = phoneDayNames("fa-IR")
        val thai = phoneDayNames("th-TH")
        val vietnamese = phoneDayNames("vi-VN")

        assertEquals(7, arabic.weekdays.size)
        assertEquals(12, arabic.months.size)
        assertEquals("يناير", arabic.months[0])
        assertEquals(7, persian.weekdays.size)
        assertEquals(12, persian.months.size)
        assertEquals("ژانویه", persian.months[0])
        assertEquals(7, thai.weekdays.size)
        assertEquals(12, thai.months.size)
        assertEquals("มกราคม", thai.months[0])
        assertEquals(7, vietnamese.weekdays.size)
        assertEquals(12, vietnamese.months.size)
        assertTrue(vietnamese.months[0].startsWith("Tháng"), "Unexpected Vietnamese January: ${vietnamese.months[0]}")
    }

    @Test
    fun `update writes days only after all three areas exist and keeps old days when a new language fails`() = runTest {
        val repository = FakeHomeWidgetRepository()
        val today = LocalDate(2027, 5, 14)
        var language = "en-US"
        val homeScreen = IosHomeScreen(
            repository = repository,
            phoneWidgets = FakePhoneWidgets(),
            today = { today },
            currentLanguage = { language },
        )
        val date = assertNotNull(repository.makeReady(dateRecipe, WidgetSetup.None))
        val place = PlaceId(date.id.value.toInt())
        repository.put(date.id, place)
        val areas = expectedAreas.toList()

        homeScreen.update(place)
        assertNull(repository.savedDays[date.id])

        val enKey = date.pageKeyOn(today, "en-US")
        repository.savePage(date.id, WidgetPage(areas[0], enKey, emptyList(), byteArrayOf(1)))
        repository.savePage(date.id, WidgetPage(areas[1], enKey, emptyList(), byteArrayOf(1)))
        homeScreen.update(place)
        assertNull(repository.savedDays[date.id])

        repository.savePage(date.id, WidgetPage(areas[2], enKey, emptyList(), byteArrayOf(1)))
        homeScreen.update(place)
        val englishDays = assertNotNull(repository.savedDays[date.id])
        assertEquals(enKey, englishDays.days[2].page)

        language = "vi-VN"
        val viKey = date.pageKeyOn(today, "vi-VN")
        repository.savePage(date.id, WidgetPage(areas[0], viKey, emptyList(), byteArrayOf(1)))
        repository.savePage(date.id, WidgetPage(areas[1], viKey, emptyList(), byteArrayOf(1)))
        homeScreen.update(place)

        assertEquals(englishDays, repository.savedDays[date.id])

        repository.canRead = false
        homeScreen.update(place)

        assertEquals(englishDays, repository.savedDays[date.id])
    }

    @Test
    fun `places keeps newest ten copies plus picked copies and keeps all when iOS does not answer`() = runTest {
        val repository = FakeHomeWidgetRepository()
        val copies = List(12) {
            assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None)).also { widget ->
                repository.put(widget.id, PlaceId(widget.id.value.toInt()))
            }
        }
        val phoneWidgets = FakePhoneWidgets(picked = emptyList())
        val homeScreen = IosHomeScreen(repository, phoneWidgets, today = { LocalDate(2027, 5, 14) })

        val newestTen = homeScreen.places()
        assertEquals((3..12).map(::PlaceId).toSet(), newestTen.keys)
        assertTrue(newestTen.values.all { it == expectedAreas })

        phoneWidgets.picked = listOf(copies.first().id.value)
        val elevenKept = homeScreen.places()
        assertEquals((listOf(1) + (3..12)).map(::PlaceId).toSet(), elevenKept.keys)

        phoneWidgets.picked = null
        val allKept = homeScreen.places()
        assertEquals((1..12).map(::PlaceId).toSet(), allKept.keys)
    }

    @Test
    fun `places keeps the design of the day when it is older than the newest ten and not picked`() = runTest {
        val repository = FakeHomeWidgetRepository()
        repository.makeDesignOfTheDayReady(savedDesigns, LocalDate(2027, 5, 14))
        repeat(11) { repository.makeReady(strawberryClock, WidgetSetup.None) }
        val homeScreen = IosHomeScreen(repository, FakePhoneWidgets(), today = { LocalDate(2027, 5, 14) })

        assertEquals((listOf(1) + (3..12)).map(::PlaceId).toSet(), homeScreen.places().keys)
    }

    @Test
    fun `after a removal the days come back without the removed design and iOS reads them`() = runTest {
        val repository = FakeHomeWidgetRepository()
        val today = LocalDate(2027, 5, 14)
        val widget = assertNotNull(repository.makeDesignOfTheDayReady(savedDesigns, today))
        repository.put(widget.id, PlaceId(widget.id.value.toInt()))
        val phoneWidgets = FakePhoneWidgets(picked = listOf(widget.id.value))
        val homeScreen = IosHomeScreen(repository, phoneWidgets, today = { today }, currentLanguage = { "en-US" })
        val keepForecastsFresh = KeepForecastsFresh(homeScreen, repository, FakeWeatherService())
        val keepWidgetsRight =
            KeepWidgetsRight(homeScreen, repository, FakeWidgetPainter(), keepForecastsFresh) { today }
        keepWidgetsRight()
        phoneWidgets.reloads = 0

        repository.changeDesigns(widget.copy(designs = savedDesigns.drop(1)))
        assertNull(repository.savedDays[widget.id])
        keepWidgetsRight()

        val pages = assertNotNull(repository.savedDays[widget.id]).days.map { it.page }.toSet()
        assertEquals((1..6).map { PageKey("design $it") }.toSet(), pages)
        assertTrue(phoneWidgets.reloads > 0)
    }

    @Test
    fun `cleanUp asks iOS before repository cleanup keeps newest ten plus picked and skips deletion on null`() =
        runTest {
            val baseRepository = FakeHomeWidgetRepository()
            val copies = List(12) {
                assertNotNull(baseRepository.makeReady(strawberryClock, WidgetSetup.None)).also { widget ->
                    baseRepository.put(widget.id, PlaceId(widget.id.value.toInt()))
                }
            }
            val events = mutableListOf<String>()
            val phoneWidgets = FakePhoneWidgets(
                picked = listOf(copies.first().id.value),
                onFindPicked = { events += "findPicked" },
            )
            val recordingRepository = object : HomeWidgetRepository by baseRepository {
                override suspend fun keepOnly(places: suspend () -> Set<PlaceId>) {
                    events += "keepOnly"
                    baseRepository.keepOnly(places)
                }

                override suspend fun keepCopies(newest: Int, picked: Set<HomeWidgetId>) {
                    events += "keepCopies"
                    baseRepository.keepCopies(newest, picked)
                }
            }
            val homeScreen = IosHomeScreen(recordingRepository, phoneWidgets, today = { LocalDate(2027, 5, 14) })

            homeScreen.cleanUp(recordingRepository)

            assertEquals(listOf("findPicked", "keepCopies"), events)
            assertEquals((listOf(1L) + (3L..12L)).sortedDescending(), baseRepository.widgets().map { it.id.value })

            events.clear()
            phoneWidgets.picked = null
            homeScreen.cleanUp(recordingRepository)

            assertEquals(listOf("findPicked"), events)
            assertEquals((listOf(1L) + (3L..12L)).sortedDescending(), baseRepository.widgets().map { it.id.value })
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `cleanUp times out after five seconds and deletes nothing when iOS never answers`() = runTest {
        val repository = FakeHomeWidgetRepository()
        List(12) {
            assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None)).also { widget ->
                repository.put(widget.id, PlaceId(widget.id.value.toInt()))
            }
        }
        val silentPhoneWidgets = object : PhoneWidgets {
            override fun reload() = Unit

            override fun findPicked(answer: (List<Long>?) -> Unit) = Unit
        }
        val homeScreen = IosHomeScreen(repository, silentPhoneWidgets, today = { LocalDate(2027, 5, 14) })

        val job = launch { homeScreen.cleanUp(repository) }
        advanceTimeBy(4_999)
        runCurrent()
        assertTrue(job.isActive)

        advanceTimeBy(1)
        runCurrent()
        assertFalse(job.isActive)
        assertEquals(12, repository.widgets().size)
    }

    private suspend fun storeAllAreas(
        repository: FakeHomeWidgetRepository,
        widget: WidgetCopy,
        day: LocalDate,
        language: String,
    ) {
        val key = widget.pageKeyOn(day, language)
        expectedAreas.forEach { area ->
            repository.savePage(widget.id, WidgetPage(area, key, emptyList(), byteArrayOf(1)))
        }
    }
}

private class FakePhoneWidgets(
    var picked: List<Long>? = emptyList(),
    private val onFindPicked: () -> Unit = {},
) : PhoneWidgets {
    var reloads: Int = 0

    override fun reload() {
        reloads++
    }

    override fun findPicked(answer: (List<Long>?) -> Unit) {
        onFindPicked()
        answer(picked)
    }
}
