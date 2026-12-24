package dev.taiphuong.motif.data.generation

import android.content.Context
import android.os.StatFs
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.taiphuong.motif.domain.generation.ModelInfo
import javax.inject.Inject

private const val SPARE_BYTES = 500_000_000L

internal class DownloadSpace(private val freeBytes: () -> Long) {
    @Inject
    constructor(@ApplicationContext context: Context) : this({
        context.getExternalFilesDir(null)?.let { StatFs(it.path).availableBytes } ?: 0
    })

    fun missingBytes(info: ModelInfo, savedBytes: Long): Long {
        val neededBytes = info.sizeBytes - savedBytes + SPARE_BYTES
        return (neededBytes - freeBytes()).coerceAtLeast(0)
    }
}
