package dev.taiphuong.motif.data.generation

import android.app.ActivityManager
import android.content.Context
import android.os.StatFs
import okio.Path
import okio.Path.Companion.toOkioPath

internal class AndroidDevice(private val context: Context) {
    fun filesFolder(): Path = context.filesDir.toOkioPath()

    fun cacheFolder(): Path = context.cacheDir.toOkioPath()

    fun freeBytes(): Long = StatFs(context.filesDir.path).availableBytes

    fun totalMemoryBytes(): Long {
        val memoryInfo = ActivityManager.MemoryInfo()
        context.getSystemService(ActivityManager::class.java).getMemoryInfo(memoryInfo)
        return memoryInfo.totalMem
    }
}
