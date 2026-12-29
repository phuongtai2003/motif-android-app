package dev.taiphuong.motif.data.generation.download

import dev.taiphuong.motif.domain.generation.model.ModelInfo

private const val SPARE_BYTES = 500_000_000L

internal class DownloadSpace(
    private val cacheBytes: (ModelInfo) -> Long = { 0 },
    private val freeBytes: () -> Long,
) {
    fun missingBytes(info: ModelInfo, savedBytes: Long): Long {
        val neededBytes = info.sizeBytes - savedBytes + cacheBytes(info) + SPARE_BYTES
        return (neededBytes - freeBytes()).coerceAtLeast(0)
    }
}
