package dev.taiphuong.motif.data.generation.device

import dev.taiphuong.motif.data.generation.repository.DeviceInfo
import dev.taiphuong.motif.data.generation.repository.SaveTime
import dev.taiphuong.motif.data.generation.storage.MODELS_FOLDER
import dev.taiphuong.motif.domain.generation.engine.RestReason
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.toKString
import kotlinx.cinterop.useContents
import okio.FileSystem
import okio.Path
import okio.Path.Companion.toPath
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSCachesDirectory
import platform.Foundation.NSDate
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSFileManager
import platform.Foundation.NSFileSystemFreeSize
import platform.Foundation.NSLocale
import platform.Foundation.NSNumber
import platform.Foundation.NSProcessInfo
import platform.Foundation.NSProcessInfoThermalState
import platform.Foundation.NSSearchPathDirectory
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSURL
import platform.Foundation.NSURLIsExcludedFromBackupKey
import platform.Foundation.NSUserDomainMask
import platform.Foundation.lowPowerModeEnabled
import platform.Foundation.thermalState
import platform.posix.uname
import platform.posix.utsname

private const val BENCHMARKS_FOLDER = "benchmarks"
private const val ENGINE_CACHE_FOLDER = "engine"
private const val LOCALE_FOR_FIXED_FORMATS = "en_US_POSIX"

@OptIn(ExperimentalForeignApi::class)
internal class IosDevice(
    val supportFolder: Path = systemFolder(NSApplicationSupportDirectory),
    private val cachesFolder: Path = systemFolder(NSCachesDirectory),
) {
    private val fileManager = NSFileManager.defaultManager

    fun filesFolder(): Path = supportFolder.also { makeFolderWithoutBackup(it / MODELS_FOLDER) }

    fun benchmarksFolder(): Path = (supportFolder / BENCHMARKS_FOLDER).also(::makeFolderWithoutBackup)

    fun engineCacheFolder(): Path = (cachesFolder / ENGINE_CACHE_FOLDER).also(::makeFolder)

    fun freeBytes(): Long {
        val volume = fileManager.attributesOfFileSystemForPath(filesFolder().toString(), error = null)
        return (volume?.get(NSFileSystemFreeSize) as? NSNumber)?.longLongValue ?: 0
    }

    fun totalMemoryBytes(): Long = NSProcessInfo.processInfo.physicalMemory.toLong()

    fun reasonToRest(): RestReason? {
        val processInfo = NSProcessInfo.processInfo
        return restReasonFor(processInfo.lowPowerModeEnabled, processInfo.thermalState)
    }

    fun deviceInfo(): DeviceInfo {
        val version = NSProcessInfo.processInfo.operatingSystemVersion.useContents {
            "$majorVersion.$minorVersion.$patchVersion"
        }
        return DeviceInfo(model = hardwareModel(), android = "iOS $version", sdk = 0)
    }

    fun saveTime(): SaveTime {
        val now = NSDate()
        return SaveTime(
            forFileName = now.format("yyyyMMdd-HHmmss"),
            withOffset = now.format("yyyy-MM-dd'T'HH:mm:ss.SSSXXX"),
        )
    }

    private fun makeFolderWithoutBackup(folder: Path) {
        makeFolder(folder)
        NSURL.fileURLWithPath(folder.toString())
            .setResourceValue(true, forKey = NSURLIsExcludedFromBackupKey, error = null)
    }

    private fun makeFolder(folder: Path) {
        val isPlainFile = FileSystem.SYSTEM.metadataOrNull(folder)?.isRegularFile == true
        if (isPlainFile) FileSystem.SYSTEM.delete(folder)
        fileManager.createDirectoryAtPath(
            folder.toString(),
            withIntermediateDirectories = true,
            attributes = null,
            error = null,
        )
    }
}

internal fun restReasonFor(isBatterySaverOn: Boolean, heat: NSProcessInfoThermalState): RestReason? = when {
    isBatterySaverOn -> RestReason.BATTERY_SAVER
    heat >= NSProcessInfoThermalState.NSProcessInfoThermalStateSerious -> RestReason.TOO_HOT
    else -> null
}

@OptIn(ExperimentalForeignApi::class)
private fun hardwareModel(): String = memScoped {
    val system = alloc<utsname>()
    uname(system.ptr)
    system.machine.toKString()
}

private fun systemFolder(directory: NSSearchPathDirectory): Path =
    (NSSearchPathForDirectoriesInDomains(directory, NSUserDomainMask, expandTilde = true).first() as String).toPath()

private fun NSDate.format(pattern: String): String {
    val formatter = NSDateFormatter()
    formatter.locale = NSLocale(localeIdentifier = LOCALE_FOR_FIXED_FORMATS)
    formatter.dateFormat = pattern
    return formatter.stringFromDate(this)
}
