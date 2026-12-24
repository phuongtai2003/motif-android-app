package dev.taiphuong.motif.domain.generation

import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertFailsWith

class ModelInfoTest {
    private val model = ModelInfo(
        name = "Small model",
        description = "For tests",
        repository = "motif/small",
        revision = "main",
        fileName = "small.litertlm",
        sizeBytes = 10,
        sha256 = "a".repeat(64),
        memoryGb = 8,
    )

    private fun assertRejected(expected: String, create: () -> ModelInfo) {
        val message = assertFailsWith<IllegalArgumentException> { create() }.message.orEmpty()
        assertContains(message, expected)
    }

    @Test
    fun `a model without a name is rejected`() {
        assertRejected("needs a name") { model.copy(name = "") }
    }

    @Test
    fun `a file name with a slash is rejected`() {
        assertRejected("folder/small.litertlm") { model.copy(fileName = "folder/small.litertlm") }
    }

    @Test
    fun `a size of 0 is rejected`() {
        assertRejected("size above 0") { model.copy(sizeBytes = 0) }
    }

    @Test
    fun `a SHA-256 of 63 characters is rejected`() {
        assertRejected("64 lowercase hex characters") { model.copy(sha256 = "a".repeat(63)) }
    }

    @Test
    fun `a model that is recommended and slow is rejected`() {
        assertRejected("recommended and slow") { model.copy(isRecommended = true, isSlow = true) }
    }
}
