package dev.taiphuong.motif.feature.widget.impl.addwidget

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.domain.design.blocks.ARRANGED_TEMPLATE
import dev.taiphuong.motif.domain.design.blocks.BlockLook
import dev.taiphuong.motif.domain.design.blocks.defaultTokens
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.design.widget.readWidget
import dev.taiphuong.motif.domain.widget.model.City
import dev.taiphuong.motif.domain.widget.model.Forecast
import dev.taiphuong.motif.domain.widget.model.WeatherTexts
import kotlin.time.Instant
import kotlinx.datetime.LocalDate

private val previewRecipe = Recipe(
    template = ARRANGED_TEMPLATE,
    title = "Red Gate",
    slots = emptyMap(),
    tokens = defaultTokens + listOf("bg", "surface", "primary", "accent", "text").zip(
        listOf("#FFD8C2", "#FFF7F0", "#C2410C", "#E8587A", "#3A150A").map(TokenValue::Color),
    ),
    tags = listOf("playful", "warm"),
    blocks = checkNotNull(readWidget("art: ⛩️\nlabel: days until Japan", WidgetKind.COUNTDOWN)).copy(
        looks = mapOf(BlockLook.BIG_VALUE_COLORED.kind to BlockLook.BIG_VALUE_COLORED),
    ),
)

private val weatherRecipe = previewRecipe.copy(
    title = "Lagoon",
    blocks = readWidget("label: Copenhagen", WidgetKind.WEATHER),
)

private val previewState = AddWidgetUiState(
    recipe = previewRecipe,
    step = AddWidgetStep.COUNTDOWN,
    text = "days until Japan",
    day = LocalDate(2027, 6, 20),
    today = LocalDate(2027, 5, 14),
)

private val weatherPreviewState = AddWidgetUiState(
    recipe = weatherRecipe,
    step = AddWidgetStep.CITY,
    today = LocalDate(2027, 5, 14),
    weather = WeatherUiState(
        text = "Copenhagen",
        city = City("Copenhagen", "Capital Region", "Denmark", 55.68, 12.57, "Europe/Copenhagen"),
        forecast = Forecast(Instant.fromEpochSeconds(0), emptyList()),
        texts = WeatherTexts("4°", "▲ 5°  ▼ 1°", "🌧️", "09:00 · Open-Meteo.com", emptyList(), sentence = ""),
    ),
)

@Preview(widthDp = 412, heightDp = 915)
@Composable
internal fun AddWidgetPreview() = PreviewOf(previewState)

@Preview(widthDp = 412, heightDp = 915)
@Composable
internal fun AddWeatherWidgetPreview() = PreviewOf(weatherPreviewState)

@Composable
private fun PreviewOf(state: AddWidgetUiState) {
    MotifTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
            AddWidgetContent(
                state = state,
                snackbarHostState = remember { SnackbarHostState() },
                onIntent = {},
            )
        }
    }
}
