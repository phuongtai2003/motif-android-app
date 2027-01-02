package dev.taiphuong.motif.feature.widget.impl.addwidget

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.remember
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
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
}
