package dev.taiphuong.motif.domain.generation

private const val FOLDER_SEPARATORS = "/\\"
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
    val isRecommended: Boolean = false,
    val isSlow: Boolean = false,
) {
    val id: ModelId get() = ModelId(name)

    init {
        require(name.isNotBlank()) { "A model needs a name." }
        require(description.isNotBlank()) { "A model needs a description." }
        require(fileName.isNotBlank()) { "A model needs a file name." }
        require(fileName.none { it in FOLDER_SEPARATORS }) { "A file name has no folder, but \"$fileName\" does." }
        require(sizeBytes > 0) { "A model needs a size above 0." }
        require(SHA_256.matches(sha256)) { "A SHA-256 is 64 lowercase hex characters, not \"$sha256\"." }
        require(memoryGb > 0) { "A model needs a memory above 0." }
        require(!(isRecommended && isSlow)) { "A model can't be recommended and slow at once." }
    }
}

data class ModelFile(val info: ModelInfo, val path: String)
