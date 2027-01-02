package dev.taiphuong.motif.feature.widget.impl.addwidget

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.testing.fixture.copenhagen
import dev.taiphuong.motif.core.testing.fixture.kolkata
import dev.taiphuong.motif.core.testing.fixture.sampleWidgets
import dev.taiphuong.motif.core.testing.fixture.strawberryClock
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import kotlin.test.assertEquals
import kotlinx.datetime.LocalDate
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp")
class AddWidgetSheetTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val countdown = sampleWidgets.first { it.blocks?.widget == WidgetKind.COUNTDOWN }
    private val sampleToday = LocalDate(2027, 5, 14)

    @Test
    fun `countdown form disables Add until a day is picked and opens the calendar on tap`() {
        val intents = mutableListOf<AddWidgetIntent>()
        composeRule.setContent {
            MotifTheme(darkTheme = false) {
                AddWidgetContent(
                    state = AddWidgetUiState(
                        recipe = countdown,
                        step = AddWidgetStep.COUNTDOWN,
                        text = "days until Japan",
                        day = null,
                        today = sampleToday,
                    ),
                    snackbarHostState = remember { SnackbarHostState() },
                    onIntent = intents::add,
                )
            }
        }

        composeRule.onNodeWithText("Add to home screen").assertIsDisplayed()
        composeRule.onNodeWithText("Pick a day").assertIsDisplayed()
        composeRule.onNodeWithText("Add").assertIsNotEnabled()
        composeRule.onNode(isDialog()).assertDoesNotExist()

        composeRule.onNodeWithText("Pick a day").performClick()

        assertEquals(listOf<AddWidgetIntent>(AddWidgetIntent.OpenCalendar), intents)
    }

    @Test
    fun `filled countdown form enables Add and calendar dialog displays OK and Cancel`() {
        composeRule.setContent {
            MotifTheme(darkTheme = false) {
                AddWidgetContent(
                    state = AddWidgetUiState(
                        recipe = countdown,
                        step = AddWidgetStep.COUNTDOWN,
                        text = "days until Japan",
                        day = LocalDate(2027, 6, 20),
                        today = sampleToday,
                        isCalendarOpen = true,
                    ),
                    snackbarHostState = remember { SnackbarHostState() },
                    onIntent = {},
                )
            }
        }

        composeRule.onNode(isDialog()).assertIsDisplayed()
        composeRule.onNodeWithText("OK").assertIsEnabled()
        composeRule.onNodeWithText("Cancel").assertIsDisplayed()
    }

    @Test
    fun `typing a city and tapping a place send both and close the keyboard`() {
        val intents = mutableListOf<AddWidgetIntent>()
        var weather by mutableStateOf(WeatherUiState(places = listOf(copenhagen, kolkata)))
        composeRule.setContent {
            AddWidgetPicture(emptyCity.copy(weather = weather), darkTheme = false) { intent ->
                intents += intent
                if (intent is AddWidgetIntent.SetCityText) weather = weather.copy(text = intent.text)
                if (intent is AddWidgetIntent.PickCity) weather = WeatherUiState(intent.city.name, city = intent.city)
            }
        }

        composeRule.onNodeWithText("Add").assertIsNotEnabled()
        composeRule.onNodeWithText("City").performClick().assertIsFocused().performTextInput("Kol")
        composeRule.onNodeWithText("West Bengal, India", substring = true).performClick()

        composeRule.onNodeWithText("Kolkata").assertIsNotFocused()
        assertEquals(listOf(AddWidgetIntent.SetCityText("Kol"), AddWidgetIntent.PickCity(kolkata)), intents.toList())
    }

    @Test
    fun `a missing connection is the error of the field and has Try again below it`() {
        val intents = mutableListOf<AddWidgetIntent>()
        showWeather(WeatherUiState("Copenhagen", problem = CityProblem.NO_CONNECTION), intents::add)

        val problem = "No connection. Motif looks up cities online."
        composeRule.onNodeWithText("City").assert(hasError(problem))
        composeRule.onNodeWithText(problem, useUnmergedTree = true).assert(isLiveRegion)
        composeRule.onNodeWithText("Try again").performClick()

        assertEquals(listOf<AddWidgetIntent>(AddWidgetIntent.TryAgain), intents)
    }

    @Test
    fun `a name that no city has is the error of the field without Try again`() {
        showWeather(WeatherUiState("Copnhagn", problem = CityProblem.NONE_FOUND))

        composeRule.onNodeWithText("City").assert(hasError("No city found. Check the spelling."))
        composeRule.onNodeWithText("Try again").assertDoesNotExist()
    }

    @Test
    fun `the turning circle says that it is loading`() {
        showWeather(WeatherUiState("Copenh", isLoading = true))

        composeRule.onNodeWithContentDescription("Loading", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun `the credit opens the licence of Open-Meteo`() {
        val opened = mutableListOf<String>()
        showWeather(WeatherUiState(), openAddress = opened::add)

        composeRule.onNodeWithText("Weather data by Open-Meteo.com").performClick()

        assertEquals(listOf("https://open-meteo.com/en/licence"), opened)
    }

    @Test
    fun `a phone without a browser says so`() {
        showWeather(WeatherUiState(), openAddress = { throw IllegalArgumentException("Can't open $it.") })

        composeRule.onNodeWithText("Weather data by Open-Meteo.com").performClick()

        composeRule.onNodeWithText("No app on this phone can open the page.").assertIsDisplayed()
    }

    @Test
    fun `by hand step shows all three instructions`() {
        composeRule.setContent {
            MotifTheme(darkTheme = false) {
                AddWidgetContent(
                    state = AddWidgetUiState(
                        recipe = strawberryClock,
                        step = AddWidgetStep.BY_HAND,
                        today = sampleToday,
                    ),
                    snackbarHostState = remember { SnackbarHostState() },
                    onIntent = {},
                )
            }
        }

        composeRule.onNodeWithText("Add it by hand").assertIsDisplayed()
        composeRule.onNodeWithText("Touch and hold an empty place on the home screen").assertIsDisplayed()
        composeRule.onNodeWithText("Tap “Widgets” or “Kit”, and look for Motif").assertIsDisplayed()
        composeRule.onNodeWithText("Drag the Motif widget to its place, or tap “Add”").assertIsDisplayed()
    }

    private val isLiveRegion = SemanticsMatcher.keyIsDefined(SemanticsProperties.LiveRegion)

    private fun hasError(text: String) = SemanticsMatcher.expectValue(SemanticsProperties.Error, text)

    private fun showWeather(
        weather: WeatherUiState,
        onIntent: (AddWidgetIntent) -> Unit = {},
        openAddress: (String) -> Unit = {},
    ) = composeRule.setContent {
        val browser = object : UriHandler {
            override fun openUri(uri: String) = openAddress(uri)
        }
        CompositionLocalProvider(LocalUriHandler provides browser) {
            AddWidgetPicture(emptyCity.copy(weather = weather), darkTheme = false, onIntent = onIntent)
        }
    }
}
