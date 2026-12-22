package dev.taiphuong.motif.data.design

import dev.taiphuong.motif.domain.design.compilePrompt
import java.io.File
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test

class SamplePromptsTest {
    private val savedFile = File("../../docs/sample-prompts.md")
    private val newFile = File("build/sample-prompts.md")

    private val intro = """
        # Sample prompts

        The prompt that Motif writes for each sample design, with the screen sizes sentence. Paste one into an AI tool and compare the result with the design in the app.

        A test in `:data:design` keeps this file equal to what the app makes. Don't edit it by hand: change the wording in `data/design/src/main/assets/` and copy the new file that the test writes.
    """.trimIndent()

    @Test
    fun `docs sample-prompts holds the compiled prompt of every sample design`() = runTest {
        val manifests = readManifests().associateBy { it.id }
        val wording = parseTokenWording(tokensFile.readText())
        val prompts = InMemoryDesignRepository().observeDesigns().first().map { design ->
            val manifest = manifests.getValue(design.recipe.template)
            val prompt = compilePrompt(design.recipe, manifest, wording, includeScreenSizes = true)
            "## ${design.title} (`${manifest.id}`)\n\n${prompt.text}"
        }
        val expected = (listOf(intro) + prompts).joinToString("\n\n", postfix = "\n")
        val saved = if (savedFile.exists()) savedFile.readText() else ""

        if (saved != expected) newFile.apply { parentFile.mkdirs() }.writeText(expected)

        assertEquals(
            expected,
            saved,
            "docs/sample-prompts.md is out of date. Read the new prompts, then run this in the project folder: " +
                "cp data/design/build/sample-prompts.md docs/sample-prompts.md",
        )
    }
}
