package dev.taiphuong.motif.data.design

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fake.FakeModelEngine
import dev.taiphuong.motif.core.testing.fake.FakeModelRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.fixture.sampleBlocks
import dev.taiphuong.motif.data.design.mapper.parsePresets
import dev.taiphuong.motif.data.design.mapper.parseTokenWording
import dev.taiphuong.motif.data.design.repository.sampleRecipes
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.rule.compilePrompt
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.generation.arrange.ArrangeDesign
import dev.taiphuong.motif.domain.generation.arrange.ArrangeRequest
import dev.taiphuong.motif.domain.generation.engine.EngineReply
import dev.taiphuong.motif.domain.generation.engine.ModelSession
import dev.taiphuong.motif.domain.generation.engine.RequestedBy
import dev.taiphuong.motif.domain.generation.remix.RemixDesign
import dev.taiphuong.motif.domain.generation.remix.RemixRequest
import java.io.File
import kotlin.random.Random
import kotlin.test.assertEquals
import kotlinx.coroutines.runBlocking
import org.junit.Test

class SamplePromptsTest {
    private val savedFile = File("../../docs/sample-prompts.md")
    private val newFile = File("build/sample-prompts.md")

    private val intro = """
        # Sample prompts

        The prompt that Motif writes for each sample design, with the screen sizes sentence. These are the ten designs that older installs still have in Feed, and that the tests use.

        A test in `:data:design` keeps this file equal to what the app makes. Don't edit it by hand: change the wording in `data/design/assets/` and copy the new file that the test writes.
    """.trimIndent()

    private val introOfModelPrompts = """
        ## What the model is asked

        The prompts with which Gemma arranges a design and remixes one. The two examples for an arranged design are drawn at random from the ready-made designs.
    """.trimIndent()

    @Test
    fun `docs sample-prompts holds the prompt of every sample design and the prompts for the model`() {
        val manifests = readManifests().associateBy { it.id }
        val wording = parseTokenWording(TOKENS_JSON)
        val prompts = sampleRecipes.map { recipe ->
            val manifest = manifests.getValue(recipe.template)
            val prompt = compilePrompt(recipe, manifest, wording, includeScreenSizes = true)
            "## ${recipe.title} (`${manifest.id}`)\n\n${prompt.text}"
        }
        val expected = (
            listOf(
                intro,
            ) + prompts + listOf(introOfModelPrompts) + modelPrompts()
            ).joinToString("\n\n", postfix = "\n")
        val saved = if (savedFile.exists()) savedFile.readText() else ""

        if (saved != expected) newFile.apply { parentFile.mkdirs() }.writeText(expected)

        assertEquals(
            expected,
            saved,
            "docs/sample-prompts.md is out of date. Read the new prompts, then run this in the project folder: " +
                "cp data/design/build/sample-prompts.md docs/sample-prompts.md",
        )
    }

    private fun modelPrompts(): List<String> {
        val login = ArrangeRequest(
            ComponentType.SCREEN,
            "a login screen for a plant shop",
            asksForColors = true,
            RequestedBy.USER,
        )
        val release = ArrangeRequest(
            ComponentType.BUTTON,
            "the release of a game",
            asksForColors = false,
            RequestedBy.FEED,
        )
        val clock = ArrangeRequest(
            ComponentType.WIDGET,
            "a clock widget in pastel pink",
            asksForColors = true,
            RequestedBy.USER,
            WidgetKind.CLOCK,
        )
        val quote = ArrangeRequest(
            ComponentType.WIDGET,
            "a widget with a new line about the sea each day",
            asksForColors = true,
            RequestedBy.USER,
            WidgetKind.QUOTE,
        )
        val (partsPrompt, screenPrompt) = promptsOf(login)
        return listOf(
            "The parts of a screen" to partsPrompt,
            "A screen in Create, with the parts \"text\" and \"input\"" to screenPrompt,
            "A button in Feed" to promptsOf(release).first(),
            "A clock widget in Create" to promptsOf(clock).first(),
            "A quote widget in Create" to promptsOf(quote).first(),
            "A remix with one of the six wishes" to remixPromptOf("calmer"),
            "A remix with typed words" to remixPromptOf("like the sea in the morning"),
        ).map { (title, prompt) -> "### $title\n\n```text\n$prompt```" }
    }

    private fun promptsOf(request: ArrangeRequest): List<String> = runBlocking {
        val engine = FakeModelEngine(defaultReply = EngineReply.Text("Look: text. Touch: input", stats = null))
        val templates = FakeTemplateRepository(presets = parsePresets(PRESETS_JSON))
        val arrangeDesign = ArrangeDesign(ModelSession(engine, FakeModelRepository()), templates)
        arrangeDesign(request, readReadyMade(), Random(seed = 1))
        engine.prompts
    }

    private fun remixPromptOf(wish: String): String = runBlocking {
        val engine = FakeModelEngine(defaultReply = EngineReply.Text("corners: 4", stats = null))
        val design = Design(DesignId(1), sampleBlocks.first().recipe)
        val remixDesign = RemixDesign(
            ModelSession(engine, FakeModelRepository()),
            FakeDesignRepository(listOf(design)),
            FakeTemplateRepository(),
        )
        remixDesign(RemixRequest(design.id, design.recipe, isChangedByHand = false, wish, lockedTokens = emptySet()))
        engine.prompts.single()
    }
}
