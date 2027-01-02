package dev.taiphuong.motif.feature.widget.impl.homescreen

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Rect
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextClock
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import dev.taiphuong.motif.core.render.widget.HomeWidgetPage
import dev.taiphuong.motif.core.render.widget.LiveTexts
import dev.taiphuong.motif.core.testing.fixture.copenhagen
import dev.taiphuong.motif.core.testing.fixture.hottestWeather
import dev.taiphuong.motif.domain.design.blocks.ARRANGED_TEMPLATE
import dev.taiphuong.motif.domain.design.blocks.BlockLook
import dev.taiphuong.motif.domain.design.blocks.defaultTokens
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.design.widget.readWidget
import dev.taiphuong.motif.domain.widget.model.HomeWidget
import dev.taiphuong.motif.domain.widget.model.HomeWidgetId
import dev.taiphuong.motif.domain.widget.model.LiveText
import dev.taiphuong.motif.domain.widget.model.LiveTextName
import dev.taiphuong.motif.domain.widget.model.PageKey
import dev.taiphuong.motif.domain.widget.model.WeatherTexts
import dev.taiphuong.motif.domain.widget.model.WidgetArea
import dev.taiphuong.motif.domain.widget.model.WidgetPage
import dev.taiphuong.motif.domain.widget.model.WidgetSetup
import dev.taiphuong.motif.domain.widget.rule.weatherWithoutForecast
import kotlin.math.abs
import kotlin.test.assertEquals
import kotlinx.datetime.LocalDate
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.xmlpull.v1.XmlPullParser

private const val DENSITY = 3
private const val COLOR_DIFF_THRESHOLD = 60
private const val MAX_PIXEL_OFFSET = 1
private const val MAX_WEATHER_OFFSET = 2

private data class Pictures(val drawn: Bitmap, val written: Bitmap, val bare: Bitmap, val texts: List<LiveText>)

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w900dp-h900dp-xxhdpi", application = android.app.Application::class)
class WrittenTextTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private var content by mutableStateOf<@Composable () -> Unit>({})
    private val sampleDay = LocalDate(2027, 5, 14)
    private val countdownTarget = LocalDate(2027, 5, 26)
    private val words = mapOf(
        LiveTextName.TIME to "9:41",
        LiveTextName.WEEKDAY to "Friday",
        LiveTextName.MONTH to "May",
        LiveTextName.DAY to "14",
        LiveTextName.DAYS_LEFT to "12",
    )
    private val weatherWithoutValues =
        weatherWithoutForecast(copenhagen.name).copy(highAndLow = hottestWeather.highAndLow)
    private val fonts = listOf("sans", "serif", "mono")
    private val areas = listOf(
        WidgetArea(406, 225),
        WidgetArea(195, 225),
        WidgetArea(406, 462),
        WidgetArea(320, 150),
        WidgetArea(880, 112),
    )

    @Test
    fun `written texts in three fonts, loudest looks and five areas sit within one pixel of drawn texts`() {
        showContent()
        val problems = mutableListOf<String>()

        val widgets = listOf(
            "clock-filled" to loudRecipe(
                WidgetKind.CLOCK,
                "art: 🍓\nlabel: Strawberry o'clock",
                BlockLook.BIG_VALUE_FILLED,
            ),
            "clock-colored" to loudRecipe(
                WidgetKind.CLOCK,
                "art: 🍓\nlabel: Strawberry o'clock",
                BlockLook.BIG_VALUE_COLORED,
            ),
            "date-marker-chip" to loudRecipe(
                WidgetKind.DATE,
                "art: 🍋",
                BlockLook.HEADING_MARKER,
                BlockLook.CAPTION_CHIP,
                BlockLook.BIG_VALUE_FILLED,
            ),
            "date-capitals" to loudRecipe(
                WidgetKind.DATE,
                "art: 🌿",
                BlockLook.HEADING_COLORED,
                BlockLook.CAPTION_CAPITALS,
                BlockLook.BIG_VALUE_PLAIN,
            ),
            "countdown-colored" to loudRecipe(
                WidgetKind.COUNTDOWN,
                "art: ⛩️\nlabel: days until Japan",
                BlockLook.BIG_VALUE_COLORED,
            ),
            "countdown-filled" to loudRecipe(
                WidgetKind.COUNTDOWN,
                "art: ⛩️\nlabel: days until Japan",
                BlockLook.BIG_VALUE_FILLED,
            ),
        )

        widgets.forEach { (label, baseRecipe) ->
            fonts.forEach { font ->
                val recipe = baseRecipe.copy(tokens = baseRecipe.tokens + ("font" to TokenValue.Option(font)))
                val setup = if (recipe.blocks?.widget == WidgetKind.COUNTDOWN) {
                    WidgetSetup.Countdown(countdownTarget)
                } else {
                    WidgetSetup.None
                }
                val widget = HomeWidget(HomeWidgetId(1), recipe, setup)
                areas.forEach { area -> problems += problemsOf("$label $font $area", widget, area) }
            }
        }

        assertEquals(emptyList(), problems)
    }

    @Test
    fun `each pixel of written weather lies within two pixels of drawn weather in three fonts and five areas`() {
        showContent()
        val problems = mutableListOf<String>()
        val looks = listOf(
            listOf(BlockLook.CAPTION_CHIP, BlockLook.BIG_VALUE_COLORED),
            listOf(BlockLook.CAPTION_CAPITALS, BlockLook.BIG_VALUE_FILLED),
        )

        looks.forEach { (caption, value) ->
            val baseRecipe = loudRecipe(WidgetKind.WEATHER, "label: Copenhagen", caption, value)
            fonts.forEach { font ->
                val recipe = baseRecipe.copy(tokens = baseRecipe.tokens + ("font" to TokenValue.Option(font)))
                val widget = HomeWidget(HomeWidgetId(1), recipe, WidgetSetup.Weather(copenhagen))
                listOf(hottestWeather, weatherWithoutValues).forEach { weather ->
                    areas.forEach { area ->
                        val pictures = picturesOf(widget, area, weather)
                        problems += pictures.strayPixels().map { "${weather.temperature} $value $font $area: $it" }
                    }
                }
            }
        }

        assertEquals(emptyList(), problems)
    }

    @Test
    fun `the written marker encloses the whole word Friday in all three fonts`() {
        showContent()
        val problems = mutableListOf<String>()
        val darkBackground = listOf("#101010", "#202020", "#C8452B", "#F2A541", "#FFFFFF")
        val baseRecipe = loudRecipe(
            WidgetKind.DATE,
            "art: 🍋",
            BlockLook.HEADING_MARKER,
            BlockLook.CAPTION_PLAIN,
            BlockLook.BIG_VALUE_PLAIN,
            colors = darkBackground,
        )

        fonts.forEach { font ->
            val recipe = baseRecipe.copy(tokens = baseRecipe.tokens + ("font" to TokenValue.Option(font)))
            val widget = HomeWidget(HomeWidgetId(1), recipe, WidgetSetup.None)
            areas.forEach { area ->
                val widthPx = area.width * DENSITY
                val heightPx = area.height * DENSITY
                val live = LiveTexts()
                val bare = renderCompose(widthPx, heightPx) {
                    HomeWidgetPage(recipe, area, sampleDay, liveTexts = live)
                }
                val texts = live.all()
                val weekday = texts.single { it.name == LiveTextName.WEEKDAY }
                val plate = checkNotNull(weekday.plate)
                val page = WidgetPage(area, PageKey("en-US"), texts, ByteArray(0))
                val views = WidgetViews(composeRule.activity)
                val remoteViews = views.pageView(widget, DecodedPage(page, bare), sampleDay)
                val writtenBitmap = renderRemoteViews(remoteViews, texts, widthPx, heightPx)

                val searchLeft = ((plate.left * DENSITY).toInt() - 6).coerceAtLeast(0)
                val searchTop = ((plate.top * DENSITY).toInt() - 6).coerceAtLeast(0)
                val searchRight = ((plate.left + weekday.width + (weekday.left - plate.left) * 2) * DENSITY)
                    .toInt().plus(24).coerceAtMost(widthPx - 1)
                val searchBottom = ((plate.top + plate.height) * DENSITY).toInt().plus(12).coerceAtMost(heightPx - 1)

                var markerLeft = Int.MAX_VALUE
                var markerRight = Int.MIN_VALUE
                var markerTop = Int.MAX_VALUE
                var markerBottom = Int.MIN_VALUE
                for (y in searchTop..searchBottom) {
                    for (x in searchLeft..searchRight) {
                        val pixel = writtenBitmap.getPixel(x, y)
                        val isMarkerRed = Color.red(pixel) > 150 && Color.green(pixel) < 100 && Color.blue(pixel) < 80
                        if (isMarkerRed) {
                            markerLeft = minOf(markerLeft, x)
                            markerRight = maxOf(markerRight, x)
                            markerTop = minOf(markerTop, y)
                            markerBottom = maxOf(markerBottom, y)
                        }
                    }
                }
                val outside = mutableListOf<String>()
                for (y in searchTop..searchBottom) {
                    for (x in searchLeft..searchRight) {
                        val pixel = writtenBitmap.getPixel(x, y)
                        val isBrightText = Color.red(pixel) > 90 && Color.green(pixel) > 90 && Color.blue(pixel) > 90
                        if (isBrightText && (x < markerLeft || x > markerRight || y < markerTop || y > markerBottom)) {
                            outside += "($x,$y)"
                        }
                    }
                }
                if (markerLeft == Int.MAX_VALUE || outside.isNotEmpty()) {
                    val marker = "$markerLeft..$markerRight, $markerTop..$markerBottom"
                    problems += "$font $area: marker=$marker outside=${outside.take(5)}"
                }
            }
        }

        assertEquals(emptyList(), problems)
    }

    @Test
    fun `bold and capitals layouts use textFontWeight 700 in place of textStyle`() {
        val context = composeRule.activity
        val area = WidgetArea(406, 225)
        val cases = listOf(
            LiveText(LiveTextName.TIME, 10f, 80f, 100f, 48f, isBold = true, 0f, Color.BLACK, false, false, null),
            LiveText(LiveTextName.WEEKDAY, 10f, 80f, 100f, 24f, isBold = false, 0f, Color.BLACK, false, true, null),
            LiveText(LiveTextName.DAYS_LEFT, 10f, 80f, 100f, 48f, isBold = true, 0f, Color.BLACK, false, false, null),
        )
        val androidNamespace = "http://schemas.android.com/apk/res/android"
        val baseRecipe = loudRecipe(
            WidgetKind.COUNTDOWN,
            "art: ⛩️\nlabel: days until Japan",
            BlockLook.BIG_VALUE_COLORED,
        )

        fonts.forEach { font ->
            val recipe = baseRecipe.copy(tokens = baseRecipe.tokens + ("font" to TokenValue.Option(font)))
            val widget = HomeWidget(HomeWidgetId(1), recipe, WidgetSetup.Countdown(countdownTarget))
            cases.forEach { liveText ->
                val remoteViews = context.writtenText(liveText, widget, area, sampleDay)
                val layoutId = remoteViews.layoutId
                val layoutName = context.resources.getResourceEntryName(layoutId)
                val parser = context.resources.getLayout(layoutId)
                var event = parser.eventType
                while (event != XmlPullParser.START_TAG && event != XmlPullParser.END_DOCUMENT) {
                    event = parser.next()
                }
                assertEquals(700, parser.getAttributeIntValue(androidNamespace, "textFontWeight", -1), layoutName)
                assertEquals(null, parser.getAttributeValue(androidNamespace, "textStyle"), layoutName)
                parser.close()

                val view = remoteViews.apply(context, FrameLayout(context)) as TextView
                assertEquals(700, view.typeface.weight, layoutName)
            }
        }
    }

    private fun showContent() {
        composeRule.setContent {
            Box(Modifier.fillMaxSize().wrapContentSize(Alignment.TopStart, unbounded = true)) { content() }
        }
    }

    private fun picturesOf(widget: HomeWidget, area: WidgetArea, weather: WeatherTexts? = null): Pictures {
        val widthPx = area.width * DENSITY
        val heightPx = area.height * DENSITY
        val live = LiveTexts()
        val drawn = renderCompose(widthPx, heightPx) {
            HomeWidgetPage(widget.recipe, area, sampleDay, liveTexts = null, weather = weather)
        }
        val bare = renderCompose(widthPx, heightPx) {
            HomeWidgetPage(widget.recipe, area, sampleDay, liveTexts = live, weather = weather)
        }
        val texts = live.all()
        val page = WidgetPage(area, PageKey("always"), texts, ByteArray(0))
        val remoteViews =
            WidgetViews(composeRule.activity).pageView(widget, DecodedPage(page, bare), sampleDay, weather)
        return Pictures(drawn, renderRemoteViews(remoteViews, texts, widthPx, heightPx), bare, texts)
    }

    private fun Pictures.strayPixels(): List<String> {
        val drawnInk = inkOf(drawn, bare)
        val writtenInk = inkOf(written, bare)
        return listOfNotNull(
            drawnInk.find { it.isFarFrom(writtenInk) }?.let { "drawn at $it but not written" },
            writtenInk.find { it.isFarFrom(drawnInk) }?.let { "written at $it but not drawn" },
        )
    }

    private fun inkOf(picture: Bitmap, bare: Bitmap): Set<Pair<Int, Int>> {
        val wholePicture = Rect(0, 0, bare.width - 1, bare.height - 1)
        val pixels = picture.pixelsIn(wholePicture)
        val barePixels = bare.pixelsIn(wholePicture)
        return pixels.indices.filter { isInk(pixels[it], barePixels[it]) }
            .map { it % bare.width to it / bare.width }
            .toSet()
    }

    private fun Pair<Int, Int>.isFarFrom(ink: Set<Pair<Int, Int>>): Boolean {
        val offsets = -MAX_WEATHER_OFFSET..MAX_WEATHER_OFFSET
        return offsets.none { down -> offsets.any { right -> first + right to second + down in ink } }
    }

    private fun problemsOf(label: String, widget: HomeWidget, area: WidgetArea): List<String> {
        val (drawn, written, bare, texts) = picturesOf(widget, area)
        return listOfNotNull(problemBetween(label, diffBounds(drawn, bare), diffBounds(written, bare))) +
            texts.mapNotNull { text ->
                val region = regionOf(text, bare.width, bare.height)
                val drawnPart = diffBounds(drawn, bare, region)
                problemBetween("$label ${text.name}", drawnPart, diffBounds(written, bare, region))
            }
    }

    private fun problemBetween(label: String, drawn: Rect?, written: Rect?): String? {
        if (drawn == null || written == null) return "$label: missing diff drawn=$drawn written=$written"
        val offsets = listOf(
            abs(drawn.left - written.left),
            abs(drawn.top - written.top),
            abs(drawn.right - written.right),
            abs(drawn.bottom - written.bottom),
        )
        return "$label: drawn=$drawn written=$written offsets=$offsets".takeIf { offsets.any { it > MAX_PIXEL_OFFSET } }
    }

    private fun renderCompose(widthPx: Int, heightPx: Int, page: @Composable () -> Unit): Bitmap {
        content = page
        composeRule.waitForIdle()
        return composeRule.activity.window.decorView.renderToBitmap(widthPx, heightPx)
    }

    private fun renderRemoteViews(
        remoteViews: android.widget.RemoteViews,
        texts: List<dev.taiphuong.motif.domain.widget.model.LiveText>,
        widthPx: Int,
        heightPx: Int,
    ): Bitmap {
        lateinit var applied: View
        composeRule.runOnUiThread {
            val context = composeRule.activity
            val parent = FrameLayout(context)
            applied = remoteViews.apply(context, parent)
            textViewsOf(applied).zip(texts).forEach { (view, liveText) ->
                if (view is TextClock) {
                    val word = words.getValue(liveText.name)
                    view.text = if (liveText.isCapitals) word.uppercase() else word
                }
            }
            applied.measure(
                View.MeasureSpec.makeMeasureSpec(widthPx, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(heightPx, View.MeasureSpec.EXACTLY),
            )
            applied.layout(0, 0, widthPx, heightPx)
        }
        return applied.renderToBitmap(widthPx, heightPx)
    }

    private fun View.renderToBitmap(widthPx: Int, heightPx: Int): Bitmap =
        Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888).also { draw(Canvas(it)) }

    private fun textViewsOf(view: View): List<TextView> = when (view) {
        is TextView -> listOf(view)
        is ViewGroup -> (0 until view.childCount).flatMap { textViewsOf(view.getChildAt(it)) }
        else -> emptyList()
    }

    private fun regionOf(
        text: dev.taiphuong.motif.domain.widget.model.LiveText,
        widthPx: Int,
        heightPx: Int,
    ): Rect {
        val plate = text.plate
        val margin = 4
        val left = (((plate?.left ?: text.left) * DENSITY).toInt() - margin).coerceAtLeast(0)
        val top = (((plate?.top ?: (text.baseline - text.size)) * DENSITY).toInt() - margin).coerceAtLeast(0)
        val right = (
            (
                if (plate != null) {
                    plate.left + text.width + (text.left - plate.left) * 2
                } else {
                    text.left + text.width
                }
                ) * DENSITY
            ).toInt().plus(margin).coerceAtMost(widthPx - 1)
        val bottom = (
            (
                if (plate != null) {
                    plate.top + plate.height
                } else {
                    text.baseline + text.size * 0.35f
                }
                ) * DENSITY
            ).toInt().plus(margin).coerceAtMost(heightPx - 1)
        return Rect(left, top, right, bottom)
    }

    private fun diffBounds(a: Bitmap, b: Bitmap, region: Rect = Rect(0, 0, a.width - 1, a.height - 1)): Rect? {
        var bounds: Rect? = null
        val pixelsOfA = a.pixelsIn(region)
        val pixelsOfB = b.pixelsIn(region)
        val regionWidth = region.width() + 1
        for (y in region.top..region.bottom) {
            for (x in region.left..region.right) {
                val index = (y - region.top) * regionWidth + x - region.left
                if (isInk(pixelsOfA[index], pixelsOfB[index])) {
                    bounds = bounds?.apply { union(x, y) } ?: Rect(x, y, x, y)
                }
            }
        }
        return bounds
    }

    private fun isInk(pixel: Int, barePixel: Int): Boolean {
        val diff = abs(Color.red(pixel) - Color.red(barePixel)) +
            abs(Color.green(pixel) - Color.green(barePixel)) +
            abs(Color.blue(pixel) - Color.blue(barePixel))
        return diff > COLOR_DIFF_THRESHOLD
    }

    private fun Bitmap.pixelsIn(region: Rect): IntArray {
        val width = region.width() + 1
        val height = region.height() + 1
        return IntArray(width * height).also { getPixels(it, 0, width, region.left, region.top, width, height) }
    }

    private fun loudRecipe(
        kind: WidgetKind,
        lines: String,
        vararg looks: BlockLook,
        colors: List<String> = listOf("#FFF6ED", "#FFFFFF", "#B83B1D", "#F2A541", "#1B120C"),
    ): Recipe {
        val blocks = checkNotNull(readWidget(lines, kind))
        return Recipe(
            template = ARRANGED_TEMPLATE,
            title = "Loud $kind",
            slots = emptyMap(),
            tokens = defaultTokens +
                listOf("bg", "surface", "primary", "accent", "text").zip(colors.map(TokenValue::Color)) +
                ("radius" to TokenValue.Number(16)) +
                ("borderWidth" to TokenValue.Number(2)),
            tags = listOf("playful"),
            blocks = blocks.copy(looks = looks.associateBy { it.kind }),
        )
    }
}
