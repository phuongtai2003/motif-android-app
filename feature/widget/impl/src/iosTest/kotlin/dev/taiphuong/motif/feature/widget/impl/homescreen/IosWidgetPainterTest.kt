@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package dev.taiphuong.motif.feature.widget.impl.homescreen

import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.unit.Density
import dev.taiphuong.motif.core.render.widget.HomeWidgetPage
import dev.taiphuong.motif.core.render.widget.pieces.PiecePlace
import dev.taiphuong.motif.core.render.widget.pieces.TextPiece
import dev.taiphuong.motif.core.render.widget.pieces.TextPieces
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
import dev.taiphuong.motif.domain.widget.model.Sky
import dev.taiphuong.motif.domain.widget.model.TextPicture
import dev.taiphuong.motif.domain.widget.model.WeatherTexts
import dev.taiphuong.motif.domain.widget.model.WidgetArea
import dev.taiphuong.motif.domain.widget.model.WidgetPage
import dev.taiphuong.motif.domain.widget.model.WidgetSetup
import dev.taiphuong.motif.domain.widget.rule.weatherWithoutForecast
import kotlin.coroutines.CoroutineContext
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Runnable
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.number
import kotlinx.datetime.plus
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.Image
import org.jetbrains.skia.Surface

private const val SCALE = 3f
private const val COLOR_DIFF_THRESHOLD = 60
private const val MAX_PIXEL_OFFSET = 2

class IosWidgetPainterTest {
    private val areas = listOf(WidgetArea(160, 160), WidgetArea(338, 160), WidgetArea(338, 354))
    private val fonts = listOf("sans", "serif", "mono")
    private val sampleDay = LocalDate(2027, 5, 14)
    private val weatherWithoutValues =
        weatherWithoutForecast(copenhagen.name).copy(highAndLow = hottestWeather.highAndLow)

    @Test
    fun `clock date and countdown put together from pieces sit within two pixels of the drawn widget`() = runTest {
        val painter = IosWidgetPainter(
            scale = SCALE,
            currentLanguage = { "en-US" },
            drawing = Dispatchers.Unconfined,
            encoding = Dispatchers.Unconfined,
        )
        val problems = mutableListOf<String>()

        val clockWidgets = listOf(
            "clock-colored" to
                recipe(
                    WidgetKind.CLOCK,
                    "art: 🍓\nlabel: Strawberry o'clock",
                    BlockLook.PICTURE_FLOWER,
                    BlockLook.BIG_VALUE_COLORED,
                ),
            "clock-filled" to
                recipe(
                    WidgetKind.CLOCK,
                    "art: 🦉\nlabel: Night shift",
                    BlockLook.PICTURE_SCENE,
                    BlockLook.BIG_VALUE_FILLED,
                ),
        )
        clockWidgets.forEach { (label, base) ->
            fonts.forEach { font ->
                val widget = HomeWidget(HomeWidgetId(1), base.withFont(font), WidgetSetup.None)
                areas.forEach { area ->
                    checkWidget(
                        painter,
                        widget,
                        area,
                        sampleDay,
                        mapOf(
                            LiveTextName.TIME to "9:41".map {
                                "$it"
                            },
                        ),
                        "$label-$font",
                        problems,
                    )
                }
            }
        }

        val dateWidgets = listOf(
            "date-capitals" to
                recipe(
                    WidgetKind.DATE,
                    "art: 🌿",
                    BlockLook.BIG_VALUE_FILLED,
                    BlockLook.HEADING_COLORED,
                    BlockLook.CAPTION_CAPITALS,
                ),
            "date-marker-chip" to
                recipe(
                    WidgetKind.DATE,
                    "art: 🍋",
                    BlockLook.HEADING_MARKER,
                    BlockLook.CAPTION_CHIP,
                    BlockLook.PICTURE_SCENE,
                ),
        )
        val dateDays = listOf(LocalDate(2027, 1, 1), LocalDate(2027, 9, 28))
        dateWidgets.forEach { (label, base) ->
            fonts.forEach { font ->
                val widget = HomeWidget(HomeWidgetId(2), base.withFont(font), WidgetSetup.None)
                areas.forEach { area ->
                    dateDays.forEach { day ->
                        val keys = mapOf(
                            LiveTextName.WEEKDAY to listOf("${day.dayOfWeek.isoDayNumber}"),
                            LiveTextName.MONTH to listOf("${day.month.number}"),
                            LiveTextName.DAY to "${day.day}".map { "$it" },
                        )
                        checkWidget(painter, widget, area, day, keys, "$label-$font-$day", problems)
                    }
                }
            }
        }

        val countdownTarget = LocalDate(2028, 12, 31)
        val countdownWidgets = listOf(
            "countdown-colored" to
                recipe(WidgetKind.COUNTDOWN, "art: ⛩️\nlabel: days until Japan", BlockLook.BIG_VALUE_COLORED),
            "countdown-filled" to
                recipe(WidgetKind.COUNTDOWN, "art: ⛩️\nlabel: days until Japan", BlockLook.BIG_VALUE_FILLED),
        )
        val daysLeftCases = listOf(0, 12, 471)
        countdownWidgets.forEach { (label, base) ->
            fonts.forEach { font ->
                val widget = HomeWidget(HomeWidgetId(3), base.withFont(font), WidgetSetup.Countdown(countdownTarget))
                areas.forEach { area ->
                    daysLeftCases.forEach { left ->
                        val day = countdownTarget.plus(-left, DateTimeUnit.DAY)
                        val keys = mapOf(LiveTextName.DAYS_LEFT to "$left".map { "$it" })
                        checkWidget(painter, widget, area, day, keys, "$label-$font-$left", problems)
                    }
                }
            }
        }

        assertEquals(emptyList(), problems)
    }

    @Test
    fun `clock digits and colon join within two pixels across 12 and 24 hour times`() = runTest {
        val painter = IosWidgetPainter(
            scale = SCALE,
            currentLanguage = { "en-US" },
            drawing = Dispatchers.Unconfined,
            encoding = Dispatchers.Unconfined,
        )
        val base = recipe(WidgetKind.CLOCK, "art: 🍓\nlabel: Strawberry o'clock", BlockLook.BIG_VALUE_COLORED)
        val times = listOf("9:41", "11:11", "17:17", "20:48", "04:47", "1:10", "23:59")
        val problems = mutableListOf<String>()

        fonts.forEach { font ->
            val styledRecipe = base.withFont(font)
            val widget = HomeWidget(HomeWidgetId(4), styledRecipe, WidgetSetup.None)
            val page = assertNotNull(painter.paint(widget, WidgetArea(338, 160), sampleDay))
            val live = page.texts.single { it.name == LiveTextName.TIME }
            times.forEach { time ->
                val drawn = renderWholeTime(styledRecipe, TextPiece(live, time))
                val joined = renderJoinedRow(page, time.map { "$it" }, drawn.width, drawn.height)
                val blank = blankBitmap(drawn.width, drawn.height)
                val drawnInk = assertNotNull(inkBounds(drawn, blank))
                val joinedInk = assertNotNull(inkBounds(joined, blank))
                val widthDiff = abs((drawnInk.right - drawnInk.left) - (joinedInk.right - joinedInk.left))
                val heightDiff = abs((drawnInk.bottom - drawnInk.top) - (joinedInk.bottom - joinedInk.top))
                if (widthDiff > MAX_PIXEL_OFFSET || heightDiff > MAX_PIXEL_OFFSET) {
                    problems += "$font $time: widthDiff=$widthDiff heightDiff=$heightDiff"
                }
            }
        }

        assertEquals(emptyList(), problems)
    }

    @Test
    fun `each pixel of weather put together from pieces lies within two pixels of drawn weather`() = runTest {
        val painter = IosWidgetPainter(
            scale = SCALE,
            currentLanguage = { "en-US" },
            drawing = Dispatchers.Unconfined,
            encoding = Dispatchers.Unconfined,
        )
        val looks = listOf(
            listOf(BlockLook.CAPTION_CHIP, BlockLook.BIG_VALUE_COLORED),
            listOf(BlockLook.CAPTION_CAPITALS, BlockLook.BIG_VALUE_FILLED),
        )
        val problems = mutableListOf<String>()

        looks.forEach { (caption, value) ->
            val base = recipe(WidgetKind.WEATHER, "label: Copenhagen", caption, value)
            fonts.forEach { font ->
                val widget = HomeWidget(HomeWidgetId(6), base.withFont(font), WidgetSetup.Weather(copenhagen))
                areas.forEach { area ->
                    val page = assertNotNull(painter.paint(widget, area, sampleDay))
                    listOf(hottestWeather, weatherWithoutValues).forEach { weather ->
                        val strayPixels = strayPixels(page, draw(widget.recipe, area, weather), weather)
                        problems += strayPixels.map { "${weather.temperature} $value $font $area: $it" }
                    }
                }
            }
        }

        assertEquals(emptyList(), problems)
    }

    @Test
    fun `the preview of a weather widget shows the weather of now`() = runTest {
        val painter = IosWidgetPainter(
            scale = SCALE,
            currentLanguage = { "en-US" },
            drawing = Dispatchers.Unconfined,
            encoding = Dispatchers.Unconfined,
        )
        val recipe = recipe(WidgetKind.WEATHER, "label: Copenhagen")
        val widget = HomeWidget(HomeWidgetId(8), recipe, WidgetSetup.Weather(copenhagen))
        val area = WidgetArea(338, 160)

        val preview = assertNotNull(painter.paintPreview(widget, area, sampleDay, hottestWeather))

        assertEquals(emptySet(), inkOf(decodeBitmap(preview.picture), draw(recipe, area, hottestWeather)))
    }

    @Test
    fun `weather has each sky once and the four next times share their pieces`() = runTest {
        val painter = IosWidgetPainter(
            scale = SCALE,
            currentLanguage = { "en-US" },
            drawing = Dispatchers.Unconfined,
            encoding = Dispatchers.Unconfined,
        )
        val recipe = recipe(WidgetKind.WEATHER, "label: Copenhagen")
        val widget = HomeWidget(HomeWidgetId(7), recipe, WidgetSetup.Weather(copenhagen))
        val skies = Sky.entries.flatMap { listOf(it.day, it.night) }.toSet()

        val page = assertNotNull(painter.paint(widget, WidgetArea(338, 354), sampleDay))

        val textsOfPieces = page.pieces.groupBy({ it.name }) { it.text }
        assertEquals(listOf(0, 1, 2, 3), page.texts.filter { it.name == LiveTextName.HOUR }.map { it.number })
        assertEquals(page.texts.map { it.name }.toSet(), textsOfPieces.keys)
        assertEquals(skies, textsOfPieces.getValue(LiveTextName.SKY).toSet())
        assertEquals(skies, textsOfPieces.getValue(LiveTextName.HOUR_SKY).toSet())
        textsOfPieces.forEach { (name, texts) -> assertEquals(texts.distinct(), texts, "$name") }
    }

    @Test
    fun `paint runs Compose on drawing dispatcher and leaves it between page and pieces`() = runTest {
        val events = mutableListOf<String>()
        val drawing = RecordingDispatcher("drawing", StandardTestDispatcher(testScheduler), events)
        val encoding = RecordingDispatcher("encoding", StandardTestDispatcher(testScheduler), events)
        val painter = IosWidgetPainter(
            scale = SCALE,
            currentLanguage = { "en-US" },
            drawing = drawing,
            encoding = encoding,
        )
        val widget = HomeWidget(
            HomeWidgetId(5),
            recipe(WidgetKind.CLOCK, "art: 🍓\nlabel: Strawberry o'clock", BlockLook.BIG_VALUE_COLORED),
            WidgetSetup.None,
        )

        val page = assertNotNull(painter.paint(widget, WidgetArea(160, 160), sampleDay))

        assertTrue(page.pieces.isNotEmpty())
        assertEquals(listOf("encoding", "drawing", "encoding", "drawing", "encoding"), events)
    }

    private suspend fun checkWidget(
        painter: IosWidgetPainter,
        widget: HomeWidget,
        area: WidgetArea,
        day: LocalDate,
        keys: Map<LiveTextName, List<String>>,
        label: String,
        problems: MutableList<String>,
    ) {
        val page = assertNotNull(painter.paint(widget, area, day))
        val preview = assertNotNull(painter.paintPreview(widget, area, day))
        val full = decodeBitmap(preview.picture)
        val own = bitmapOf(compose(page) { keys.getValue(it.name) })
        val blank = decodeBitmap(page.picture)
        val expectedInk = inkBounds(full, blank)
        val actualInk = inkBounds(own, blank)
        if (expectedInk == null || actualInk == null) {
            problems += "$label $area: missing ink expected=$expectedInk actual=$actualInk"
            return
        }
        val offset = maxOf(
            abs(expectedInk.left - actualInk.left),
            abs(expectedInk.right - actualInk.right),
            abs(expectedInk.top - actualInk.top),
            abs(expectedInk.bottom - actualInk.bottom),
        )
        if (offset > MAX_PIXEL_OFFSET) {
            problems += "$label $area: offset=$offset expected=$expectedInk actual=$actualInk"
        }
    }

    private fun strayPixels(page: WidgetPage, drawn: Bitmap, weather: WeatherTexts): List<String> {
        val own = compose(page) { live -> keysOf(weather.textOf(live), page.pieces.filter { it.name == live.name }) }
        val blank = decodeBitmap(page.picture)
        val drawnInk = inkOf(drawn, blank)
        val ownInk = inkOf(bitmapOf(own), blank)
        return listOfNotNull(
            drawnInk.find { it.isFarFrom(ownInk) }?.let { "drawn at $it but not in the pieces" },
            ownInk.find { it.isFarFrom(drawnInk) }?.let { "in the pieces at $it but not drawn" },
        )
    }

    private fun inkOf(bitmap: Bitmap, blank: Bitmap): Set<Pair<Int, Int>> =
        (0 until bitmap.height).flatMap { y ->
            (0 until bitmap.width).filter { x -> colorDiffers(bitmap.getColor(x, y), blank.getColor(x, y)) }
                .map { x -> x to y }
        }.toSet()

    private fun Pair<Int, Int>.isFarFrom(ink: Set<Pair<Int, Int>>): Boolean {
        val offsets = -MAX_PIXEL_OFFSET..MAX_PIXEL_OFFSET
        return offsets.none { down -> offsets.any { right -> first + right to second + down in ink } }
    }

    private fun WeatherTexts.textOf(live: LiveText): String = when (live.name) {
        LiveTextName.TEMPERATURE -> temperature
        LiveTextName.HIGH_AND_LOW -> highAndLow
        LiveTextName.SKY -> sky
        LiveTextName.SOURCE -> source
        LiveTextName.HOUR -> hours[live.number].hour
        LiveTextName.HOUR_SKY -> hours[live.number].sky
        LiveTextName.HOUR_DEGREES -> hours[live.number].degrees
        else -> error("Weather has no ${live.name}.")
    }

    private fun keysOf(text: String, pieces: List<TextPicture>): List<String> {
        if (text.isEmpty()) return emptyList()
        val longest = pieces.map { it.text }.filter(text::startsWith).maxBy { it.length }
        return listOf(longest) + keysOf(text.drop(longest.length), pieces)
    }

    private fun draw(recipe: Recipe, area: WidgetArea, weather: WeatherTexts): Bitmap {
        val width = (area.width * SCALE).roundToInt()
        val height = (area.height * SCALE).roundToInt()
        val scene = ImageComposeScene(width, height, Density(SCALE, 1f)) {
            HomeWidgetPage(recipe, area, sampleDay, liveTexts = null, weather = weather)
        }
        return try {
            scene.render(0).close()
            bitmapOf(scene.render(16_000_000))
        } finally {
            scene.close()
        }
    }

    private fun compose(page: WidgetPage, keysOf: (LiveText) -> List<String>): Image {
        val base = Image.makeFromEncoded(page.picture)
        val surface = Surface.makeRasterN32Premul(base.width, base.height)
        return try {
            surface.canvas.drawImage(base, 0f, 0f)
            for (live in page.texts) {
                val row = keysOf(live).map { key ->
                    page.pieces.first { it.name == live.name && it.text == key }
                }
                val totalWidth = row.indices.sumOf { index ->
                    val next = row.getOrNull(index + 1)
                    (next?.let { row[index].advances[it.text] } ?: row[index].advance).toDouble()
                }.toFloat()
                var pen = if (live.isCentered) live.left + (live.width - totalWidth) / 2f else live.left
                for ((index, piece) in row.withIndex()) {
                    val pieceImage = Image.makeFromEncoded(piece.picture)
                    try {
                        surface.canvas.drawImage(
                            pieceImage,
                            (pen + piece.left) * SCALE,
                            (live.baseline + piece.top) * SCALE,
                        )
                    } finally {
                        pieceImage.close()
                    }
                    pen += row.getOrNull(index + 1)?.let { piece.advances[it.text] } ?: piece.advance
                }
            }
            surface.makeImageSnapshot()
        } finally {
            surface.close()
            base.close()
        }
    }

    private fun renderWholeTime(recipe: Recipe, piece: TextPiece): Bitmap {
        var place: PiecePlace? = null
        val scene = ImageComposeScene(width = 900, height = 360, density = Density(SCALE, 1f)) {
            TextPieces(recipe, listOf(piece)) { _, placed -> place = placed }
        }
        return try {
            scene.render(0).close()
            val image = scene.render(16_000_000)
            assertNotNull(place)
            bitmapOf(image)
        } finally {
            scene.close()
        }
    }

    private fun renderJoinedRow(page: WidgetPage, keys: List<String>, width: Int, height: Int): Bitmap {
        val surface = Surface.makeRasterN32Premul(width, height)
        return try {
            val row = keys.map { key -> page.pieces.first { it.name == LiveTextName.TIME && it.text == key } }
            var pen = 40f
            val baseline = 70f
            row.forEachIndexed { index, piece ->
                val pieceImage = Image.makeFromEncoded(piece.picture)
                try {
                    surface.canvas.drawImage(
                        pieceImage,
                        (pen + piece.left) * SCALE,
                        (baseline + piece.top) * SCALE,
                    )
                } finally {
                    pieceImage.close()
                }
                pen += row.getOrNull(index + 1)?.let { piece.advances[it.text] } ?: piece.advance
            }
            bitmapOf(surface.makeImageSnapshot())
        } finally {
            surface.close()
        }
    }

    private fun blankBitmap(width: Int, height: Int): Bitmap {
        val surface = Surface.makeRasterN32Premul(width, height)
        return try {
            bitmapOf(surface.makeImageSnapshot())
        } finally {
            surface.close()
        }
    }

    private fun decodeBitmap(bytes: ByteArray): Bitmap = bitmapOf(Image.makeFromEncoded(bytes))

    private fun bitmapOf(image: Image): Bitmap = try {
        Bitmap.makeFromImage(image)
    } finally {
        image.close()
    }

    private fun inkBounds(bitmap: Bitmap, blank: Bitmap): InkBounds? {
        var left = Int.MAX_VALUE
        var top = Int.MAX_VALUE
        var right = -1
        var bottom = -1
        for (y in 0 until bitmap.height) {
            for (x in 0 until bitmap.width) {
                if (colorDiffers(bitmap.getColor(x, y), blank.getColor(x, y))) {
                    left = minOf(left, x)
                    right = maxOf(right, x)
                    top = minOf(top, y)
                    bottom = maxOf(bottom, y)
                }
            }
        }
        return if (right < 0) null else InkBounds(left, top, right, bottom)
    }

    private fun colorDiffers(first: Int, second: Int): Boolean =
        (0..3).any { shift ->
            abs((first ushr (shift * 8) and 255) - (second ushr (shift * 8) and 255)) >
                COLOR_DIFF_THRESHOLD
        }

    private fun recipe(kind: WidgetKind, lines: String, vararg looks: BlockLook): Recipe = Recipe(
        template = ARRANGED_TEMPLATE,
        title = "Sample $kind",
        slots = emptyMap(),
        tokens = defaultTokens +
            listOf("bg", "surface", "primary", "accent", "text").zip(
                listOf("#FFF6ED", "#FFFFFF", "#B83B1D", "#F2A541", "#1B120C").map(TokenValue::Color),
            ) + ("radius" to TokenValue.Number(16)) + ("borderWidth" to TokenValue.Number(2)),
        tags = listOf("playful"),
        blocks = checkNotNull(readWidget(lines, kind)).copy(looks = looks.associateBy { it.kind }),
    )

    private fun Recipe.withFont(font: String): Recipe = copy(tokens = tokens + ("font" to TokenValue.Option(font)))
}

private data class InkBounds(val left: Int, val top: Int, val right: Int, val bottom: Int)

private class RecordingDispatcher(
    private val name: String,
    private val delegate: CoroutineDispatcher,
    private val events: MutableList<String>,
) : CoroutineDispatcher() {
    override fun dispatch(context: CoroutineContext, block: Runnable) {
        delegate.dispatch(
            context,
            Runnable {
                events += name
                block.run()
            },
        )
    }
}
