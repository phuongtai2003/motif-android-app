package dev.taiphuong.motif.feature.widget.impl.homescreen

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.ContextWrapper
import android.os.Bundle
import android.os.LocaleList
import android.view.View
import android.widget.ImageView
import android.widget.RemoteViews
import android.widget.TextView
import dev.taiphuong.motif.core.testing.fake.widget.FakeHomeWidgetRepository
import dev.taiphuong.motif.core.testing.fixture.sampleWidgets
import dev.taiphuong.motif.core.testing.fixture.slowMonth
import dev.taiphuong.motif.core.testing.fixture.strawberryClock
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.widget.model.HomeWidget
import dev.taiphuong.motif.domain.widget.model.PageKey
import dev.taiphuong.motif.domain.widget.model.PlaceId
import dev.taiphuong.motif.domain.widget.model.WidgetArea
import dev.taiphuong.motif.domain.widget.model.WidgetPage
import dev.taiphuong.motif.domain.widget.model.WidgetSetup
import dev.taiphuong.motif.feature.widget.impl.R
import dev.taiphuong.motif.feature.widget.impl.placeWidget
import dev.taiphuong.motif.feature.widget.impl.pngBytes
import dev.taiphuong.motif.feature.widget.impl.resizeWidget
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
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Runnable
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import org.junit.Test
import org.junit.runner.RunWith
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

    @AfterTest
    fun restoreLocales() {
        LocaleList.setDefault(localesBefore)
        MemoryLimitedAppWidgetManager.maxBitmapBytes = Long.MAX_VALUE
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
    fun `a home screen that can not add widgets gets no question`() = runTest {
        val clock = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))
        val preview = WidgetPage(wide, always, emptyList(), pngBytes(10, 10))

        assertFalse(homeScreen().askToAdd(clock, preview))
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
        dispatcher: CoroutineDispatcher = UnconfinedTestDispatcher(testScheduler),
    ) = AndroidHomeScreen(
        context = context,
        repository = repository,
        views = WidgetViews(context),
        nextDayAlarm = NextDayAlarm(context),
        today = { LocalDate(2027, 5, 14) },
        dispatcher = dispatcher,
    )

    private suspend fun widgetAt(place: PlaceId): HomeWidget {
        val clock = assertNotNull(repository.makeReady(strawberryClock, WidgetSetup.None))
        assertTrue(repository.put(clock.id, place))
        return clock
    }

    private suspend fun savePicture(widget: HomeWidget, area: WidgetArea, pixels: Int = 10) {
        assertTrue(repository.savePage(widget.id, WidgetPage(area, always, emptyList(), pngBytes(pixels, pixels))))
    }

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
}
