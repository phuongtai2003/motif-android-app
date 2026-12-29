package dev.taiphuong.motif.domain.generation.model

import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertFailsWith

class ModelInfoTest {
    private val model = ModelInfo(
        name = "Small model",
        description = "For tests",
        repository = "motif/small",
        revision = "c".repeat(40),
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
    fun `the file names of folders are rejected`() {
        assertRejected("the folder \".\"") { model.copy(fileName = ".") }
        assertRejected("the folder \"..\"") { model.copy(fileName = "..") }
    }

    @Test
    fun `a repository that is not owner and name is rejected`() {
        listOf("../evil", "motif/..", "small", "motif/small/evil").forEach { repository ->
            assertRejected("owner/name, not \"$repository\"") { model.copy(repository = repository) }
        }
    }

    @Test
    fun `a revision that can move is rejected`() {
        assertRejected("40 lowercase hex characters") { model.copy(revision = "main") }
    }

    @Test
    fun `the repository and the revision of a real model are accepted`() {
        model.copy(
            repository = "litert-community/gemma-4-E2B-it-litert-lm",
            revision = "c6a1202a829ddd234650c1adaebfa7215c935c8b",
        )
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
    fun `a model that may be recommended and is slow is rejected`() {
        assertRejected("recommended and slow") { model.copy(canBeRecommended = true, isSlow = true) }
    }
}
