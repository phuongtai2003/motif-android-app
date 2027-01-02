package dev.taiphuong.motif.feature.widget.impl.homescreen

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import dev.taiphuong.motif.core.render.widget.DayNames
import dev.taiphuong.motif.core.render.widget.LiveTexts
import dev.taiphuong.motif.core.testing.fixture.copenhagen
import dev.taiphuong.motif.core.testing.fixture.hottestWeather
import dev.taiphuong.motif.core.testing.fixture.sampleWidgets
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.widget.model.HomeWidget
import dev.taiphuong.motif.domain.widget.model.HomeWidgetId
import dev.taiphuong.motif.domain.widget.model.WeatherTexts
import dev.taiphuong.motif.domain.widget.model.WidgetSetup
import kotlin.test.assertEquals
import kotlinx.datetime.LocalDate
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class WidgetCopyPageTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val lagoonWeather = sampleWidgets.first { it.blocks?.widget == WidgetKind.WEATHER }
    private val weatherWidget = HomeWidget(HomeWidgetId(1), lagoonWeather, WidgetSetup.Weather(copenhagen))

    @Test
    fun `a weather widget is drawn without a forecast and never with the example`() {
        draw(liveTexts = null)

        composeRule.onAllNodesWithText("No forecast").assertCountEquals(1)
        composeRule.onAllNodesWithText("Open-Meteo.com").assertCountEquals(1)
        composeRule.onAllNodesWithText("°", substring = true).assertCountEquals(0)
    }

    @Test
    fun `the preview of a weather widget shows the weather of now`() {
        draw(liveTexts = null, weather = hottestWeather)

        composeRule.onAllNodesWithText("▲ 104°  ▼ -40°").assertCountEquals(1)
        composeRule.onAllNodesWithText("12:00 PM · Open-Meteo.com").assertCountEquals(1)
        composeRule.onAllNodesWithText("No forecast").assertCountEquals(0)
    }

    @Test
    fun `a weather widget leaves a place for each value of the hour and the four next times`() {
        val liveTexts = LiveTexts()

        draw(liveTexts)

        val ofTheHour = listOf("TEMPERATURE 0", "HIGH_AND_LOW 0", "SKY 0", "SOURCE 0")
        val ofNextTimes = (0..3).flatMap { listOf("HOUR $it", "HOUR_SKY $it", "HOUR_DEGREES $it") }
        assertEquals((ofTheHour + ofNextTimes).toSet(), liveTexts.all().map { "${it.name} ${it.number}" }.toSet())
    }

    private fun draw(liveTexts: LiveTexts?, weather: WeatherTexts? = null) {
        val names = DayNames(weekdays = List(7) { "" }, months = List(12) { "" })
        composeRule.setContent {
            WidgetCopyPage(weatherWidget, largeArea, LocalDate(2027, 5, 14), liveTexts, names, weather)
        }
        composeRule.waitForIdle()
    }
}
