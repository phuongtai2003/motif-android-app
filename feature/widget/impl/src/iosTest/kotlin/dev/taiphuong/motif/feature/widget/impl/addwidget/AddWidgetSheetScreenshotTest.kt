package dev.taiphuong.motif.feature.widget.impl.addwidget

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import dev.taiphuong.motif.feature.widget.impl.iosPicture
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class AddWidgetSheetScreenshotTest {
    @Test
    fun emptyFormLight() = capture("emptyFormLight", emptyForm)

    @Test
    fun filledFormLight() = capture("filledFormLight", filledForm)

    @Test
    fun filledFormDark() = capture("filledFormDark", filledForm, darkTheme = true)

    @Test
    fun filledFormLargeFont() = capture("filledFormLargeFont", filledForm, fontScale = 2f)

    @Test
    fun byHandLight() = capture("byHandLight", stepsByHand)

    @Test
    fun byHandDark() = capture("byHandDark", stepsByHand, darkTheme = true)

    @Test
    fun byHandLargeFont() = capture("byHandLargeFont", stepsByHand, fontScale = 2f)

    @Test
    fun calendarLight() = capture("calendarLight", openCalendar)

    @Test
    fun calendarDark() = capture("calendarDark", openCalendar, darkTheme = true)

    @Test
    fun calendarLargeFont() = capture("calendarLargeFont", openCalendar, fontScale = 2f)

    @Test
    fun weatherEmptyLight() = capture("weatherEmptyLight", emptyCity)

    @Test
    fun weatherPlacesLight() = capture("weatherPlacesLight", fiveSpringfields)

    @Test
    fun weatherChosenLight() = capture("weatherChosenLight", chosenCity)

    @Test
    fun weatherChosenDark() = capture("weatherChosenDark", chosenCity, darkTheme = true)

    @Test
    fun weatherNoConnectionLight() = capture("weatherNoConnectionLight", noConnection)

    @Test
    fun weatherNoneFoundLight() = capture("weatherNoneFoundLight", noCityFound)

    @Test
    fun weatherPlacesLargeFont() = capture("weatherPlacesLargeFont", fiveSpringfields, fontScale = 2f)

    @Test
    fun weatherChosenLargeFont() = capture("weatherChosenLargeFont", chosenCity, fontScale = 2f)

    @Test
    fun weatherByHandLight() = capture("weatherByHandLight", weatherByHand)

    private fun capture(name: String, state: AddWidgetUiState, darkTheme: Boolean = false, fontScale: Float = 1f) =
        iosPicture("${this::class.qualifiedName}.$name", widthDp = 412, heightDp = 915, density = 2f, fontScale) {
            if (state.isCalendarOpen) Box(Modifier.fillMaxSize())
            AddWidgetPicture(state, darkTheme)
        }
}
