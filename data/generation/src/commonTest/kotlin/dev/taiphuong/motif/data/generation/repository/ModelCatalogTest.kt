package dev.taiphuong.motif.data.generation.repository

import dev.taiphuong.motif.domain.generation.model.ModelInfo
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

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
          "cacheSizeInBytes": 10,
          "sha256": "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",
          "minDeviceMemoryInGb": 8,
          "llmSupportImage": true,
          "defaultConfig": { "topK": 64 }
        }
      ]
    }
"""

private val gemmaE2b = ModelInfo(
    name = "Gemma 4 E2B",
    description = "Makes every type. Fast, for most phones",
    repository = "litert-community/gemma-4-E2B-it-litert-lm",
    revision = "c6a1202a829ddd234650c1adaebfa7215c935c8b",
    fileName = "gemma-4-E2B-it.litertlm",
    sizeBytes = 2_481_831_936,
    sha256 = "3bbd6af6e175fec302cf1a0ebbbf13a0dd15a446215e20abec980042d9f27415",
    memoryGb = 8,
    canBeRecommended = true,
    canArrange = true,
    cacheBytes = 788_412_736,
)

private val gemmaE4b = ModelInfo(
    name = "Gemma 4 E4B",
    description = "Makes every type. Larger and slower",
    repository = "litert-community/gemma-4-E4B-it-litert-lm",
    revision = "b36a48015f01c40eb6f973fc4dd3b7e67d1f734e",
    fileName = "gemma-4-E4B-it.litertlm",
    sizeBytes = 3_486_040_064,
    sha256 = "5fe10535721076d52470ace26f54952b1648fbbaf5e56f707e5432a74dc5bd1d",
    memoryGb = 12,
    canArrange = true,
    cacheBytes = 2_210_334_416,
)

private val qwen25Of1500M = ModelInfo(
    name = "Qwen2.5 1.5B",
    description = "Makes cards and buttons. Small",
    repository = "litert-community/Qwen2.5-1.5B-Instruct",
    revision = "60257f9f1d00ca1f24cc5ce3b829b4139be1ca2b",
    fileName = "Qwen2.5-1.5B-Instruct_multi-prefill-seq_q8_ekv4096.litertlm",
    sizeBytes = 1_597_922_856,
    sha256 = "c4a9b7289365ab80fe599b844b77ad253eb3c53fb0e5d963d699146a6f01255e",
    memoryGb = 4,
    canBeRecommended = true,
    cacheBytes = 1_553_141_640,
)

private val qwen3Of1700M = ModelInfo(
    name = "Qwen3 1.7B",
    description = "Makes cards and buttons. Small",
    repository = "litert-community/Qwen3-1.7B",
    revision = "3e71fdc616e563401dead2e0992fbf39c79390f6",
    fileName = "Qwen3-1.7B_dynamic_wi4b32_afp32.litertlm",
    sizeBytes = 977_184_032,
    sha256 = "2a72330b504a6596d53a2c00923c57173b10f1b83e6a541213ffec08d1fc5de8",
    memoryGb = 4,
    canBeRecommended = true,
    cacheBytes = 973_562_840,
)

private val qwen3Of600M = ModelInfo(
    name = "Qwen3 0.6B",
    description = "Makes cards and buttons. Very small",
    repository = "litert-community/Qwen3-0.6B",
    revision = "8d42ab5f1db14cad987fac57aeb17d070f9e180d",
    fileName = "Qwen3-0.6B_dynamic_wi4b32_afp32.litertlm",
    sizeBytes = 343_490_560,
    sha256 = "bf1aba9ce8d963124407353c6aa4cbf72eba78db21ae133de983eac672ce83e0",
    memoryGb = 4,
    canBeRecommended = true,
    cacheBytes = 339_215_320,
)

class ModelCatalogTest {
    private val models = ModelCatalog().models

    @Test
    fun `the list holds the two Gemma models and then the smaller models from the largest file to the smallest`() {
        val smallerModels = listOf(qwen25Of1500M, qwen3Of1700M, qwen3Of600M)

        assertEquals(listOf(gemmaE2b, gemmaE4b) + smallerModels, models)
    }

    @Test
    fun `every model but Gemma 4 E4B may be recommended`() {
        assertEquals(listOf(gemmaE4b), models.filterNot { it.canBeRecommended })
    }

    @Test
    fun `both Gemma models can arrange and the smaller ones can't`() {
        assertEquals(listOf(gemmaE2b, gemmaE4b), models.filter { it.canArrange })
    }

    @Test
    fun `every smaller model asks for 4 or 6 GB of memory`() {
        val smallerModels = models - setOf(gemmaE2b, gemmaE4b)

        assertTrue(smallerModels.all { it.memoryGb in setOf(4, 6) })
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
        assertFalse(model.canArrange)
    }

    @Test
    fun `an entry without a SHA-256 fails and names the key`() {
        val json = COPIED_ENTRY.replace("\"sha256\"", "\"checksum\"")

        val failure = assertFailsWith<IllegalArgumentException> { parseModelCatalog(json) }

        assertContains(failure.message.orEmpty(), "\"sha256\" is missing")
    }

    @Test
    fun `every model has the size of its engine cache`() {
        val cacheSizes = listOf(788_412_736L, 2_210_334_416, 1_553_141_640, 973_562_840, 339_215_320)

        assertEquals(cacheSizes, models.map { it.cacheBytes })
    }
}
