package dev.taiphuong.motif.core.render.widget

import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.v2.runSkikoComposeUiTest
import androidx.compose.ui.unit.Density
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class WidgetViewTest {
    @Test
    fun `no text leaves a widget and no value is cut in any font and size with the loudest looks`() =
        runSkikoComposeUiTest(Size(800f, 800f), Density(2f)) {
            var widget by mutableStateOf(loudWidgets.first())
            setContent { key(widget) { widget.Draw() } }

            val problems = loudWidgets.flatMap { next ->
                widget = next
                waitForIdle()
                val texts = onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true)
                    .fetchSemanticsNodes()
                next.problemsOf(texts, density = 2f)
            }

            assertEquals(emptyList(), problems)
        }
}
