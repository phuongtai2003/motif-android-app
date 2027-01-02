package dev.taiphuong.motif.feature.widget.impl.homescreen

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.ContextWrapper
import android.os.Bundle
import android.os.LocaleList
import android.provider.Settings
import android.view.View
import android.widget.ImageView
import android.widget.RemoteViews
import android.widget.TextView
import androidx.activity.ComponentActivity
import dev.taiphuong.motif.core.testing.fake.widget.FakeHomeWidgetRepository
import dev.taiphuong.motif.core.testing.fake.widget.FakeWeatherService
import dev.taiphuong.motif.core.testing.fake.widget.FakeWidgetPainter
import dev.taiphuong.motif.core.testing.fixture.copenhagen
import dev.taiphuong.motif.core.testing.fixture.forecastLoadedAt
import dev.taiphuong.motif.core.testing.fixture.sampleWidgets
import dev.taiphuong.motif.core.testing.fixture.slowMonth
import dev.taiphuong.motif.core.testing.fixture.strawberryClock
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.widget.model.DesignOfTheDay
import dev.taiphuong.motif.domain.widget.model.HomeWidget
import dev.taiphuong.motif.domain.widget.model.PageKey
import dev.taiphuong.motif.domain.widget.model.PlaceId
import dev.taiphuong.motif.domain.widget.model.WidgetArea
import dev.taiphuong.motif.domain.widget.model.WidgetPage
import dev.taiphuong.motif.domain.widget.model.WidgetSetup
import dev.taiphuong.motif.domain.widget.rule.pageKeyOn
import dev.taiphuong.motif.domain.widget.rule.weatherAt
import dev.taiphuong.motif.domain.widget.usecase.KeepForecastsFresh
import dev.taiphuong.motif.domain.widget.usecase.KeepWidgetsRight
import dev.taiphuong.motif.feature.widget.impl.R
import dev.taiphuong.motif.feature.widget.impl.placeWidget
import dev.taiphuong.motif.feature.widget.impl.pngBytes
import dev.taiphuong.motif.feature.widget.impl.resizeWidget
import dev.taiphuong.motif.feature.widget.impl.savedDesigns
import dev.taiphuong.motif.feature.widget.impl.shownAt
import java.util.Locale
import kotlin.coroutines.CoroutineContext
import kotlin.test.AfterTest
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Runnable
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements
import org.robolectric.shadows.ShadowAppWidgetManager
import org.robolectric.util.ReflectionHelpers
import org.robolectric.util.ReflectionHelpers.ClassParameter

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class AndroidHomeScreenTest {
    private val context: Context = RuntimeEnvironment.getApplication()
    private val localesBefore = LocaleList.getDefault()
    private val repository = FakeHomeWidgetRepository()
    private val wide = WidgetArea(406, 225)
    private val turned = WidgetArea(860, 112)
    private val small = WidgetArea(195, 225)
    private val place = PlaceId(1)
    private val otherPlace = PlaceId(2)
    private val now = Instant.parse("2027-05-14T12:10:00Z")

    @AfterTest
    fun restoreLocales() {
        LocaleList.setDefault(localesBefore)
        MemoryLimitedAppWidgetManager.maxBitmapBytes = Long.MAX_VALUE
        PinningAppWidgetManager.canPin = true
        PinningAppWidgetManager.pinAccepted = true
        PinningAppWidgetManager.onPinRequest = null
    }

    @Test
    fun `the language is the first one of the phone, also when Motif falls back to English`() = runTest {
        showAppIn(Locale.US, phoneLanguages = LocaleList(Locale.forLanguageTag("ga-IE"), Locale.US))

        assertEquals("en-US", Locale.getDefault().toLanguageTag())
        assertEquals("ga-IE", homeScreen().language)
        assertEquals("Dé hAoine", phoneDayNames().weekdays[4])
    }

    @Test
    fun `the names of days and months follow the phone`() {
        LocaleList.setDefault(LocaleList(Locale.GERMANY))

        val names = phoneDayNames()

        assertEquals("Montag", names.weekdays.first())
        assertEquals("Sonntag", names.weekdays.last())
        assertEquals("Januar", names.months.first())
        assertEquals("Dezember", names.months.last())
    }

    @Test
    fun `places reports each widget with its areas`() = runTest {
        context.placeWidget(place, wide, turned)
        context.placeWidget(otherPlace)

        assertEquals(mapOf(place to setOf(wide, turned), otherPlace to emptySet()), homeScreen().places())
    }

    @Test
    fun `two sizes that differ by one dp are one area`() = runTest {
        context.placeWidget(place, wide, wide.copy(height = wide.height + 1), turned)

        assertEquals(mapOf(place to setOf(wide, turned)), homeScreen().places())
    }

    @Test
    fun `a home screen that reports only limits gives an upright and a turned area`() = runTest {
        context.placeWidget(place)
        val limits = Bundle().apply {
            putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, wide.width)
            putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, wide.height)
            putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, turned.width)
            putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, turned.height)
        }
        AppWidgetManager.getInstance(context).updateAppWidgetOptions(place.value, limits)

        assertEquals(mapOf(place to setOf(wide, turned)), homeScreen().places())
    }

    @Test
    fun `all widget kinds can be added and Motif loads the forecasts`() = runTest {
        assertEquals(WidgetKind.entries.toSet(), homeScreen().kinds)
        assertFalse(homeScreen().widgetsLoadForecasts)
    }

    @Test
    fun `the weather of now has the unit and the clock of the phone`() = runTest {
        val forecast = forecastLoadedAt(now)
        val inMetric = weatherAt(now, forecast, copenhagen, isFahrenheit = false, usesTwelveHours = false)
        val inAmerican = weatherAt(now, forecast, copenhagen, isFahrenheit = true, usesTwelveHours = true)

        setPhone(Locale.GERMANY, clock = "24")
        assertEquals(inMetric, homeScreen().weatherNow(copenhagen, forecast))
        setPhone(Locale.US, clock = "12")
        assertEquals(inAmerican, homeScreen().weatherNow(copenhagen, forecast))
    }

    @Test
    fun `a phone without widgets shows none and never answers that no widget is there`() = runTest {
        val phoneWithoutWidgets = object : ContextWrapper(context) {
            override fun getSystemService(name: String): Any? =
                if (name == APPWIDGET_SERVICE) null else super.getSystemService(name)
        }

        val homeScreen = homeScreen(phoneWithoutWidgets)

        assertEquals(emptySet(), homeScreen.kinds)
        assertFailsWith<IllegalStateException> { homeScreen.places() }
    }

    @Test
    fun `a resized widget shows its nearest picture also after Motif was closed`() = runTest {
        context.placeWidget(place, wide, turned)
        val clock = widgetAt(place)
        savePicture(clock, wide)
        savePicture(clock, turned)
        context.resizeWidget(place, WidgetArea(390, 240))

        homeScreen().update(place)

        assertEquals(wide.width, widthOfPageAt(place))
    }

    @Test
    fun `a damaged picture does not stop the next widget`() = runTest {
        context.placeWidget(place, wide)
        context.placeWidget(otherPlace, wide)
        repository.savePage(widgetAt(place).id, WidgetPage(wide, always, emptyList(), byteArrayOf(9, 9)))
        savePicture(widgetAt(otherPlace), wide)
        val homeScreen = homeScreen()

        homeScreen.update(place)
        homeScreen.update(otherPlace)

        assertEquals("Open Motif once", messageAt(place))
        assertEquals(wide.width, widthOfPageAt(otherPlace))
    }

    @Test
    fun `a place without a widget asks to make one in Motif`() = runTest {
        context.placeWidget(place, wide)

        homeScreen().update(place)

        assertEquals("Make a widget in Motif", messageAt(place))
    }

    @Test
    fun `a place that gets another widget loses the description of the old one`() = runTest {
        context.placeWidget(place, wide)
        val countdown = sampleWidgets.first { it.blocks?.widget == WidgetKind.COUNTDOWN }
        val first = assertNotNull(repository.makeReady(countdown, WidgetSetup.Countdown(LocalDate(2027, 5, 26))))
        val second = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))
        listOf(first, second).forEach { savePicture(it, wide) }
        val homeScreen = homeScreen()

        repository.put(first.id, place)
        homeScreen.update(place)
        assertEquals("Countdown, 12 days until Japan", "${context.shownAt(place)?.description()}")
        repository.put(second.id, place)
        homeScreen.update(place)

        assertNull(context.shownAt(place)?.description())
    }

    @Test
    fun `a month without a picture for today asks to open Motif`() = runTest {
        context.placeWidget(place, wide)
        val month = assertNotNull(repository.makeReady(slowMonth, WidgetSetup.None))
        repository.savePage(month.id, WidgetPage(wide, PageKey("2027-05-13"), emptyList(), pngBytes(10, 10)))

        homeScreen().update(place)

        assertEquals("Open Motif once", messageAt(place))
    }

    @Test
    fun `a design of the day shows the picture of today's design and tomorrow that of the next one`() = runTest {
        context.placeWidget(place, wide)
        val widget = assertNotNull(repository.makeDesignOfTheDayReady(savedDesigns, LocalDate(2027, 5, 14)))
        saveDesignPicture(widget, "design 7", pixels = 10)
        saveDesignPicture(widget, "design 6", pixels = 20)

        homeScreen().update(place)
        assertEquals(10, widthOfPictureAt(place))

        homeScreen(today = LocalDate(2027, 5, 15)).update(place)
        assertEquals(20, widthOfPictureAt(place))
    }

    @Test
    fun `the picture of a removed design stays on the home screen until the next one is drawn`() = runTest {
        context.placeWidget(place, wide)
        val today = LocalDate(2027, 5, 14)
        val widget = assertNotNull(repository.makeDesignOfTheDayReady(savedDesigns, today))
        saveDesignPicture(widget, "design 7", pixels = 10)
        homeScreen().update(place)
        val widthsWhileDrawing = mutableListOf<Int?>()
        val painter = FakeWidgetPainter(onPaint = { copy, area, day ->
            widthsWhileDrawing += widthOfPictureAt(place)
            WidgetPage(area, copy.pageKeyOn(day, "en-US"), emptyList(), pngBytes(20, 20))
        })

        repository.changeDesigns(widget.copy(designs = savedDesigns.drop(1)))
        val homeScreen = homeScreen()
        val keepForecastsFresh = KeepForecastsFresh(homeScreen, repository, FakeWeatherService())
        KeepWidgetsRight(homeScreen, repository, painter, keepForecastsFresh) { today }.showToday()

        assertEquals(listOf<Int?>(10), widthsWhileDrawing)
        assertEquals(20, widthOfPictureAt(place))
    }

    @Test
    fun `a design of the day without a design shows its own picture`() = runTest {
        context.placeWidget(place, wide)
        val widget = assertNotNull(repository.makeDesignOfTheDayReady(emptyList(), LocalDate(2027, 5, 14)))
        saveDesignPicture(widget, "none", pixels = 30)

        homeScreen().update(place)

        assertEquals(30, widthOfPictureAt(place))
        assertEquals("Save a design first", "${context.shownAt(place)?.description()}")
    }

    @Test
    fun `a home screen that can not add widgets gets no question`() = runTest {
        val clock = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))
        val preview = WidgetPage(wide, always, emptyList(), pngBytes(10, 10))

        assertFalse(homeScreen().askToAdd(clock, preview))
    }

    @Test
    fun `AppInFront starts true and follows activity pause and resume`() {
        val tracker = AppInFront(context)
        assertTrue(tracker.isInFront.value)

        val activity = Robolectric.buildActivity(ComponentActivity::class.java).create().start().resume()
        assertTrue(tracker.isInFront.value)

        activity.pause()
        assertFalse(tracker.isInFront.value)

        activity.resume()
        assertTrue(tracker.isInFront.value)
    }

    @Test
    @Config(shadows = [PinningAppWidgetManager::class])
    fun `askToAdd returns true when the question opens and stays for half a second`() = runTest {
        val clock = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))
        val preview = WidgetPage(wide, always, emptyList(), pngBytes(10, 10))
        val isInFront = MutableStateFlow(true)
        val answer = async { homeScreen(isInFront = isInFront).askToAdd(clock, preview) }

        advanceTimeBy(100)
        runCurrent()
        isInFront.update { false }
        advanceTimeBy(499)
        runCurrent()
        assertFalse(answer.isCompleted)
        advanceTimeBy(1)
        runCurrent()

        assertTrue(answer.await())
    }

    @Test
    @Config(shadows = [PinningAppWidgetManager::class])
    fun `askToAdd returns false when the question closes after ninety milliseconds`() = runTest {
        val clock = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))
        val preview = WidgetPage(wide, always, emptyList(), pngBytes(10, 10))
        val isInFront = MutableStateFlow(true)
        val answer = async { homeScreen(isInFront = isInFront).askToAdd(clock, preview) }

        advanceTimeBy(20)
        runCurrent()
        isInFront.update { false }
        advanceTimeBy(90)
        runCurrent()
        isInFront.update { true }
        runCurrent()

        assertFalse(answer.await())
    }

    @Test
    @Config(shadows = [PinningAppWidgetManager::class])
    fun `askToAdd returns false when no question appears within two seconds`() = runTest {
        val clock = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))
        val preview = WidgetPage(wide, always, emptyList(), pngBytes(10, 10))
        val isInFront = MutableStateFlow(true)
        val answer = async { homeScreen(isInFront = isInFront).askToAdd(clock, preview) }

        advanceTimeBy(1_999)
        runCurrent()
        assertFalse(answer.isCompleted)
        advanceTimeBy(1)
        runCurrent()

        assertFalse(answer.await())
    }

    @Test
    @Config(shadows = [PinningAppWidgetManager::class])
    fun `askToAdd returns true when no question appears but a new place was added`() = runTest {
        context.placeWidget(place, wide)
        val clock = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))
        val preview = WidgetPage(wide, always, emptyList(), pngBytes(10, 10))
        val isInFront = MutableStateFlow(true)
        PinningAppWidgetManager.onPinRequest = { context.placeWidget(otherPlace, wide) }

        assertTrue(homeScreen(isInFront = isInFront).askToAdd(clock, preview))
    }

    @Test
    fun `an unreadable repository leaves the shown widget untouched`() = runTest {
        context.placeWidget(place, wide)
        savePicture(widgetAt(place), wide)
        val homeScreen = homeScreen()
        homeScreen.update(place)
        assertEquals(wide.width, widthOfPageAt(place))

        repository.canRead = false
        homeScreen.update(place)

        assertEquals(wide.width, widthOfPageAt(place))
        assertNull(context.shownAt(place)?.findViewById<TextView>(R.id.message))
    }

    @Test
    fun `a page with broken bytes is deleted on update`() = runTest {
        context.placeWidget(place, wide)
        val widget = widgetAt(place)
        repository.savePage(widget.id, WidgetPage(wide, always, emptyList(), byteArrayOf(9, 9)))

        homeScreen().update(place)

        assertNull(repository.page(widget.id, wide, always))
        assertEquals(emptySet(), repository.areasOf(widget.id, always))
    }

    @Test
    @Config(shadows = [MemoryLimitedAppWidgetManager::class])
    fun `when the system rejects two pictures together the current orientation is shown`() = runTest {
        context.placeWidget(place, wide, turned)
        val clock = widgetAt(place)
        savePicture(clock, wide, pixels = 100)
        savePicture(clock, turned, pixels = 100)
        MemoryLimitedAppWidgetManager.maxBitmapBytes = 60_000L

        homeScreen().update(place)

        assertEquals(wide.width, widthOfPageAt(place))
    }

    @Test
    @Config(shadows = [MemoryLimitedAppWidgetManager::class])
    fun `when even one picture exceeds the system memory limit a smaller copy is shown`() = runTest {
        context.placeWidget(place, wide)
        val clock = widgetAt(place)
        savePicture(clock, wide, pixels = 100)
        MemoryLimitedAppWidgetManager.maxBitmapBytes = 25_000L

        homeScreen().update(place)

        assertEquals(wide.width, widthOfPageAt(place))
        assertEquals(70, context.shownAt(place)?.findViewById<ImageView>(R.id.picture)?.drawable?.intrinsicWidth)
    }

    @Test
    @Config(shadows = [MemoryLimitedAppWidgetManager::class])
    fun `when the system rejects every picture the widget asks to open Motif instead of staying empty`() = runTest {
        context.placeWidget(place, wide)
        val clock = widgetAt(place)
        savePicture(clock, wide, pixels = 10)
        MemoryLimitedAppWidgetManager.maxBitmapBytes = 0L

        homeScreen().update(place)

        assertEquals("Open Motif once", messageAt(place))
    }

    @Test
    fun `places runs on the home screen dispatcher`() = runTest {
        context.placeWidget(place, wide)
        var dispatched = false
        val recordingDispatcher = object : CoroutineDispatcher() {
            override fun dispatch(context: CoroutineContext, block: Runnable) {
                dispatched = true
                block.run()
            }
        }

        val places = homeScreen(dispatcher = recordingDispatcher).places()

        assertTrue(dispatched)
        assertEquals(mapOf(place to setOf(wide)), places)
    }

    private val always = PageKey("always")

    private fun TestScope.homeScreen(
        context: Context = this@AndroidHomeScreenTest.context,
        isInFront: StateFlow<Boolean> = MutableStateFlow(true),
        dispatcher: CoroutineDispatcher = UnconfinedTestDispatcher(testScheduler),
        today: LocalDate = LocalDate(2027, 5, 14),
    ) = AndroidHomeScreen(
        context = context,
        repository = repository,
        views = WidgetViews(context),
        nextDayAlarm = NextDayAlarm(context),
        isInFront = isInFront,
        today = { today },
        now = { now },
        dispatcher = dispatcher,
    )

    private fun setPhone(locale: Locale, clock: String) {
        LocaleList.setDefault(LocaleList(locale))
        Settings.System.putString(context.contentResolver, Settings.System.TIME_12_24, clock)
    }

    private suspend fun widgetAt(place: PlaceId): HomeWidget {
        val clock = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))
        assertTrue(repository.put(clock.id, place))
        return clock
    }

    private suspend fun savePicture(widget: HomeWidget, area: WidgetArea, pixels: Int = 10) {
        assertTrue(repository.savePage(widget.id, WidgetPage(area, always, emptyList(), pngBytes(pixels, pixels))))
    }

    private suspend fun saveDesignPicture(widget: DesignOfTheDay, key: String, pixels: Int) {
        val page = WidgetPage(wide, PageKey(key), emptyList(), pngBytes(pixels, pixels))
        assertTrue(repository.savePage(widget.id, page))
    }

    private fun widthOfPictureAt(place: PlaceId): Int? =
        context.shownAt(place)?.findViewById<ImageView>(R.id.picture)?.drawable?.intrinsicWidth

    private fun messageAt(place: PlaceId): String =
        "${context.shownAt(place)?.findViewById<TextView>(R.id.message)?.text}"

    private fun widthOfPageAt(place: PlaceId): Int? =
        context.shownAt(place)?.findViewById<View>(R.id.page)?.layoutParams?.width

    private fun View.description(): CharSequence? =
        findViewById<View>(android.R.id.background).contentDescription

    private fun showAppIn(locale: Locale, phoneLanguages: LocaleList) {
        ReflectionHelpers.callStaticMethod<Unit>(
            LocaleList::class.java,
            "setDefault",
            ClassParameter.from(LocaleList::class.java, phoneLanguages),
            ClassParameter.from(Int::class.javaPrimitiveType, phoneLanguages.indexOf(locale)),
        )
    }

    @Implements(AppWidgetManager::class)
    class MemoryLimitedAppWidgetManager : ShadowAppWidgetManager() {
        @Implementation
        override fun updateAppWidget(appWidgetId: Int, views: RemoteViews?) {
            val used = views?.let { ReflectionHelpers.callInstanceMethod<Number>(it, "estimateMemoryUsage").toLong() }
                ?: 0L
            if (used > maxBitmapBytes) {
                throw IllegalArgumentException(
                    "RemoteViews for widget update exceeds maximum bitmap memory usage (used: $used, max: $maxBitmapBytes)",
                )
            }
            super.updateAppWidget(appWidgetId, views)
        }

        companion object {
            var maxBitmapBytes: Long = Long.MAX_VALUE
        }
    }

    @Implements(AppWidgetManager::class)
    class PinningAppWidgetManager : ShadowAppWidgetManager() {
        @Implementation
        override fun isRequestPinAppWidgetSupported(): Boolean = canPin

        @Implementation
        override fun requestPinAppWidget(
            provider: ComponentName,
            extras: Bundle?,
            successCallback: PendingIntent?,
        ): Boolean {
            onPinRequest?.invoke()
            return pinAccepted
        }

        companion object {
            var canPin: Boolean = true
            var pinAccepted: Boolean = true
            var onPinRequest: (() -> Unit)? = null
        }
    }
}
