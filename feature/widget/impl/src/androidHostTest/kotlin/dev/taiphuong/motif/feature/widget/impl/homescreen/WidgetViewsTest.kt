package dev.taiphuong.motif.feature.widget.impl.homescreen

import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Outline
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import dev.taiphuong.motif.core.testing.fixture.sampleWidgets
import dev.taiphuong.motif.core.testing.fixture.slowMonth
import dev.taiphuong.motif.core.testing.fixture.strawberryClock
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.widget.model.HomeWidget
import dev.taiphuong.motif.domain.widget.model.HomeWidgetId
import dev.taiphuong.motif.domain.widget.model.LiveText
import dev.taiphuong.motif.domain.widget.model.LiveTextName
import dev.taiphuong.motif.domain.widget.model.PageKey
import dev.taiphuong.motif.domain.widget.model.TextPlate
import dev.taiphuong.motif.domain.widget.model.WidgetArea
import dev.taiphuong.motif.domain.widget.model.WidgetPage
import dev.taiphuong.motif.domain.widget.model.WidgetSetup
import dev.taiphuong.motif.feature.widget.impl.R
import dev.taiphuong.motif.feature.widget.impl.pngBytes
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.datetime.LocalDate
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.GraphicsMode

private val iconAliasNames = listOf(
    "MainActivity",
    "BubblegumIcon",
    "TangerineIcon",
    "BlueberryIcon",
)

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class WidgetViewsTest {
    private val context: Context = RuntimeEnvironment.getApplication()
    private val views = WidgetViews(context)
    private val sampleDay = LocalDate(2027, 5, 14)

    @Test
    fun `above the limit an upright phone keeps the upright picture`() {
        assertEquals(
            listOf(upright),
            areasWithinLimit(pixelsOfEach = 800_000, screenWidth = 1_000, screenHeight = 1_001),
        )
    }

    @Test
    fun `above the limit a turned phone keeps the turned picture`() {
        assertEquals(
            listOf(turned),
            areasWithinLimit(pixelsOfEach = 800_000, screenWidth = 1_001, screenHeight = 1_000),
        )
    }

    @Test
    fun `both pictures stay while they take one and a half times the screen together`() {
        assertEquals(
            listOf(upright, turned),
            areasWithinLimit(pixelsOfEach = 750_000, screenWidth = 1_000, screenHeight = 1_000),
        )
    }

    @Test
    fun `pagesWithinLimit keeps at most sixteen pages`() {
        val widget = HomeWidget(HomeWidgetId(1), strawberryClock, WidgetSetup.None)
        val pages = List(17) { index ->
            DecodedPage(
                page = WidgetPage(WidgetArea(100 + index * 10, 100), PageKey("always"), emptyList(), ByteArray(0)),
                picture = Bitmap.createBitmap(10, 10, Bitmap.Config.ARGB_8888),
            )
        }

        val shown = pagesWithinLimit(pages, screenWidth = 1_000, screenHeight = 1_000)

        assertEquals(16, shown.size)
        assertNotNull(views.bestFirst(widget, pages, sampleDay).first())
    }

    private val upright = WidgetArea(406, 225)
    private val turned = WidgetArea(860, 112)

    private fun areasWithinLimit(pixelsOfEach: Int, screenWidth: Int, screenHeight: Int): List<WidgetArea> {
        val pages = listOf(turned, upright).map {
            DecodedPage(
                page = WidgetPage(it, PageKey("always"), emptyList(), ByteArray(0)),
                picture = Bitmap.createBitmap(1_000, pixelsOfEach / 1_000, Bitmap.Config.ARGB_8888),
            )
        }
        return pagesWithinLimit(pages, screenWidth, screenHeight).map { it.page.area }
    }

    @Test
    fun `the tap aims at MotifActivity with each of the four app icons and is explicit and immutable`() {
        registerFourAppIcons(context)

        iconAliasNames.forEach { enabledAlias ->
            enableOnlyAlias(context, enabledAlias)

            val pendingIntent = assertNotNull(openAppIntent(context), "Missing PendingIntent for $enabledAlias")
            val shadow = shadowOf(pendingIntent)

            assertTrue(shadow.isActivity, "Not an activity intent for $enabledAlias")
            assertEquals(
                ComponentName(context.packageName, "${context.packageName}.MotifActivity"),
                shadow.savedIntent.component,
                "Wrong component for $enabledAlias",
            )
            assertTrue(
                shadow.flags and PendingIntent.FLAG_IMMUTABLE != 0,
                "PendingIntent must be immutable for $enabledAlias",
            )
        }
    }

    @Test
    fun `reapplying an update removes old live texts before adding new ones`() {
        val widget = HomeWidget(HomeWidgetId(1), strawberryClock, WidgetSetup.None)
        val area = WidgetArea(406, 225)
        val time = LiveText(LiveTextName.TIME, 20f, 120f, 120f, 60f, true, 0f, -1, false, false, null)
        val page = decodedPage(WidgetPage(area, PageKey("always"), listOf(time), pngBytes(10, 10)))
        val parent = FrameLayout(context)

        val firstView = views.bestFirst(widget, listOf(page), sampleDay).first().apply(context, parent)
        val textsContainer = firstView.findViewById<ViewGroup>(R.id.texts)
        assertEquals(1, textsContainer.childCount)

        views.bestFirst(widget, listOf(page), sampleDay).first().reapply(context, firstView)
        assertEquals(1, textsContainer.childCount)
    }

    @Test
    fun `the plate behind a written text has round corners`() {
        val widget = HomeWidget(HomeWidgetId(1), strawberryClock, WidgetSetup.None)
        val plate = TextPlate(color = Color.RED, radius = 14f, left = 11f, top = 90f, height = 40f)
        val weekday = LiveText(LiveTextName.WEEKDAY, 20f, 120f, 120f, 26f, true, 0f, -1, false, false, plate)
        val page = decodedPage(WidgetPage(WidgetArea(406, 225), PageKey("en-US"), listOf(weekday), pngBytes(10, 10)))

        val applied = views.bestFirst(widget, listOf(page), sampleDay).first().apply(context, FrameLayout(context))
        val written = applied.findViewById<TextView>(R.id.live)
        written.layout(0, 0, 200, 40)
        val outline = Outline().also { written.outlineProvider.getOutline(written, it) }

        assertTrue(written.clipToOutline)
        assertEquals(14f, outline.radius)
    }

    @Test
    fun `damaged picture bytes do not crash and fall back to Open Motif once`() {
        val widget = HomeWidget(HomeWidgetId(1), slowMonth, WidgetSetup.None)
        val damaged = WidgetPage(WidgetArea(406, 225), PageKey("2027-05-14"), emptyList(), byteArrayOf(1, 2, 3))

        assertNull(views.preview(widget, damaged))
        val applied = views.bestFirst(widget, emptyList(), sampleDay).first().apply(context, FrameLayout(context))
        val message = applied.findViewById<TextView>(R.id.message)

        assertNotNull(message)
        assertEquals("Open Motif once", message.text.toString())
    }

    @Test
    fun `TalkBack describes a countdown as one sentence and leaves a clock to read its time`() {
        val countdownRecipe = sampleWidgets.first { it.blocks?.widget == WidgetKind.COUNTDOWN }
        val countdown = HomeWidget(HomeWidgetId(1), countdownRecipe, WidgetSetup.Countdown(LocalDate(2027, 5, 26)))
        val clock = HomeWidget(HomeWidgetId(2), strawberryClock, WidgetSetup.None)
        val page = decodedPage(WidgetPage(WidgetArea(406, 225), PageKey("always"), emptyList(), pngBytes(10, 10)))

        val countdownView = views.bestFirst(
            countdown,
            listOf(page),
            sampleDay,
        ).first().apply(context, FrameLayout(context))
        val clockView = views.bestFirst(clock, listOf(page), sampleDay).first().apply(context, FrameLayout(context))

        assertEquals("Countdown, 12 days until Japan", countdownView.contentDescription?.toString())
        assertNull(clockView.contentDescription)
    }

    @Test
    fun `TalkBack says 1 day instead of 1 days when one day is left`() {
        val countdownRecipe = sampleWidgets.first { it.blocks?.widget == WidgetKind.COUNTDOWN }
        val oneDayLeft = HomeWidget(HomeWidgetId(1), countdownRecipe, WidgetSetup.Countdown(LocalDate(2027, 5, 15)))
        val zeroDaysLeft = HomeWidget(HomeWidgetId(2), countdownRecipe, WidgetSetup.Countdown(sampleDay))
        val page = decodedPage(WidgetPage(WidgetArea(406, 225), PageKey("always"), emptyList(), pngBytes(10, 10)))

        val oneDayView = views.bestFirst(
            oneDayLeft,
            listOf(page),
            sampleDay,
        ).first().apply(context, FrameLayout(context))
        val zeroDaysView =
            views.bestFirst(zeroDaysLeft, listOf(page), sampleDay).first().apply(context, FrameLayout(context))

        assertEquals("Countdown, 1 day until Japan", oneDayView.contentDescription?.toString())
        assertEquals("Countdown, 0 days until Japan", zeroDaysView.contentDescription?.toString())
    }

    @Test
    fun `empty widget says Make a widget in Motif`() {
        val applied = views.empty().apply(context, FrameLayout(context))

        assertEquals("Make a widget in Motif", applied.findViewById<TextView>(R.id.message).text.toString())
    }

    private fun decodedPage(page: WidgetPage): DecodedPage = DecodedPage(page, assertNotNull(page.decodedPicture()))

    private fun registerFourAppIcons(context: Context) {
        val shadowPm = shadowOf(context.packageManager)
        val target = ComponentName(context.packageName, "${context.packageName}.MotifActivity")
        shadowPm.addActivityIfNotPresent(target)
        val launcherFilter = IntentFilter(Intent.ACTION_MAIN).apply { addCategory(Intent.CATEGORY_LAUNCHER) }
        iconAliasNames.forEach { alias ->
            val info = ActivityInfo().apply {
                packageName = context.packageName
                name = "${context.packageName}.$alias"
                targetActivity = "${context.packageName}.MotifActivity"
                applicationInfo = context.applicationInfo
                exported = true
            }
            shadowPm.addOrUpdateActivity(info)
            shadowPm.addIntentFilterForActivity(ComponentName(context.packageName, info.name), launcherFilter)
        }
    }

    private fun enableOnlyAlias(context: Context, enabledAlias: String) {
        iconAliasNames.forEach { alias ->
            val state = if (alias == enabledAlias) {
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            } else {
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED
            }
            context.packageManager.setComponentEnabledSetting(
                ComponentName(context.packageName, "${context.packageName}.$alias"),
                state,
                PackageManager.DONT_KILL_APP,
            )
        }
    }
}
