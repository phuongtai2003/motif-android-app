package dev.taiphuong.motif.feature.widget.impl.addwidget

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runSkikoComposeUiTest
import androidx.compose.ui.unit.Density
import dev.taiphuong.motif.core.testing.fixture.sampleWidgets
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import kotlin.test.Test
import kotlinx.datetime.LocalDate

@OptIn(ExperimentalTestApi::class)
class AddWidgetSheetIosTest {
    private val sampleToday = LocalDate(2027, 5, 14)
    private val redGate = sampleWidgets.first { it.blocks?.widget == WidgetKind.COUNTDOWN }

    @Test
    fun `step three on iOS names the design and wraps a long title`() =
        runSkikoComposeUiTest(Size(824f, 1830f), Density(2f, 1f)) {
            setContent {
                AddWidgetPicture(
                    state = AddWidgetUiState(
                        today = sampleToday,
                        recipe = redGate,
                        step = AddWidgetStep.BY_HAND,
                    ),
                    darkTheme = false,
                )
            }
            waitForIdle()

            onNodeWithText("Pick a size, tap “Add Widget” and choose “Red Gate”").assertIsDisplayed()
        }

    @Test
    fun `a long design title fits inside the steps sheet on iOS`() =
        runSkikoComposeUiTest(Size(824f, 1830f), Density(2f, 1f)) {
            val longTitle = "Autumn Afternoon Countdown Across Every Mountain Trail In Kyoto"
            setContent {
                AddWidgetPicture(
                    state = AddWidgetUiState(
                        today = sampleToday,
                        recipe = redGate.copy(title = longTitle),
                        step = AddWidgetStep.BY_HAND,
                    ),
                    darkTheme = false,
                )
            }
            waitForIdle()

            onNodeWithText("Pick a size, tap “Add Widget” and choose “$longTitle”").assertIsDisplayed()
        }
}
