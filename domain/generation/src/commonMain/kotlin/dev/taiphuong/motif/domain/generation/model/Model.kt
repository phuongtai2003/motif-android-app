package dev.taiphuong.motif.domain.generation.model

import kotlin.jvm.JvmInline

private const val FOLDER_SEPARATORS = "/\\"
private val FOLDER_NAMES = setOf(".", "..")
private val REPOSITORY = Regex("[A-Za-z0-9][A-Za-z0-9._-]*/[A-Za-z0-9][A-Za-z0-9._-]*")
private val COMMIT_HASH = Regex("[0-9a-f]{40}")
private val SHA_256 = Regex("[0-9a-f]{64}")

@JvmInline
value class ModelId(val value: String)

data class ModelInfo(
    val name: String,
    val description: String,
    val repository: String,
    val revision: String,
    val fileName: String,
    val sizeBytes: Long,
    val sha256: String,
    val memoryGb: Int,
    val canBeRecommended: Boolean = false,
    val isSlow: Boolean = false,
    val canArrange: Boolean = false,
    val cacheBytes: Long = sizeBytes,
) {
    val id: ModelId get() = ModelId(name)

    init {
        require(name.isNotBlank()) { "A model needs a name." }
        require(description.isNotBlank()) { "A model needs a description." }
        require(REPOSITORY.matches(repository)) { "A repository is owner/name, not \"$repository\"." }
        require(COMMIT_HASH.matches(revision)) { "A revision is 40 lowercase hex characters, not \"$revision\"." }
        require(fileName.isNotBlank()) { "A model needs a file name." }
        require(fileName.none { it in FOLDER_SEPARATORS }) { "A file name has no folder, but \"$fileName\" does." }
        require(fileName !in FOLDER_NAMES) { "A file name can't be the folder \"$fileName\"." }
        require(sizeBytes > 0) { "A model needs a size above 0." }
        require(cacheBytes > 0) { "A model needs a cache size above 0." }
        require(SHA_256.matches(sha256)) { "A SHA-256 is 64 lowercase hex characters, not \"$sha256\"." }
        require(memoryGb > 0) { "A model needs a memory above 0." }
        require(!(canBeRecommended && isSlow)) { "A model can't be recommended and slow at once." }
    }
}

fun List<ModelInfo>.recommendedFor(phoneMemoryGb: Int): ModelInfo? =
    firstOrNull { it.canBeRecommended && it.memoryGb <= phoneMemoryGb }

data class ModelFile(val info: ModelInfo, val path: String)
