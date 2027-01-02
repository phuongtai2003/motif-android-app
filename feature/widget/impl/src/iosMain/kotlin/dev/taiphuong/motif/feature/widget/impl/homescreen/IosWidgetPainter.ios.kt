@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package dev.taiphuong.motif.feature.widget.impl.homescreen

import androidx.compose.runtime.Composable
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.unit.Density
import dev.taiphuong.motif.core.designsystem.withPhoneDigits
import dev.taiphuong.motif.core.render.widget.DayNames
import dev.taiphuong.motif.core.render.widget.LiveTexts
import dev.taiphuong.motif.core.render.widget.pieces.PiecePlace
import dev.taiphuong.motif.core.render.widget.pieces.TextPiece
import dev.taiphuong.motif.core.render.widget.pieces.TextPieces
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.widget.WidgetPainter
import dev.taiphuong.motif.domain.widget.model.HomeWidget
import dev.taiphuong.motif.domain.widget.model.LiveText
import dev.taiphuong.motif.domain.widget.model.LiveTextName
import dev.taiphuong.motif.domain.widget.model.Sky
import dev.taiphuong.motif.domain.widget.model.TextPicture
import dev.taiphuong.motif.domain.widget.model.WeatherTexts
import dev.taiphuong.motif.domain.widget.model.WidgetArea
import dev.taiphuong.motif.domain.widget.model.WidgetCopy
import dev.taiphuong.motif.domain.widget.model.WidgetPage
import dev.taiphuong.motif.domain.widget.rule.NO_FORECAST
import dev.taiphuong.motif.domain.widget.rule.NO_VALUE
import dev.taiphuong.motif.domain.widget.rule.WEATHER_SOURCE
import dev.taiphuong.motif.domain.widget.rule.pageKeyOn
import kotlin.math.roundToInt
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDate
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image
import org.jetbrains.skia.Rect
import org.jetbrains.skia.Surface

private const val DEFAULT_SCALE = 3f
private const val SETTLE_FRAME_NANOS = 16_000_000L
private const val PIECE_WIDTH_FACTOR = 1.4f
private const val PIECE_WIDTH_MARGIN_DP = 64f
private const val PIECE_HEIGHT_FACTOR = 1.7f
private const val PIECE_HEIGHT_MARGIN_PX = 36f

private class NamedPiece(val key: String, val piece: TextPiece)

internal class IosWidgetPainter(
    private val scale: Float = DEFAULT_SCALE,
    private val currentLanguage: () -> String = ::phoneLanguage,
    private val drawing: CoroutineDispatcher = Dispatchers.Main,
    private val encoding: CoroutineDispatcher = Dispatchers.Default,
) : WidgetPainter {
    override suspend fun paint(widget: WidgetCopy, area: WidgetArea, day: LocalDate): WidgetPage? =
        withContext(encoding) {
            val language = currentLanguage()
            val names = phoneDayNames(language)
            val liveTexts = LiveTexts()
            val picture = page(widget, area, day, liveTexts, names)
            val texts = liveTexts.all()
            val pieces = if (widget is HomeWidget) piecesOf(widget.recipe, texts, names) else emptyList()
            WidgetPage(area, widget.pageKeyOn(day, language), texts, picture, pieces)
        }

    override suspend fun paintPreview(
        widget: WidgetCopy,
        area: WidgetArea,
        day: LocalDate,
        weather: WeatherTexts?,
    ): WidgetPage? = withContext(encoding) {
        val language = currentLanguage()
        val picture = page(widget, area, day, liveTexts = null, phoneDayNames(language), weather)
        WidgetPage(area, widget.pageKeyOn(day, language), emptyList(), picture)
    }

    private suspend fun page(
        widget: WidgetCopy,
        area: WidgetArea,
        day: LocalDate,
        liveTexts: LiveTexts?,
        names: DayNames,
        weather: WeatherTexts? = null,
    ): ByteArray {
        val image = draw((area.width * scale).roundToInt(), (area.height * scale).roundToInt()) {
            WidgetCopyPage(widget, area, day, liveTexts, names, weather)
        }
        return try {
            image.encodePng()
        } finally {
            image.close()
        }
    }

    private suspend fun piecesOf(recipe: Recipe, texts: List<LiveText>, names: DayNames): List<TextPicture> {
        val namedPieces = texts.filter { it.number == 0 }.flatMap { piecesFor(it, names) }
        if (namedPieces.isEmpty()) return emptyList()
        val places = mutableMapOf<Int, PiecePlace>()
        val width = sheetWidth(namedPieces)
        val height = sheetHeight(namedPieces)
        val textPieces = namedPieces.map { it.piece }
        val sheet =
            draw(width, height) { TextPieces(recipe, textPieces) { index, place -> places[index] = place } }
        return try {
            val keysByName = namedPieces.groupBy({ it.piece.live.name }) { it.piece.text to it.key }
                .mapValues { (_, pairs) -> pairs.toMap() }
            namedPieces.mapIndexed { index, named ->
                val place = places.getValue(index)
                val keyByShown = keysByName[named.piece.live.name].orEmpty()
                toTextPicture(named, place, keyByShown, sheet)
            }
        } finally {
            sheet.close()
        }
    }

    private fun toTextPicture(
        named: NamedPiece,
        place: PiecePlace,
        keyByShown: Map<String, String>,
        sheet: Image,
    ): TextPicture {
        val cut = sheet.cut(place)
        val bytes = try {
            cut.encodePng()
        } finally {
            cut.close()
        }
        return TextPicture(
            name = named.piece.live.name,
            text = named.key,
            left = place.left / scale,
            top = place.top / scale,
            width = place.width / scale,
            height = place.height / scale,
            advance = place.advance / scale,
            advances = place.advances.entries.mapNotNull { (shown, width) ->
                keyByShown[shown]?.let { it to width / scale }
            }.toMap(),
            picture = bytes,
        )
    }

    private fun piecesFor(live: LiveText, names: DayNames): List<NamedPiece> {
        val digits = (0..9).map { NamedPiece("$it", TextPiece(live, it.withPhoneDigits())) }
        val colon = NamedPiece(":", TextPiece(live, ":", isBetweenDigits = true))
        return when (live.name) {
            LiveTextName.TIME -> digits + colon + NamedPiece("-", TextPiece(live, "–"))

            LiveTextName.WEEKDAY -> wordPieces(live, names.weekdays)

            LiveTextName.MONTH -> wordPieces(live, names.months)

            LiveTextName.DAY, LiveTextName.DAYS_LEFT -> digits

            LiveTextName.TEMPERATURE, LiveTextName.HOUR_DEGREES -> digits + textPieces(live, listOf("-", "°", NO_VALUE))

            LiveTextName.HIGH_AND_LOW -> digits + textPieces(live, listOf("-", "°", "▲", "▼", " ", NO_FORECAST))

            LiveTextName.HOUR -> digits + colon + textPieces(live, listOf(" AM", " PM", NO_VALUE))

            LiveTextName.SOURCE ->
                digits + colon + textPieces(live, listOf(" AM", " PM", " · $WEATHER_SOURCE", WEATHER_SOURCE))

            LiveTextName.SKY, LiveTextName.HOUR_SKY ->
                textPieces(live, Sky.entries.flatMap { listOf(it.day, it.night) }.distinct())
        }
    }

    private fun textPieces(live: LiveText, texts: List<String>): List<NamedPiece> =
        texts.map { NamedPiece(it, TextPiece(live, it)) }

    private fun wordPieces(live: LiveText, words: List<String>): List<NamedPiece> =
        words.mapIndexed { index, word ->
            val shown = if (live.isCapitals) word.uppercase() else word
            NamedPiece("${index + 1}", TextPiece(live, shown))
        }

    private fun sheetWidth(pieces: List<NamedPiece>): Int = pieces.maxOf { named ->
        val live = named.piece.live
        val characterWidth = live.size + live.letterSpacing.coerceAtLeast(0f)
        val platePadding = live.plate?.let { (live.left - it.left) * 2f } ?: 0f
        ((named.piece.text.length * characterWidth * PIECE_WIDTH_FACTOR + platePadding + PIECE_WIDTH_MARGIN_DP) * scale)
            .roundToInt()
    }

    private fun sheetHeight(pieces: List<NamedPiece>): Int = pieces.sumOf { named ->
        val live = named.piece.live
        val rowHeight = live.plate?.height ?: (live.size * PIECE_HEIGHT_FACTOR)
        (rowHeight * scale + PIECE_HEIGHT_MARGIN_PX).roundToInt()
    }

    private suspend fun draw(width: Int, height: Int, content: @Composable () -> Unit): Image = withContext(drawing) {
        val scene = ImageComposeScene(width, height, Density(scale, 1f), content = content)
        try {
            scene.render(0).close()
            scene.render(SETTLE_FRAME_NANOS)
        } finally {
            scene.close()
        }
    }

    private fun Image.cut(place: PiecePlace): Image {
        val surface = Surface.makeRasterN32Premul(place.width, place.height)
        return try {
            surface.canvas.drawImageRect(
                this,
                Rect.makeXYWH(0f, place.y.toFloat(), place.width.toFloat(), place.height.toFloat()),
                Rect.makeWH(place.width.toFloat(), place.height.toFloat()),
            )
            surface.makeImageSnapshot()
        } finally {
            surface.close()
        }
    }

    private fun Image.encodePng(): ByteArray {
        val data = checkNotNull(encodeToData(EncodedImageFormat.PNG))
        return try {
            data.bytes
        } finally {
            data.close()
        }
    }
}
