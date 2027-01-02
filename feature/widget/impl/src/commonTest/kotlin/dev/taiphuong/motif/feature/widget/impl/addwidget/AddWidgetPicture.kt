package dev.taiphuong.motif.feature.widget.impl.addwidget

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.render.widget.LocalClock
import dev.taiphuong.motif.core.testing.fixture.copenhagen
import dev.taiphuong.motif.core.testing.fixture.forecastLoadedAt
import dev.taiphuong.motif.core.testing.fixture.sampleClock
import dev.taiphuong.motif.core.testing.fixture.sampleWidgets
import dev.taiphuong.motif.core.testing.fixture.strawberryClock
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.widget.model.City
import dev.taiphuong.motif.domain.widget.rule.weatherAt
import kotlin.time.Instant
import kotlinx.datetime.LocalDate

private val pastDay = LocalDate(2026, 5, 14)
private val forecastOfPastDay = forecastLoadedAt(Instant.parse("2026-05-14T07:10:00Z"))

internal val emptyForm = AddWidgetUiState(
    today = pastDay,
    recipe = sampleWidgets.first { it.blocks?.widget == WidgetKind.COUNTDOWN },
    text = "days until Japan",
)
internal val filledForm = emptyForm.copy(day = LocalDate(2026, 6, 20))
internal val openCalendar = filledForm.copy(isCalendarOpen = true)
internal val stepsByHand =
    AddWidgetUiState(today = pastDay, recipe = strawberryClock, step = AddWidgetStep.BY_HAND)

internal val emptyCity = AddWidgetUiState(
    today = pastDay,
    recipe = sampleWidgets.first { it.blocks?.widget == WidgetKind.WEATHER },
    step = AddWidgetStep.CITY,
)
internal val fiveSpringfields = emptyCity.copy(
    weather = WeatherUiState(
        text = "Springfield",
        places = listOf("Missouri", "Massachusetts", "Illinois", "Oregon", "Ohio").map { region ->
            City("Springfield", region, "United States", 0.0, 0.0, "America/Chicago")
        },
    ),
)
internal val chosenCity = emptyCity.copy(
    weather = WeatherUiState(
        text = copenhagen.name,
        city = copenhagen,
        forecast = forecastOfPastDay,
        texts = weatherAt(
            now = forecastOfPastDay.loadedAt,
            forecast = forecastOfPastDay,
            city = copenhagen,
            isFahrenheit = false,
            usesTwelveHours = false,
        ),
    ),
)
internal val noConnection =
    emptyCity.copy(weather = WeatherUiState("Copenhagen", problem = CityProblem.NO_CONNECTION))
internal val noCityFound = emptyCity.copy(weather = WeatherUiState("Copnhagn", problem = CityProblem.NONE_FOUND))
internal val weatherByHand = chosenCity.copy(step = AddWidgetStep.BY_HAND)

@Composable
internal fun AddWidgetPicture(
    state: AddWidgetUiState,
    darkTheme: Boolean,
    onIntent: (AddWidgetIntent) -> Unit = {},
) {
    MotifTheme(darkTheme = darkTheme) {
        Surface(Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.surfaceContainerLow) {
            CompositionLocalProvider(LocalClock provides sampleClock) {
                AddWidgetContent(state, remember { SnackbarHostState() }, onIntent)
            }
        }
    }
}
