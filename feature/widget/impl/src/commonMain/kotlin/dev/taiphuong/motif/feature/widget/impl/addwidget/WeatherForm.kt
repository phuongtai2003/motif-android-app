package dev.taiphuong.motif.feature.widget.impl.addwidget

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.widget.model.City
import dev.taiphuong.motif.feature.widget.impl.Res
import dev.taiphuong.motif.feature.widget.impl.widget_city
import dev.taiphuong.motif.feature.widget.impl.widget_city_note
import dev.taiphuong.motif.feature.widget.impl.widget_loading
import dev.taiphuong.motif.feature.widget.impl.widget_no_city_found
import dev.taiphuong.motif.feature.widget.impl.widget_no_connection
import dev.taiphuong.motif.feature.widget.impl.widget_try_again
import org.jetbrains.compose.resources.stringResource

private val PlacesShape = RoundedCornerShape(16.dp)

@Composable
internal fun WeatherForm(
    state: AddWidgetUiState,
    previewRecipe: Recipe,
    snackbarHostState: SnackbarHostState,
    onIntent: (AddWidgetIntent) -> Unit,
) {
    val weather = state.weather
    val focusManager = LocalFocusManager.current
    SheetTitle()
    CityField(
        weather = weather,
        onTextChange = { onIntent(AddWidgetIntent.SetCityText(it)) },
        onSearchKey = focusManager::clearFocus,
    )
    if (weather.problem == CityProblem.NO_CONNECTION) {
        TextButton(onClick = { onIntent(AddWidgetIntent.TryAgain) }, modifier = Modifier.heightIn(min = 48.dp)) {
            Text(stringResource(Res.string.widget_try_again))
        }
    }
    if (weather.places.isNotEmpty()) {
        Places(
            places = weather.places,
            onPick = { city ->
                focusManager.clearFocus()
                onIntent(AddWidgetIntent.PickCity(city))
            },
        )
    }
    if (weather.texts != null) WidgetPreviewCard(previewRecipe, state.today, weather = weather.texts)
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        AddButton(isEnabled = state.canAdd, onClick = { onIntent(AddWidgetIntent.Add) })
        WeatherCredit(snackbarHostState)
    }
}

@Composable
private fun CityField(weather: WeatherUiState, onTextChange: (String) -> Unit, onSearchKey: () -> Unit) {
    val problem = weather.problem?.let { problemText(it) }
    OutlinedTextField(
        value = weather.text,
        onValueChange = onTextChange,
        modifier = Modifier.fillMaxWidth().semantics { if (problem != null) error(problem) },
        label = { Text(stringResource(Res.string.widget_city)) },
        trailingIcon = if (weather.isLoading) loadingCircle else null,
        supportingText = {
            Text(
                text = problem ?: stringResource(Res.string.widget_city_note),
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
        },
        isError = problem != null,
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Words,
            autoCorrectEnabled = false,
            imeAction = ImeAction.Search,
        ),
        keyboardActions = KeyboardActions(onSearch = { onSearchKey() }),
        singleLine = true,
    )
}

private val loadingCircle: @Composable () -> Unit = {
    val description = stringResource(Res.string.widget_loading)
    CircularProgressIndicator(
        modifier = Modifier.size(20.dp).semantics { contentDescription = description },
        strokeWidth = 2.dp,
    )
}

@Composable
private fun problemText(problem: CityProblem): String = stringResource(
    when (problem) {
        CityProblem.NONE_FOUND -> Res.string.widget_no_city_found
        CityProblem.NO_CONNECTION -> Res.string.widget_no_connection
    },
)

@Composable
private fun Places(places: List<City>, onPick: (City) -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(PlacesShape).background(MaterialTheme.colorScheme.surfaceContainerHighest),
    ) {
        places.forEach { city -> PlaceRow(city, onClick = { onPick(city) }) }
    }
}

@Composable
private fun PlaceRow(city: City, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 56.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(city.name, style = MaterialTheme.typography.bodyLarge)
        Text(
            text = listOf(city.region, city.country).filter(String::isNotBlank).joinToString(),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
