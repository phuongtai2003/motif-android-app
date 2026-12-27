package dev.taiphuong.motif.data.generation

import android.app.ActivityManager
import android.content.Context

private const val BYTES_PER_GB = 1024L * 1024 * 1024

internal class PhoneMemory(private val totalBytes: () -> Long) {
    constructor(context: Context) : this({ context.readMemoryInfo().totalMem })

    fun totalGb(): Int = ((totalBytes() + BYTES_PER_GB - 1) / BYTES_PER_GB).toInt()
}

private fun Context.readMemoryInfo(): ActivityManager.MemoryInfo =
    ActivityManager.MemoryInfo().also { getSystemService(ActivityManager::class.java).getMemoryInfo(it) }
