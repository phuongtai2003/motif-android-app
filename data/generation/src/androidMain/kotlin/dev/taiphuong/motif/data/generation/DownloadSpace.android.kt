package dev.taiphuong.motif.data.generation

import android.content.Context
import android.os.StatFs
import dev.taiphuong.motif.domain.generation.ModelInfo

private const val SPARE_BYTES = 500_000_000L

internal class DownloadSpace(private val freeBytes: () -> Long) {
    constructor(context: Context) : this({ StatFs(context.filesDir.path).availableBytes })

    fun missingBytes(info: ModelInfo, savedBytes: Long): Long {
        val neededBytes = info.sizeBytes - savedBytes + SPARE_BYTES
        return (neededBytes - freeBytes()).coerceAtLeast(0)
    }
}
