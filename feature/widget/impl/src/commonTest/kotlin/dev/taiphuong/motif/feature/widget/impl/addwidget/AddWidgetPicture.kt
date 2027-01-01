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
import dev.taiphuong.motif.core.testing.fixture.sampleClock
import dev.taiphuong.motif.core.testing.fixture.sampleWidgets
import dev.taiphuong.motif.core.testing.fixture.strawberryClock
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import kotlinx.datetime.LocalDate

private val pastDay = LocalDate(2026, 5, 14)

internal val emptyForm = AddWidgetUiState(
    today = pastDay,
    recipe = sampleWidgets.first { it.blocks?.widget == WidgetKind.COUNTDOWN },
    text = "days until Japan",
)
internal val filledForm = emptyForm.copy(day = LocalDate(2026, 6, 20))
internal val openCalendar = filledForm.copy(isCalendarOpen = true)
internal val stepsByHand =
    AddWidgetUiState(today = pastDay, recipe = strawberryClock, step = AddWidgetStep.BY_HAND)

@Composable
internal fun AddWidgetPicture(state: AddWidgetUiState, darkTheme: Boolean) {
    MotifTheme(darkTheme = darkTheme) {
        Surface(Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.surfaceContainerLow) {
            CompositionLocalProvider(LocalClock provides sampleClock) {
                AddWidgetContent(state, remember { SnackbarHostState() }, onIntent = {})
            }
        }
    }
}
