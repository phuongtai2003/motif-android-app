package dev.taiphuong.motif.domain.generation.remix

import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fake.FakeModelEngine
import dev.taiphuong.motif.core.testing.fake.FakeModelRepository
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.repository.DesignVersion
import dev.taiphuong.motif.domain.design.repository.VersionKind
import dev.taiphuong.motif.domain.generation.engine.EngineReply
import dev.taiphuong.motif.domain.generation.engine.FailureReason
import dev.taiphuong.motif.domain.generation.engine.ModelSession
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

private const val WARM_COLORS = "#FFF4EC #FFFFFF #C8452B #F2A541 #2B1712"
private const val NEW_COLORS = "colors: #120F1A #241D33 #FF7A1A #7C4DFF #F3EEFF"

class RemixDesignTest {
    private val engine = FakeModelEngine()
    private val recipe = recipeWithBlocks.copy(
        tokens = tokensOf(WARM_COLORS, corners = 10, space = 24, border = 1, font = "sans"),
    )
    private val designs = FakeDesignRepository(listOf(Design(originalId, recipe)))

    @Test
    fun `a remix asks once with at most 100 tokens and is stored with its wish and without the old tone`() = runTest {
        reply("idea: night\ncorners: 4\n$NEW_COLORS")

        val result = assertIs<RemixResult.Remixed>(remix(" Like a\nnight "))

        val (original, version) = versions()
        assertEquals(VersionKind.First, original.kind)
        assertEquals(VersionKind.Remix("Like a\nnight"), version.kind)
        assertEquals(result.design, version.design)
        assertEquals(listOf("minimal"), version.design.recipe.tags)
        assertEquals(TokenValue.Number(4), version.design.recipe.tokens["radius"])
        assertEquals("#120F1A", version.design.recipe.tokens.hex("bg"))
        assertEquals(listOf(100), engine.tokenLimits)
        assertEquals(1, engine.seeds.filterNotNull().size)
    }

    @Test
    fun `without new colors the tone stays`() = runTest {
        reply("corners: 4\ncolors: $WARM_COLORS")

        val result = assertIs<RemixResult.Remixed>(remix("like the sea"))

        assertEquals(recipe.copy(tokens = recipe.tokens + ("radius" to TokenValue.Number(4))), result.design.recipe)
    }

    @Test
    fun `changes by hand are stored before the remix`() = runTest {
        val changed = recipe.copy(tokens = recipe.tokens + ("radius" to TokenValue.Number(33)))
        reply("font: serif")

        remix("calmer", changed, isChangedByHand = true)

        val versions = versions()
        assertEquals(
            listOf(VersionKind.First, VersionKind.ByHand, VersionKind.Remix("calmer")),
            versions.map {
                it.kind
            },
        )
        assertEquals(changed, versions[1].design.recipe)
        assertEquals(TokenValue.Number(33), versions[2].design.recipe.tokens["radius"])
    }

    @Test
    fun `a reply with the same values or without readable ones stores no version`() = runTest {
        reply("corners: 10\nspace: 24\nborder: 1\nfont: sans\ncolors: $WARM_COLORS", "I can't do that.")

        repeat(2) { assertEquals(RemixResult.NothingChanged, remix("calmer", isChangedByHand = true)) }

        assertEquals(1, versions().size)
        assertEquals(2, engine.prompts.size)
    }

    @Test
    fun `when everything is locked nothing is stored and the model gets no request`() = runTest {
        assertEquals(RemixResult.EverythingLocked, remix("calmer", lockedTokens = remixedTokens.toSet()))

        assertEquals(emptyList(), engine.events)
        assertEquals(1, versions().size)
    }

    @Test
    fun `an error of the model and a full disk store no version`() = runTest {
        engine.queueReplies(EngineReply.Failed(FailureReason.OUT_OF_MEMORY, "no memory"))
        assertEquals(
            RemixResult.Failed(FailureReason.OUT_OF_MEMORY),
            remix("calmer", isChangedByHand = true),
        )
        designs.failsWrites = true
        reply("corners: 4")
        assertEquals(RemixResult.NotStored, remix("calmer", isChangedByHand = true))

        assertEquals(1, versions().size)
    }

    @Test
    @OptIn(ExperimentalCoroutinesApi::class)
    fun `a cancel while the model works stores no version`() = runTest {
        engine.replyMillis = 5_000
        reply("corners: 4")
        val results = mutableListOf<RemixResult>()
        val job = launch { results += remix("calmer", isChangedByHand = true) }
        advanceTimeBy(1_000)
        runCurrent()
        assertEquals(1, engine.prompts.size)

        job.cancelAndJoin()

        assertTrue(job.isCancelled)
        assertEquals(emptyList(), results)
        assertEquals(1, versions().size)
    }

    @Test
    fun `the prompt tells the look of today and the meaning only for one of the six words`() = runTest {
        reply("corners: 4", "corners: 4")

        remix(" More Playful ")
        remix("x".repeat(120))

        val (playful, typed) = engine.prompts
        val look = "The look today: #FFF4EC background, #FFFFFF panels, #C8452B buttons, #F2A541 as second color, " +
            "#2B1712 text, sans font, corners 10 of 40, space 24 of 32, border 1 of 4.\n"
        assertContains(playful, "$look${RemixWish.MORE_PLAYFUL.meaning}\n\nReply with")
        assertContains(typed, "$look\nReply with")
        assertTrue(typed.startsWith("You are a designer. A UI design has to become: ${"x".repeat(100)}\nIts parts"))
        assertFalse("x".repeat(101) in typed)
        assertTrue(typed.endsWith("clearly ${"x".repeat(100)}:\n"))
    }

    private fun reply(vararg texts: String) =
        texts.forEach { engine.queueReplies(EngineReply.Text(it, stats = null)) }

    private suspend fun versions(): List<DesignVersion> = designs.observeVersions(originalId).first()

    private suspend fun TestScope.remix(
        wish: String,
        changedRecipe: Recipe = recipe,
        isChangedByHand: Boolean = false,
        lockedTokens: Set<String> = emptySet(),
    ): RemixResult {
        val remixDesign = RemixDesign(
            ModelSession(engine, FakeModelRepository(), backgroundScope),
            designs,
            remixTemplates,
        )
        return remixDesign(RemixRequest(originalId, changedRecipe, isChangedByHand, wish, lockedTokens))
    }
}
