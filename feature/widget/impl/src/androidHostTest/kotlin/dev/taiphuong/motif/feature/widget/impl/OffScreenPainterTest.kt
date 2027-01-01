package dev.taiphuong.motif.feature.widget.impl

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.LocaleList
import dev.taiphuong.motif.core.testing.fixture.strawberryClock
import dev.taiphuong.motif.domain.design.blocks.ARRANGED_TEMPLATE
import dev.taiphuong.motif.domain.design.blocks.defaultTokens
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.design.widget.readWidget
import dev.taiphuong.motif.domain.widget.model.HomeWidget
import dev.taiphuong.motif.domain.widget.model.HomeWidgetId
import dev.taiphuong.motif.domain.widget.model.PageKey
import dev.taiphuong.motif.domain.widget.model.WidgetArea
import dev.taiphuong.motif.domain.widget.model.WidgetSetup
import java.util.Locale
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class OffScreenPainterTest {
    private val localesBefore = LocaleList.getDefault()
    private val widget = HomeWidget(HomeWidgetId(1), strawberryClock, WidgetSetup.None)
    private val area = WidgetArea(406, 225)
    private val day = LocalDate(2027, 5, 14)

    @AfterTest
    fun restoreLocales() = LocaleList.setDefault(localesBefore)

    @Test
    fun `paint and paintPreview return valid PNG pages with the right page key`() = runTest {
        val dispatcher = UnconfinedTestDispatcher(testScheduler)
        val painter = OffScreenPainter(
            display = OffScreenDisplay { Bitmap.createBitmap(20, 10, Bitmap.Config.ARGB_8888) },
            mainDispatcher = dispatcher,
            pngDispatcher = dispatcher,
        )

        val page = assertNotNull(painter.paint(widget, area, day))
        val preview = assertNotNull(painter.paintPreview(widget, area, day))

        assertEquals(area, page.area)
        assertEquals(PageKey("always"), page.key)
        assertNotNull(BitmapFactory.decodeByteArray(page.picture, 0, page.picture.size))
        assertEquals(emptyList(), preview.texts)
        assertNotNull(BitmapFactory.decodeByteArray(preview.picture, 0, preview.picture.size))
    }

    @Test
    fun `paint returns null when drawing throws or takes longer than three seconds`() = runTest {
        val dispatcher = UnconfinedTestDispatcher(testScheduler)
        val failing = OffScreenPainter(
            display = OffScreenDisplay { throw IllegalStateException("No virtual display") },
            mainDispatcher = dispatcher,
            pngDispatcher = dispatcher,
        )
        assertNull(failing.paint(widget, area, day))
        assertNull(failing.paintPreview(widget, area, day))

        var closed = false
        val slow = OffScreenPainter(
            display = OffScreenDisplay {
                try {
                    delay(10_000)
                    Bitmap.createBitmap(10, 10, Bitmap.Config.ARGB_8888)
                } finally {
                    closed = true
                }
            },
            mainDispatcher = dispatcher,
            pngDispatcher = dispatcher,
        )
        assertNull(slow.paint(widget, area, day))
        assertTrue(closed)
    }

    @Test
    fun `paint rethrows cancellation and still closes the display`() = runTest {
        val dispatcher = UnconfinedTestDispatcher(testScheduler)
        val entered = CompletableDeferred<Unit>()
        var closed = false
        val painter = OffScreenPainter(
            display = OffScreenDisplay {
                entered.complete(Unit)
                try {
                    delay(5_000)
                    Bitmap.createBitmap(10, 10, Bitmap.Config.ARGB_8888)
                } finally {
                    closed = true
                }
            },
            mainDispatcher = dispatcher,
            pngDispatcher = dispatcher,
        )

        var caughtCancellation = false
        val job = launch(dispatcher) {
            assertFailsWith<CancellationException> { painter.paint(widget, area, day) }
            caughtCancellation = true
        }
        entered.await()
        job.cancel()
        job.join()

        assertTrue(closed)
        assertTrue(caughtCancellation)
    }

    @Test
    fun `paint returns null after three seconds while a preview of five seconds still arrives`() = runTest {
        val dispatcher = UnconfinedTestDispatcher(testScheduler)
        var closed = false
        val painter = OffScreenPainter(
            display = OffScreenDisplay {
                try {
                    delay(5_000)
                    Bitmap.createBitmap(10, 10, Bitmap.Config.ARGB_8888)
                } finally {
                    closed = true
                }
            },
            mainDispatcher = dispatcher,
            pngDispatcher = dispatcher,
        )

        assertNull(painter.paint(widget, area, day))
        assertEquals(3_000L, currentTime)
        assertTrue(closed)
        assertNotNull(painter.paintPreview(widget, area, day))
    }

    @Test
    fun `a language change while drawing keeps the key of the language used to draw`() = runTest {
        LocaleList.setDefault(LocaleList(Locale.US))
        val dispatcher = UnconfinedTestDispatcher(testScheduler)
        val dateRecipe = Recipe(
            template = ARRANGED_TEMPLATE,
            title = "Date",
            slots = emptyMap(),
            tokens = defaultTokens,
            tags = emptyList(),
            blocks = checkNotNull(readWidget("art: 🌿", WidgetKind.DATE)),
        )
        val dateWidget = HomeWidget(HomeWidgetId(2), dateRecipe, WidgetSetup.None)
        val painter = OffScreenPainter(
            display = OffScreenDisplay {
                LocaleList.setDefault(LocaleList(Locale.GERMANY))
                Bitmap.createBitmap(10, 10, Bitmap.Config.ARGB_8888)
            },
            mainDispatcher = dispatcher,
            pngDispatcher = dispatcher,
        )

        val page = assertNotNull(painter.paint(dateWidget, area, day))

        assertEquals(PageKey("en-US"), page.key)
    }
}
