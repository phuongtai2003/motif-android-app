package dev.taiphuong.motif.feature.widget.impl.addwidget

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.taiphuong.motif.core.designsystem.MotifIcons
import dev.taiphuong.motif.core.designsystem.component.showMessage
import dev.taiphuong.motif.core.designsystem.withPhoneDigits
import dev.taiphuong.motif.core.navigation.CollectEffects
import dev.taiphuong.motif.core.render.widget.HomeWidgetPage
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.widget.EXAMPLE_DAYS_LEFT
import dev.taiphuong.motif.domain.design.widget.weekday
import dev.taiphuong.motif.domain.widget.model.WeatherTexts
import dev.taiphuong.motif.feature.widget.impl.Res
import dev.taiphuong.motif.feature.widget.impl.component.ByHandSteps
import dev.taiphuong.motif.feature.widget.impl.component.WideWidgetCard
import dev.taiphuong.motif.feature.widget.impl.component.WidgetSheet
import dev.taiphuong.motif.feature.widget.impl.component.byHandTexts
import dev.taiphuong.motif.feature.widget.impl.component.sheetPadding
import dev.taiphuong.motif.feature.widget.impl.widget_add
import dev.taiphuong.motif.feature.widget.impl.widget_add_to_home_screen
import dev.taiphuong.motif.feature.widget.impl.widget_cancel
import dev.taiphuong.motif.feature.widget.impl.widget_could_not_make
import dev.taiphuong.motif.feature.widget.impl.widget_day
import dev.taiphuong.motif.feature.widget.impl.widget_formatted_day
import dev.taiphuong.motif.feature.widget.impl.widget_ok
import dev.taiphuong.motif.feature.widget.impl.widget_pick_a_day
import dev.taiphuong.motif.feature.widget.impl.widget_text
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateRange
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private const val MILLIS_PER_DAY = 86_400_000L
private val DayRowShape = RoundedCornerShape(16.dp)

@Composable
internal fun AddWidgetScreen(viewModel: AddWidgetViewModel, onDismiss: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val failureText = stringResource(Res.string.widget_could_not_make)
    val scope = rememberCoroutineScope()
    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            AddWidgetEffect.Dismiss -> onDismiss()
            AddWidgetEffect.ShowFailure -> scope.showMessage(snackbarHostState, failureText)
        }
    }
    AddWidgetContent(state, snackbarHostState, viewModel::onIntent)
}

@Composable
internal fun AddWidgetContent(
    state: AddWidgetUiState,
    snackbarHostState: SnackbarHostState,
    onIntent: (AddWidgetIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val previewRecipe = state.previewRecipe ?: return
    WidgetSheet(snackbarHostState, modifier) {
        Column(Modifier.sheetPadding(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            when (state.step) {
                AddWidgetStep.COUNTDOWN -> CountdownForm(state, previewRecipe, onIntent)

                AddWidgetStep.CITY -> WeatherForm(state, previewRecipe, snackbarHostState, onIntent)

                AddWidgetStep.BY_HAND -> ByHandSteps(byHandTexts(previewRecipe.title)) {
                    WidgetPreviewCard(previewRecipe, state.today, state.previewDaysLeft, state.weather.texts)
                }
            }
        }
    }
    if (state.isCalendarOpen) {
        CountdownCalendarDialog(
            selectableDays = state.selectableDays,
            selectedDay = state.day,
            onConfirm = { onIntent(AddWidgetIntent.SetDay(it)) },
            onDismiss = { onIntent(AddWidgetIntent.DismissCalendar) },
        )
    }
}

@Composable
private fun CountdownForm(state: AddWidgetUiState, previewRecipe: Recipe, onIntent: (AddWidgetIntent) -> Unit) {
    SheetTitle()
    WidgetPreviewCard(previewRecipe, state.today, state.previewDaysLeft)
    OutlinedTextField(
        value = state.text,
        onValueChange = { onIntent(AddWidgetIntent.SetText(it)) },
        modifier = Modifier.fillMaxWidth(),
        label = { Text(stringResource(Res.string.widget_text)) },
        singleLine = true,
    )
    DayRow(day = state.day, onClick = { onIntent(AddWidgetIntent.OpenCalendar) })
    AddButton(isEnabled = state.canAdd, onClick = { onIntent(AddWidgetIntent.Add) })
}

@Composable
internal fun SheetTitle() = Text(
    text = stringResource(Res.string.widget_add_to_home_screen),
    style = MaterialTheme.typography.titleLarge,
    modifier = Modifier.semantics { heading() },
)

@Composable
internal fun AddButton(isEnabled: Boolean, onClick: () -> Unit) = Button(
    onClick = onClick,
    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
    enabled = isEnabled,
) {
    Text(stringResource(Res.string.widget_add))
}

@Composable
internal fun WidgetPreviewCard(
    recipe: Recipe,
    today: LocalDate,
    daysLeft: Int = EXAMPLE_DAYS_LEFT,
    weather: WeatherTexts? = null,
) = WideWidgetCard { area, modifier ->
    HomeWidgetPage(
        recipe = recipe,
        area = area,
        day = today,
        liveTexts = null,
        modifier = modifier,
        daysLeft = daysLeft,
        weather = weather,
    )
}

@Composable
private fun DayRow(day: LocalDate?, onClick: () -> Unit) {
    val label = if (day == null) {
        stringResource(Res.string.widget_pick_a_day)
    } else {
        val monthName = day.month.name.lowercase().replaceFirstChar(Char::uppercase)
        stringResource(
            Res.string.widget_formatted_day,
            day.weekday,
            day.day.withPhoneDigits(),
            monthName,
            day.year.withPhoneDigits(),
        )
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(DayRowShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 64.dp)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Icon(painterResource(MotifIcons.TypeDatePicker), contentDescription = null)
        Column(Modifier.weight(1f)) {
            Text(
                text = stringResource(Res.string.widget_day),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(text = label, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CountdownCalendarDialog(
    selectableDays: LocalDateRange,
    selectedDay: LocalDate?,
    onConfirm: (LocalDate) -> Unit,
    onDismiss: () -> Unit,
) {
    val years = selectableDays.start.year..selectableDays.endInclusive.year
    val selectableDates = remember(selectableDays) {
        object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                localDateFromUtcMillis(utcTimeMillis) in selectableDays

            override fun isSelectableYear(year: Int): Boolean = year in years
        }
    }
    val pickerState = rememberDatePickerState(
        initialSelectedDateMillis = selectedDay?.toUtcMillis(),
        initialDisplayedMonthMillis = (selectedDay ?: selectableDays.start).toUtcMillis(),
        yearRange = years,
        selectableDates = selectableDates,
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    val millis = pickerState.selectedDateMillis ?: return@TextButton
                    onConfirm(localDateFromUtcMillis(millis))
                },
                enabled = pickerState.selectedDateMillis != null,
            ) {
                Text(stringResource(Res.string.widget_ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(Res.string.widget_cancel))
            }
        },
    ) {
        DatePicker(state = pickerState, showModeToggle = false)
    }
}

private fun LocalDate.toUtcMillis(): Long = toEpochDays() * MILLIS_PER_DAY

private fun localDateFromUtcMillis(utcMillis: Long): LocalDate =
    LocalDate.fromEpochDays((utcMillis / MILLIS_PER_DAY).toInt())
