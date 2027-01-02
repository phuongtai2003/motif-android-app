package dev.taiphuong.motif.core.render.widget

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.render.blocks.BlocksPalette
import dev.taiphuong.motif.core.render.blocks.BlocksStyle
import dev.taiphuong.motif.core.render.blocks.warm
import dev.taiphuong.motif.core.render.toDesignTokens
import dev.taiphuong.motif.core.testing.fixture.copenhagen
import dev.taiphuong.motif.core.testing.fixture.hottestWeather
import dev.taiphuong.motif.domain.design.blocks.BlockLook
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.design.widget.WidgetSize
import dev.taiphuong.motif.domain.widget.model.LiveTextName
import dev.taiphuong.motif.domain.widget.model.LiveTextName.HIGH_AND_LOW
import dev.taiphuong.motif.domain.widget.model.LiveTextName.HOUR
import dev.taiphuong.motif.domain.widget.model.LiveTextName.HOUR_DEGREES
import dev.taiphuong.motif.domain.widget.model.LiveTextName.HOUR_SKY
import dev.taiphuong.motif.domain.widget.model.LiveTextName.SKY
import dev.taiphuong.motif.domain.widget.model.LiveTextName.SOURCE
import dev.taiphuong.motif.domain.widget.model.LiveTextName.TEMPERATURE
import dev.taiphuong.motif.domain.widget.model.WidgetArea
import dev.taiphuong.motif.domain.widget.rule.weatherWithoutForecast
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.datetime.LocalDate
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w900dp-h900dp-xhdpi")
class WidgetViewTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `no text leaves a widget or covers its picture and no value is cut in any font and size`() {
        assertEquals(emptyList(), problemsOf(loudWidgets))
    }

    @Test
    fun `live weather and the longest cities are whole in any font and size`() {
        assertEquals(emptyList(), problemsOf(liveWeatherWidgets))
    }

    @Test
    fun `live weather has one place and size for each text whatever the forecast says`() {
        var weather by mutableStateOf(hottestWeather)
        var liveTexts by mutableStateOf(LiveTexts())
        composeRule.setContent {
            key(liveTexts) {
                HomeWidgetPage(cityInChip, WidgetArea(338, 354), sampleDay, liveTexts, weather = weather)
            }
        }
        composeRule.waitForIdle()
        val textsOfHotDay = liveTexts.all()

        weather = weatherWithoutForecast(copenhagen.name)
        liveTexts = LiveTexts()
        composeRule.waitForIdle()

        val oneOfEach = listOf(TEMPERATURE, HIGH_AND_LOW, SKY, SOURCE).map { it to 0 }
        val fourOfEach = listOf(HOUR, HOUR_SKY, HOUR_DEGREES).flatMap { name -> List(4) { name to it } }
        assertEquals((oneOfEach + fourOfEach).toSet(), textsOfHotDay.map { it.name to it.number }.toSet())
        assertEquals(textsOfHotDay.toSet(), liveTexts.all().toSet())
    }

    @Test
    fun `a city in a chip is whole in the small weather`() {
        composeRule.setContent {
            CompositionLocalProvider(LocalClock provides clockAt(sampleDay)) {
                WidgetView(checkNotNull(cityInChip.blocks), cityInChip.toDesignTokens(), WidgetSize.SMALL)
            }
        }

        assertFalse(composeRule.onNodeWithText("Copenhagen").fetchSemanticsNode().isCut())
    }

    @Test
    fun `a font size of 200 percent does not change a widget`() {
        var fontScale by mutableFloatStateOf(1f)
        composeRule.setContent {
            val density = Density(LocalDensity.current.density, fontScale)
            CompositionLocalProvider(LocalDensity provides density, LocalClock provides clockAt(sampleDay)) {
                Box(Modifier.size(300.dp)) { WidgetHomeScreen(widgetSamples.getValue(WidgetKind.DATE)) }
            }
        }
        val pixels = pixels()

        fontScale = 2f

        assertContentEquals(pixels, pixels())
    }

    @Test
    fun `no text is cut in five areas across all six widget kinds`() {
        val areas = listOf(
            WidgetArea(406, 225),
            WidgetArea(195, 225),
            WidgetArea(406, 462),
            WidgetArea(320, 150),
            WidgetArea(880, 112),
        )
        val kinds = WidgetKind.entries - WidgetKind.WEATHER
        val cases = kinds.flatMap { kind -> areas.map { area -> kind to area } }
        var current by mutableStateOf(cases.first())
        composeRule.setContent {
            key(current) {
                HomeWidgetPage(widgetSamples.getValue(current.first), current.second, sampleDay, liveTexts = null)
            }
        }

        val cut = cases.flatMap { case ->
            current = case
            composeRule.waitForIdle()
            composeRule
                .onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true)
                .fetchSemanticsNodes()
                .filter { it.isCut() }
                .map { "${case.first} ${case.second}: ${it.config[SemanticsProperties.Text]}" }
        }

        assertEquals(emptyList(), cut)
    }

    @Test
    fun `longest weekdays in Vietnamese and German fit without cutting and keep one size across the week`() {
        val areas = listOf(
            WidgetArea(406, 225),
            WidgetArea(195, 225),
            WidgetArea(406, 462),
            WidgetArea(320, 150),
            WidgetArea(880, 112),
        )
        val vietnamese = DayNames(
            weekdays = listOf("Thứ Hai", "Thứ Ba", "Thứ Tư", "Thứ Năm", "Thứ Sáu", "Thứ Bảy", "Chủ Nhật"),
            months = List(12) { "Tháng ${it + 1}" },
        )
        val german = DayNames(
            weekdays = listOf("Montag", "Dienstag", "Mittwoch", "Donnerstag", "Freitag", "Samstag", "Sonntag"),
            months = listOf(
                "Januar",
                "Februar",
                "März",
                "April",
                "Mai",
                "Juni",
                "Juli",
                "August",
                "September",
                "Oktober",
                "November",
                "Dezember",
            ),
        )
        val weekStart = LocalDate(2027, 5, 10)
        val fonts = listOf("sans", "serif", "mono")
        val cases = listOf("vi" to vietnamese, "de" to german).flatMap { (lang, names) ->
            fonts.flatMap { font -> areas.map { Triple(lang to names, font, it) } }
        }
        var current by mutableStateOf(cases.first())
        var currentDay by mutableStateOf(weekStart)
        var live by mutableStateOf<LiveTexts?>(null)
        composeRule.setContent {
            key(current, currentDay, live) {
                val (langAndNames, font, area) = current
                val recipe = widgetRecipe(
                    WidgetKind.DATE,
                    "art: 🌿",
                    BlocksStyle.BRUTALIST,
                    warm,
                    BlockLook.HEADING_MARKER,
                ).let {
                    it.copy(
                        tokens = it.tokens + ("font" to TokenValue.Option(font)) + ("space" to TokenValue.Number(40)),
                    )
                }
                HomeWidgetPage(recipe, area, currentDay, liveTexts = live, names = langAndNames.second)
            }
        }

        val problems = mutableListOf<String>()
        cases.forEach { case ->
            current = case
            val sizes = (0 until 7).map { offset ->
                currentDay = LocalDate(2027, 5, 10 + offset)
                live = null
                composeRule.waitForIdle()
                val cut = composeRule
                    .onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true)
                    .fetchSemanticsNodes()
                    .filter { it.isCut() }
                if (cut.isNotEmpty()) {
                    problems += "${case.first.first} ${case.second} ${case.third} day $offset: cut"
                }
                val collected = LiveTexts()
                live = collected
                composeRule.waitForIdle()
                collected.all().single { it.name == LiveTextName.WEEKDAY }.size
            }
            if (sizes.distinct().size != 1) {
                problems += "${case.first.first} ${case.second} ${case.third}: sizes differed $sizes"
            }
        }

        assertEquals(emptyList(), problems)
    }

    @Test
    fun `no letter of Friday leaves its marker in any font`() {
        val areas = listOf(WidgetArea(406, 225), WidgetArea(195, 225), WidgetArea(406, 462))
        val fonts = listOf("sans", "serif", "mono")
        val cases = fonts.flatMap { font -> areas.map { font to it } }
        var current by mutableStateOf(cases.first())
        val darkMarkerPalette = BlocksPalette("#101010", "#202020", "#C8452B", "#F2A541", "#FFFFFF")
        composeRule.setContent {
            key(current) {
                val (font, area) = current
                val recipe = widgetRecipe(
                    WidgetKind.DATE,
                    "art: 🍋",
                    BlocksStyle.BRUTALIST,
                    darkMarkerPalette,
                    BlockLook.HEADING_MARKER,
                ).let { it.copy(tokens = it.tokens + ("font" to TokenValue.Option(font))) }
                HomeWidgetPage(recipe, area, LocalDate(2027, 5, 14), liveTexts = null)
            }
        }

        val problems = cases.mapNotNull { case ->
            current = case
            composeRule.waitForIdle()
            val node = composeRule.onNodeWithText("Friday").fetchSemanticsNode()
            val markerBounds = checkNotNull(node.layoutInfo.parentInfo?.parentInfo).coordinates.boundsInRoot()
            val image = composeRule.onRoot().captureToImage().toPixelMap()
            val searchLeft = (markerBounds.left.toInt() - 4).coerceAtLeast(0)
            val searchRight = (markerBounds.right.toInt() + 12).coerceAtMost(image.width - 1)
            val searchTop = (markerBounds.top.toInt() - 4).coerceAtLeast(0)
            val searchBottom = (markerBounds.bottom.toInt() + 4).coerceAtMost(image.height - 1)
            var redLeft = Int.MAX_VALUE
            var redRight = Int.MIN_VALUE
            var redTop = Int.MAX_VALUE
            var redBottom = Int.MIN_VALUE
            for (y in searchTop..searchBottom) {
                for (x in searchLeft..searchRight) {
                    val c = image[x, y]
                    if (c.red > 0.6f && c.green < 0.4f && c.blue < 0.3f) {
                        redLeft = minOf(redLeft, x)
                        redRight = maxOf(redRight, x)
                        redTop = minOf(redTop, y)
                        redBottom = maxOf(redBottom, y)
                    }
                }
            }
            val stickingOut = mutableListOf<String>()
            for (y in searchTop..searchBottom) {
                for (x in searchLeft..searchRight) {
                    val c = image[x, y]
                    val isBrightText = c.red > 0.35f && c.green > 0.35f && c.blue > 0.35f
                    if (isBrightText && (x < redLeft || x > redRight || y < redTop || y > redBottom)) {
                        stickingOut += "($x,$y)"
                    }
                }
            }
            if (stickingOut.isNotEmpty()) {
                "$case: ${stickingOut.size} text pixels outside red box [$redLeft..$redRight, $redTop..$redBottom], first=${stickingOut.first()}"
            } else {
                null
            }
        }

        assertEquals(emptyList(), problems)
    }

    private fun problemsOf(widgets: List<LoudWidget>): List<String> {
        var widget by mutableStateOf(widgets.first())
        composeRule.setContent { key(widget) { widget.Draw() } }
        return widgets.flatMap { next ->
            widget = next
            composeRule.waitForIdle()
            val texts = composeRule
                .onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true)
                .fetchSemanticsNodes()
            next.problemsOf(texts, composeRule.density.density)
        }
    }

    private fun pixels(): IntArray = composeRule.onRoot().captureToImage().toPixelMap().buffer
}
