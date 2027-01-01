package dev.taiphuong.motif.domain.generation.arrange

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.testing.fixture.sampleReadyMade
import dev.taiphuong.motif.core.testing.fixture.variedPresets
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.generation.engine.RequestedBy
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class WidgetPromptTest {
    private val palettes = variedPresets.tones.flatMap { it.palettes }

    @Test
    fun `each kind asks only for its own lines and uses two examples of that kind`() {
        val expectedLines = mapOf(
            WidgetKind.CLOCK to listOf("art: ", "label: "),
            WidgetKind.DATE to listOf("art: "),
            WidgetKind.MONTH to listOf("art: ", "label: "),
            WidgetKind.WEATHER to listOf("label: "),
            WidgetKind.COUNTDOWN to listOf("art: ", "label: "),
            WidgetKind.PROGRESS to listOf("art: "),
            WidgetKind.QUOTE to listOf("art: ", "label: ", "title: "),
        )
        val allLinePrefixes = listOf("art: ", "label: ", "title: ")

        WidgetKind.entries.forEach { kind ->
            val request =
                ArrangeRequest(ComponentType.WIDGET, "my widget", asksForColors = false, RequestedBy.USER, kind)
            val examples = pickExamples(request, emptyList(), sampleReadyMade, palettes, Random(7))
            val prompt = buildWidgetPrompt(request, kind, examples)
            val instructions = prompt.substringBefore("Write only these lines")

            assertEquals(List(2) { kind }, examples.map { it.design.blocks.widget }, kind.name)
            assertEquals(2, examples.distinctBy { it.design.theme }.size, kind.name)
            assertContains(instructions, "name: a short name")
            val wanted = expectedLines.getValue(kind)
            wanted.forEach { prefix ->
                assertTrue(instructions.lines().any { it.startsWith(prefix) }, "$kind: $prefix")
            }
            (allLinePrefixes - wanted.toSet()).forEach { prefix ->
                assertFalse(instructions.lines().any { it.startsWith(prefix) }, "$kind: $prefix")
            }
        }
    }

    @Test
    fun `a widget asks for colors only when asksForColors is true`() {
        val request = ArrangeRequest(
            ComponentType.WIDGET,
            "a clock widget in pastel pink",
            asksForColors = true,
            RequestedBy.USER,
            WidgetKind.CLOCK,
        )
        val examples = pickExamples(request, emptyList(), sampleReadyMade, palettes, Random(7))

        val withColors = buildWidgetPrompt(request, WidgetKind.CLOCK, examples)
        val withoutColors = buildWidgetPrompt(request.copy(asksForColors = false), WidgetKind.CLOCK, examples)

        assertContains(withColors, "colors: five colors #RRGGBB")
        assertEquals(3, withColors.lines().count { it.startsWith("colors: ") })
        assertFalse("colors:" in withoutColors)
    }
}
