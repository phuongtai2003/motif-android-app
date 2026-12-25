package dev.taiphuong.motif.data.generation

import dev.taiphuong.motif.domain.generation.ModelInfo
import java.io.File
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import org.junit.Test

private const val COPIED_ENTRY = """
    {
      "models": [
        {
          "name": "Small model",
          "description": "For tests",
          "modelId": "motif/small",
          "commitHash": "cccccccccccccccccccccccccccccccccccccccc",
          "modelFile": "small.litertlm",
          "sizeInBytes": 10,
          "sha256": "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",
          "minDeviceMemoryInGb": 8,
          "llmSupportImage": true,
          "defaultConfig": { "topK": 64 }
        }
      ]
    }
"""

class ModelCatalogTest {
    private val models = ModelCatalog { File("src/main/assets/models.json").readText() }.models

    @Test
    fun `the list holds E2B and then E4B with the values of the brief`() {
        val e2b = ModelInfo(
            name = "Gemma 4 E2B",
            description = "Fast, for most phones",
            repository = "litert-community/gemma-4-E2B-it-litert-lm",
            revision = "c6a1202a829ddd234650c1adaebfa7215c935c8b",
            fileName = "gemma-4-E2B-it.litertlm",
            sizeBytes = 2_481_831_936,
            sha256 = "3bbd6af6e175fec302cf1a0ebbbf13a0dd15a446215e20abec980042d9f27415",
            memoryGb = 8,
            canBeRecommended = true,
        )
        val e4b = ModelInfo(
            name = "Gemma 4 E4B",
            description = "Larger model, slower",
            repository = "litert-community/gemma-4-E4B-it-litert-lm",
            revision = "b36a48015f01c40eb6f973fc4dd3b7e67d1f734e",
            fileName = "gemma-4-E4B-it.litertlm",
            sizeBytes = 3_486_040_064,
            sha256 = "5fe10535721076d52470ace26f54952b1648fbbaf5e56f707e5432a74dc5bd1d",
            memoryGb = 12,
        )

        assertEquals(listOf(e2b, e4b), models)
    }

    @Test
    fun `exactly one model may be recommended`() {
        assertEquals(1, models.count { it.canBeRecommended })
    }

    @Test
    fun `no name and no file name is there twice`() {
        assertEquals(models.size, models.distinctBy { it.name }.size)
        assertEquals(models.size, models.distinctBy { it.fileName }.size)
    }

    @Test
    fun `an entry with unknown keys and without the marks is read`() {
        val model = parseModelCatalog(COPIED_ENTRY).single()

        assertEquals("Small model", model.name)
        assertFalse(model.canBeRecommended)
        assertFalse(model.isSlow)
    }

    @Test
    fun `an entry without a SHA-256 fails and names the key`() {
        val json = COPIED_ENTRY.replace("\"sha256\"", "\"checksum\"")

        val failure = assertFailsWith<IllegalArgumentException> { parseModelCatalog(json) }

        assertContains(failure.message.orEmpty(), "\"sha256\" is missing")
    }
}
