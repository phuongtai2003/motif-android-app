package dev.taiphuong.motif.core.render.blocks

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
class ArrangedDesignTest {
    @Test
    fun `no text of a sample is higher than its frame in any font and at any size`() =
        runSkikoComposeUiTest(Size(2600f, 1720f), Density(2f)) {
            var sample by mutableStateOf(placedSamples.first())
            setContent { key(sample) { DrawAndPlace(sample) } }

            val offenders = placedSamples.flatMap { next ->
                sample = next
                waitForIdle()
                val texts = onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true)
                    .fetchSemanticsNodes()
                next.textsOutsideTheirFrame(texts, density = 2f)
            }

            assertEquals(emptyList(), offenders)
        }
}
