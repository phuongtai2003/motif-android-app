package dev.taiphuong.motif.core.render.widget

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.toSize
import dev.taiphuong.motif.core.render.blocks.BlocksStyle
import dev.taiphuong.motif.core.render.blocks.arrangedRecipe
import dev.taiphuong.motif.core.render.blocks.warm
import dev.taiphuong.motif.core.render.toDesignTokens
import dev.taiphuong.motif.core.testing.fixture.copenhagen
import dev.taiphuong.motif.core.testing.fixture.hottestWeather
import dev.taiphuong.motif.domain.design.blocks.BlockArrangement
import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.design.blocks.BlockLook
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.design.widget.WidgetSize
import dev.taiphuong.motif.domain.design.widget.blocksAt
import dev.taiphuong.motif.domain.design.widget.readWidget
import dev.taiphuong.motif.domain.design.widget.withCaption
import dev.taiphuong.motif.domain.widget.model.WeatherTexts
import dev.taiphuong.motif.domain.widget.rule.weatherWithoutForecast
import kotlinx.datetime.LocalDate

private const val ROUNDING = 1f
private val widestSpace = "space" to TokenValue.Number(40)
private val longestDays = listOf(LocalDate(2026, 9, 30), LocalDate(2026, 8, 31))
private val kindsThatChangeEachDay = setOf(WidgetKind.DATE, WidgetKind.MONTH, WidgetKind.QUOTE)
private val daysWithOtherDigits = listOf(LocalDate(2026, 9, 20), LocalDate(2026, 9, 28))
private const val PADDING_OF_A_MARKER = 6f

private val longestLines = mapOf(
    WidgetKind.CLOCK to "art: ☕\nlabel: Coffee at the harbour",
    WidgetKind.DATE to "art: 🌿",
    WidgetKind.MONTH to "art: 🌙\nlabel: Everything in its own good time",
    WidgetKind.WEATHER to "label: Thành phố Hồ Chí Minh",
    WidgetKind.COUNTDOWN to "art: ✈️\nlabel: days until the big birthday",
    WidgetKind.PROGRESS to "art: 🚀",
    WidgetKind.QUOTE to "art: 💪\nlabel: Fuel your will\ntitle: Push past limits to unlock new power at dawn.\n" +
        "title: The meeting about meetings ran late.\ntitle: This coat has pockets inside its pockets.",
)

internal class LoudWidget(
    private val kind: WidgetKind,
    private val size: WidgetSize,
    private val font: String,
    private val day: LocalDate,
    private val isLoud: Boolean = true,
    private val live: LiveWeather? = null,
) {
    private val arrangement: BlockArrangement = checkNotNull(readWidget(longestLines.getValue(kind), kind)).let {
        when {
            live != null -> it.withCaption(live.city).copy(looks = it.kinds.associateWith(::loudestLookOf) + live.look)
            isLoud -> it.copy(looks = it.kinds.associateWith(::loudestLookOf))
            else -> it
        }
    }
    private val caption = arrangement.rows.flatMap { it.blocks }.find { it.kind == BlockKind.CAPTION }?.value(0)

    @Composable
    fun Draw() {
        val recipe = arrangedRecipe(arrangement, BlocksStyle.BRUTALIST, warm)
        val tokens = recipe.copy(tokens = recipe.tokens + widestSpace + ("font" to TokenValue.Option(font)))
            .toDesignTokens()
        CompositionLocalProvider(LocalClock provides clockAt(day)) {
            Box { WidgetView(arrangement, tokens, size, weather = live?.texts) }
        }
    }

    fun problemsOf(texts: List<SemanticsNode>, density: Float): List<String> {
        val widget = Rect(0f, 0f, size.width * density, size.height * density).inflate(ROUNDING)
        val outside = texts.filter { node ->
            val (left, top) = node.positionInRoot
            val (width, height) = node.size.toSize()
            left < widget.left || top < widget.top || left + width > widget.right || top + height > widget.bottom
        }
        val cut = texts.filter { (live != null || it.text != caption) && it.isCut() }
        return outside.map { "$this: “${it.text}” is outside" } + cut.map { "$this: “${it.text}” is cut" } +
            coveringPicture(texts, density).map { "$this: “${it.text}” covers the picture" }
    }

    private fun coveringPicture(texts: List<SemanticsNode>, density: Float): List<SemanticsNode> {
        val emoji = live?.texts?.sky ?: arrangement.blocksAt(day).find { it.kind == BlockKind.PICTURE }?.value(0)
        val picture = texts.find { it.text == emoji } ?: return emptyList()
        val shape = checkNotNull(picture.layoutInfo.parentInfo).coordinates.boundsInRoot().deflate(ROUNDING)
        return texts.filter { it != picture && it.boundsWithMarker(density).overlaps(shape) }
    }

    private fun SemanticsNode.boundsWithMarker(density: Float): Rect {
        val isQuote = kind == WidgetKind.QUOTE && text != caption
        return if (isQuote) boundsInRoot.inflate(PADDING_OF_A_MARKER * density) else boundsInRoot
    }

    override fun toString(): String = "$kind $size $font $day${if (isLoud) "" else " plain"} ${live ?: ""}"
}

internal val loudWidgets: List<LoudWidget> = WidgetKind.entries.flatMap { kind ->
    WidgetSize.entries.flatMap { size ->
        listOf("sans", "serif", "mono").flatMap { font ->
            val days = if (kind in kindsThatChangeEachDay) longestDays + daysWithOtherDigits else longestDays
            days.map { LoudWidget(kind, size, font, it) } +
                LoudWidget(kind, size, font, longestDays.first(), isLoud = false)
        }
    }
}

internal class LiveWeather(val city: String, captionLook: BlockLook, val texts: WeatherTexts) {
    val look = BlockKind.CAPTION to captionLook

    override fun toString() = "$city ${look.second} ${texts.temperature}"
}

private val longestCities =
    listOf("Thành phố Hồ Chí Minh", "Petropavlovsk-Kamchatsky", "Santa Cruz de Tenerife", "Llanfairpwllgwyngyll")

internal val liveWeatherWidgets: List<LoudWidget> = WidgetSize.entries.flatMap { size ->
    listOf("sans", "serif", "mono").flatMap { font ->
        listOf(BlockLook.CAPTION_PLAIN, BlockLook.CAPTION_CAPITALS, BlockLook.CAPTION_CHIP).flatMap { look ->
            longestCities.flatMap { city ->
                listOf(hottestWeather, weatherWithoutForecast(copenhagen.name)).map { texts ->
                    LoudWidget(WidgetKind.WEATHER, size, font, sampleDay, live = LiveWeather(city, look, texts))
                }
            }
        }
    }
}

private fun loudestLookOf(kind: BlockKind): BlockLook = when (kind) {
    BlockKind.PICTURE -> BlockLook.PICTURE_SCENE
    else -> kind.looks.find { it.isLoud } ?: kind.looks.last()
}

private val SemanticsNode.text: String get() = config[SemanticsProperties.Text].joinToString("") { it.text }

internal fun SemanticsNode.isCut(): Boolean {
    val layouts = mutableListOf<TextLayoutResult>()
    config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(layouts)
    val layout = layouts.single()
    val lastLine = layout.lineCount - 1
    return layout.isLineEllipsized(lastLine) ||
        layout.getLineEnd(lastLine, visibleEnd = true) < layout.layoutInput.text.length
}
