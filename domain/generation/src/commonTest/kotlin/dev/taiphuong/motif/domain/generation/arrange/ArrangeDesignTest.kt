package dev.taiphuong.motif.domain.generation.arrange

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.testing.fake.FakeModelEngine
import dev.taiphuong.motif.core.testing.fake.FakeModelRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.fixture.sampleReadyMade
import dev.taiphuong.motif.core.testing.fixture.variedPresets
import dev.taiphuong.motif.domain.design.blocks.toLines
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.generation.engine.EngineReply
import dev.taiphuong.motif.domain.generation.engine.FailureReason
import dev.taiphuong.motif.domain.generation.engine.ModelSession
import dev.taiphuong.motif.domain.generation.engine.ReplyStats
import dev.taiphuong.motif.domain.generation.engine.RequestedBy
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest

private const val GOOD_SCREEN = "name: Low Tide\ntitle: Low at noon\nring: 40 | of the way\nbutton: Remind me"
private const val GOOD_BUTTON = "name: Tide Bell\nbutton: Ring at low tide"
private const val COLORS = "#000001 #000002 #000003 #000004 #000005"

class ArrangeDesignTest {
    private val engine = FakeModelEngine()

    @Test
    fun `a screen asks for its parts first and then for its blocks with these parts`() = runTest {
        queueReplies("Look: ring. Touch: none", GOOD_SCREEN)

        val result = assertIs<ArrangeResult.Arranged>(arrange(ComponentType.SCREEN))

        assertEquals("Low Tide", result.name)
        assertEquals(GOOD_SCREEN.lines().drop(1), result.blocks.toLines())
        assertEquals(buildPartsPrompt("the tide"), engine.prompts.first())
        assertContains(engine.prompts.last(), "with the blocks, ring among them")
        assertEquals(listOf(40, 220), engine.tokenLimits)
        assertNull(engine.seeds.first())
        assertNotNull(engine.seeds.last())
    }

    @Test
    fun `a component asks once`() = runTest {
        queueReplies(GOOD_BUTTON)

        val result = assertIs<ArrangeResult.Arranged>(arrange(ComponentType.BUTTON))

        assertEquals(listOf("button: Ring at low tide"), result.blocks.toLines())
        assertEquals(listOf(110), engine.tokenLimits)
    }

    @Test
    fun `after a reply that can't be used the same prompt is asked once more with another seed`() = runTest {
        queueReplies("Look: ring", "I can't design that.", GOOD_SCREEN)

        assertIs<ArrangeResult.Arranged>(arrange(ComponentType.SCREEN))

        assertEquals(3, engine.prompts.size)
        assertEquals(engine.prompts[1], engine.prompts[2])
        assertNotEquals(engine.seeds[1], engine.seeds[2])
    }

    @Test
    fun `two replies that can't be used are a failure without a third request`() = runTest {
        queueReplies("nope", "nope", GOOD_BUTTON)

        assertEquals(ArrangeResult.Failed(FailureReason.INVALID_OUTPUT), arrange(ComponentType.BUTTON))
        assertEquals(2, engine.prompts.size)
    }

    @Test
    fun `a model that fails is not asked again`() = runTest {
        val failure = EngineReply.Failed(FailureReason.OUT_OF_MEMORY, "no memory")

        engine.queueReplies(failure)
        assertEquals(ArrangeResult.Failed(FailureReason.OUT_OF_MEMORY), arrange(ComponentType.SCREEN))
        engine.queueReplies(EngineReply.Text("Look: ring", stats = null), failure)
        assertEquals(ArrangeResult.Failed(FailureReason.OUT_OF_MEMORY), arrange(ComponentType.SCREEN))

        assertEquals(3, engine.prompts.size)
    }

    @Test
    fun `a reply that reached its limit loses the line that may be half`() = runTest {
        val stats = ReplyStats(outputTokens = 110, tokensPerSecond = 20.0, firstTokenMillis = 1)
        engine.queueReplies(EngineReply.Text("$GOOD_BUTTON\nlink: Not n", stats))

        val result = assertIs<ArrangeResult.Arranged>(arrange(ComponentType.BUTTON))

        assertEquals(listOf("button: Ring at low tide"), result.blocks.toLines())
    }

    @Test
    fun `with colors each example shows a palette of the presets and the colors of the reply are read`() = runTest {
        queueReplies("name: Tide Bell\ncolors: $COLORS\nbutton: Ring")

        val result = assertIs<ArrangeResult.Arranged>(arrange(ComponentType.BUTTON, asksForColors = true))

        val palettes = variedPresets.tones.flatMap { it.palettes }
            .map { palette -> colorNames.joinToString(" ") { palette.colors.getValue(it).hex } }
        val shownColors = engine.prompts.single().lines()
            .filter { it.startsWith("colors: ") }.map { it.removePrefix("colors: ") }
        assertEquals(2, shownColors.size)
        assertEquals(emptyList(), shownColors - palettes.toSet())
        assertEquals(TokenValue.Color("#000005"), result.colors["text"])
    }

    @Test
    fun `without colors no color is asked or shown`() = runTest {
        queueReplies(GOOD_BUTTON)

        arrange(ComponentType.BUTTON)

        assertFalse("colors" in engine.prompts.single())
    }

    @Test
    fun `an unusable widget caption asks once more and a second unusable one fails`() = runTest {
        val bad = "name: Tea Time\nart: 🫖\nlabel: Always five"
        val good = "name: Tea Time\nart: 🫖\nlabel: Quiet brew"

        queueReplies(bad, good)
        val retried = assertIs<ArrangeResult.Arranged>(arrange(ComponentType.WIDGET, widget = WidgetKind.CLOCK))
        assertEquals("Tea Time", retried.name)
        assertEquals(listOf(110, 110), engine.tokenLimits)

        queueReplies(bad, bad)
        val failed = arrange(ComponentType.WIDGET, widget = WidgetKind.CLOCK)
        assertEquals(ArrangeResult.Failed(FailureReason.INVALID_OUTPUT), failed)
        assertEquals(4, engine.prompts.size)
    }

    @Test
    fun `a quote widget gets 220 tokens`() = runTest {
        queueReplies(
            "name: Ocean Whispers\nart: 🌊\nlabel: Daily Tide\n" +
                "title: Endless blue invites deep reflection.\n" +
                "title: Waves speak secrets only the water hears.\n" +
                "title: Salt air cleanses every weary thought.",
        )

        assertIs<ArrangeResult.Arranged>(arrange(ComponentType.WIDGET, widget = WidgetKind.QUOTE))
        assertEquals(listOf(220), engine.tokenLimits)
    }

    private fun queueReplies(vararg replies: String) =
        replies.forEach { engine.queueReplies(EngineReply.Text(it, stats = null)) }

    private suspend fun TestScope.arrange(
        type: ComponentType,
        asksForColors: Boolean = false,
        widget: WidgetKind? = null,
    ): ArrangeResult {
        val session = ModelSession(engine, FakeModelRepository(), backgroundScope)
        val arrangeDesign = ArrangeDesign(session, FakeTemplateRepository(presets = variedPresets))
        val request = ArrangeRequest(type, "the tide", asksForColors, RequestedBy.USER, widget)
        return arrangeDesign(request, sampleReadyMade, Random(7))
    }
}
