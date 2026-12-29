package dev.taiphuong.motif.data.generation.engine

import dev.taiphuong.motif.data.generation.storage.ModelFiles
import dev.taiphuong.motif.domain.generation.model.ModelInfo

private const val SPARE_BYTES = 100_000_000L
private const val BYTES_IN_MEGABYTE = 1_000_000L

internal class EngineSpace(private val files: ModelFiles, private val freeBytes: () -> Long) {
    fun requireRoomForCache(info: ModelInfo) {
        val restBytes = info.cacheBytes - files.engineCacheBytes(info)
        if (restBytes <= 0) return
        val missingBytes = restBytes + SPARE_BYTES - freeBytes()
        if (missingBytes > 0) throw NoRoomForCache(missingBytes)
    }
}

internal class NoRoomForCache(missingBytes: Long) : IllegalStateException(
    "The engine needs ${(missingBytes + BYTES_IN_MEGABYTE - 1) / BYTES_IN_MEGABYTE} MB more free storage.",
)
