package dev.taiphuong.motif.feature.widget.impl.addwidget

import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w412dp-h915dp-xhdpi")
class AddWidgetSheetScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun emptyFormLight() = capture(emptyForm, darkTheme = false)

    @Test
    fun filledFormLight() = capture(filledForm, darkTheme = false)

    @Test
    fun filledFormDark() = capture(filledForm, darkTheme = true)

    @Test
    @Config(fontScale = 2f)
    fun filledFormLargeFont() = capture(filledForm, darkTheme = false)

    @Test
    fun byHandLight() = capture(stepsByHand, darkTheme = false)

    @Test
    fun byHandDark() = capture(stepsByHand, darkTheme = true)

    @Test
    @Config(fontScale = 2f)
    fun byHandLargeFont() = capture(stepsByHand, darkTheme = false)

    @Test
    fun calendarLight() = captureCalendar(darkTheme = false)

    @Test
    fun calendarDark() = captureCalendar(darkTheme = true)

    @Test
    @Config(fontScale = 2f)
    fun calendarLargeFont() = captureCalendar(darkTheme = false)

    @Test
    fun weatherEmptyLight() = capture(emptyCity, darkTheme = false)

    @Test
    fun weatherPlacesLight() = capture(fiveSpringfields, darkTheme = false)

    @Test
    fun weatherChosenLight() = capture(chosenCity, darkTheme = false)

    @Test
    fun weatherChosenDark() = capture(chosenCity, darkTheme = true)

    @Test
    fun weatherNoConnectionLight() = capture(noConnection, darkTheme = false)

    @Test
    fun weatherNoneFoundLight() = capture(noCityFound, darkTheme = false)

    @Test
    @Config(fontScale = 2f)
    fun weatherPlacesLargeFont() = capture(fiveSpringfields, darkTheme = false)

    @Test
    @Config(fontScale = 2f)
    fun weatherChosenLargeFont() = capture(chosenCity, darkTheme = false)

    @Test
    fun weatherByHandLight() = capture(weatherByHand, darkTheme = false)

    private fun capture(state: AddWidgetUiState, darkTheme: Boolean) {
        composeRule.setContent { AddWidgetPicture(state, darkTheme) }
        composeRule.onRoot().captureRoboImage()
    }

    private fun captureCalendar(darkTheme: Boolean) {
        composeRule.setContent { AddWidgetPicture(openCalendar, darkTheme) }
        composeRule.onNode(isDialog()).captureRoboImage()
    }
}
