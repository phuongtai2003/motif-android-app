package dev.taiphuong.motif.domain.generation.remix

import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.generation.arrange.colorNames
import dev.taiphuong.motif.domain.generation.arrange.wholeLines
import dev.taiphuong.motif.domain.generation.engine.EngineReply
import dev.taiphuong.motif.domain.generation.engine.ReplyStats
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest

private const val COLORS = "#14061F #280F3D #FF3D9A #2E6BFF #FDF2FF"

private val designsOfTheTrial = mapOf(
    "neon" to tokensOf(COLORS, corners = 28, space = 20, border = 0, font = "sans"),
    "warm" to tokensOf("#FFF4EC #FFFFFF #C8452B #F2A541 #2B1712", corners = 10, space = 24, border = 1, font = "sans"),
    "mono" to tokensOf("#F4F4F4 #FFFFFF #1A1A1A #8A8A8A #111111", corners = 0, space = 16, border = 3, font = "mono"),
    "pastel" to tokensOf(
        "#DDF5E8 #FFFFFF #6DBB9A #FFC9A3 #21382E",
        corners = 32,
        space = 18,
        border = 0,
        font = "sans",
    ),
)

class RemixReplyTest {
    private val today = designsOfTheTrial.getValue("warm")

    @Test
    fun `each of the 72 older real replies changes only tokens that are not locked`() = runTest {
        assertEquals(72, olderReplies.size)

        olderReplies.forEach { real ->
            val changes = remixBothDesigns(real, lockedTokens = emptySet())
            assertTrue(changes.all { it is RemixResult.Remixed }, real.reply)
            remixBothDesigns(real, lockedTokens = setOf("bg", "font"))
            remixBothDesigns(real, lockedTokens = setOf("text", "primary", "radius", "space"))
        }
    }

    @Test
    fun `numbers outside their limits are moved into them and what can't be read is left out`() {
        val reply = "corners: 90\nspace: 8\nborder: thick\nfont: comic\ncolors: #112233 #445566\nshadow: 4"

        assertEquals(mapOf("radius" to TokenValue.Number(40), "space" to TokenValue.Number(12)), read(reply))
        assertEquals(emptyMap(), read("I can't do that."))
        assertEquals(emptyMap(), read("corners: -4\nborder: 99999999999\nbuttons: #12345"))
    }

    @Test
    fun `single colors are read by their names in any case`() {
        val reply = "Background: #0a0a15\npanels: #1A0A2B\nBUTTONS: #7C4DFF\nsecond color: #4A1E8A\ntext: #E0E0E0"

        val colors = read(reply)

        assertEquals(colorNames, colors.keys.toList())
        assertEquals(TokenValue.Color("#0A0A15"), colors["bg"])
        assertEquals(mapOf("accent" to TokenValue.Color("#4A1E8A")), read("second_color: #4A1E8A"))
    }

    @Test
    fun `five colors are read in their order and the first line of a name counts`() {
        val colors = read("colors: $COLORS\nfont: Serif\n\nfont: mono")

        assertEquals(designsOfTheTrial.getValue("neon").filterKeys { it in colorNames }, colors - "font")
        assertEquals(TokenValue.Option("serif"), colors["font"])
    }

    @Test
    fun `a color with seven digits counts with its first six`() {
        val colors = read("colors: #F9FBFFF #E0E5FF #4A6A9F #D06B5A #2C3A5A")

        assertEquals(colorNames, colors.keys.toList())
        assertEquals(TokenValue.Color("#F9FBFF"), colors["bg"])
        assertEquals(TokenValue.Color("#E0E5FF"), colors["surface"])
    }

    @Test
    fun `a reply at its limit loses its half last line`() {
        val stats = ReplyStats(outputTokens = 100, tokensPerSecond = 20.0, firstTokenMillis = 1)
        val reply = EngineReply.Text("corners: 4\nspace: 3", stats).wholeLines(100)

        assertEquals(mapOf("radius" to TokenValue.Number(4)), read(reply))
    }

    @Test
    fun `a wish that names only a shape or a font ignores the colors`() {
        val reply = "corners: 30\ncolors: $COLORS"

        listOf(
            "rounder corners",
            "a Serif font",
            "more space",
            "much rounder corners, and a thin border",
        ).forEach { wish ->
            assertEquals(setOf("radius"), readRemixReply(reply, wish, today).keys, wish)
        }
        listOf("rounder corners and dark", "like the sea", "bolder", "space").forEach { wish ->
            assertEquals(colorNames.toSet() + "radius", readRemixReply(reply, wish, today).keys, wish)
        }
    }

    @Test
    fun `the four real replies with a monospace font change the font`() {
        val fonts = olderReplies.filter { it.wish == "like an old computer" }
            .map { readRemixReply(it.reply, it.wish, designsOfTheTrial.getValue(it.design))["font"] }

        assertEquals(List(4) { TokenValue.Option("mono") }, fonts)
    }

    @Test
    fun `a font is known by its start`() {
        assertEquals(mapOf("font" to TokenValue.Option("sans")), read("font: Sans-serif"))
    }

    @Test
    fun `a wish that is not only about a shape keeps its colors`() {
        val wishes = listOf(
            "like outer space",
            "pastel with round corners",
            "navy and gold with a serif font",
            "like an old love letter",
        )

        assertEquals(
            emptyList(),
            wishes.filterNot { readRemixReply("colors: $COLORS", it, today).keys.containsAll(colorNames) },
        )
    }

    @Test
    fun `a tighter design never gets more space than before`() = runTest {
        val spaces = listOf(8, 10).map { before ->
            val tokens = newDesigns.getValue("mint") + ("space" to TokenValue.Number(before))
            val result = remix(recipeWithBlocks.copy(tokens = tokens), "tighter", "space: 8")
            val after = (result as? RemixResult.Remixed)?.design?.recipe?.tokens ?: tokens
            before to (after.getValue("space") as TokenValue.Number).value
        }

        assertEquals(emptyList(), spaces.filter { (before, after) -> after > before })
    }

    private fun read(reply: String): Map<String, TokenValue> = readRemixReply(reply, "like the sea", today)

    private suspend fun TestScope.remixBothDesigns(
        real: RealRemixReply,
        lockedTokens: Set<String>,
    ): List<RemixResult> = listOf(recipeWithBlocks, recipeOfTemplate).map { design ->
        val recipe = design.copy(tokens = designsOfTheTrial.getValue(real.design))
        val result = remix(recipe, real.wish, real.reply, lockedTokens)
        if (result is RemixResult.Remixed) {
            val remixed = result.design.recipe
            assertEquals(recipe, remixed.copy(tokens = recipe.tokens, tags = recipe.tags), real.reply)
            lockedTokens.forEach { assertEquals(recipe.tokens[it], remixed.tokens[it], "$it in ${real.reply}") }
        } else {
            assertIs<RemixResult.NothingChanged>(result, real.reply)
        }
        result
    }
}
