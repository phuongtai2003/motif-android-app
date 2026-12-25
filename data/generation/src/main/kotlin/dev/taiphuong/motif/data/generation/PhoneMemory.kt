package dev.taiphuong.motif.data.generation

import android.app.ActivityManager
import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

private const val BYTES_PER_GB = 1024L * 1024 * 1024

internal class PhoneMemory(private val totalBytes: () -> Long) {
    @Inject
    constructor(@ApplicationContext context: Context) : this({ context.readMemoryInfo().totalMem })

    fun totalGb(): Int = ((totalBytes() + BYTES_PER_GB - 1) / BYTES_PER_GB).toInt()
}

private fun Context.readMemoryInfo(): ActivityManager.MemoryInfo =
    ActivityManager.MemoryInfo().also { getSystemService(ActivityManager::class.java).getMemoryInfo(it) }
