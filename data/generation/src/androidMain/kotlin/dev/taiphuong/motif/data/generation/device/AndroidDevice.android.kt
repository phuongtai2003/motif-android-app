package dev.taiphuong.motif.data.generation.device

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.PowerManager
import android.os.StatFs
import dev.taiphuong.motif.data.generation.repository.DeviceInfo
import dev.taiphuong.motif.data.generation.repository.SaveTime
import dev.taiphuong.motif.domain.generation.engine.RestReason
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import okio.Path
import okio.Path.Companion.toOkioPath

internal class AndroidDevice(private val context: Context) {
    fun filesFolder(): Path = context.filesDir.toOkioPath()

    fun cacheFolder(): Path = context.cacheDir.toOkioPath()

    fun benchmarksFolder(): Path? = context.getExternalFilesDir(null)?.toOkioPath()?.resolve("benchmarks")

    fun freeBytes(): Long = StatFs(context.filesDir.path).availableBytes

    fun totalMemoryBytes(): Long {
        val memoryInfo = ActivityManager.MemoryInfo()
        context.getSystemService(ActivityManager::class.java).getMemoryInfo(memoryInfo)
        return memoryInfo.totalMem
    }

    fun reasonToRest(): RestReason? {
        val powerManager = context.getSystemService(PowerManager::class.java)
        return if (powerManager.isPowerSaveMode) RestReason.BATTERY_SAVER else null
    }

    fun deviceInfo() = DeviceInfo(
        model = Build.MODEL,
        system = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
    )

    fun saveTime(): SaveTime {
        val now = ZonedDateTime.now()
        return SaveTime(
            forFileName = now.format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss")),
            withOffset = now.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME),
        )
    }
}
