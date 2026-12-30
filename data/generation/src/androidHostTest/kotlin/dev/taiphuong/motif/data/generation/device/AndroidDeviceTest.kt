package dev.taiphuong.motif.data.generation.device

import android.app.ActivityManager
import android.os.PowerManager
import dev.taiphuong.motif.domain.generation.engine.RestReason
import kotlin.test.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf

private const val EMULATOR_BYTES = 4_061_984L * 1024
private const val EMULATOR_BYTES_ROUNDED_BY_ANDROID = 8_000_000_000L

@RunWith(RobolectricTestRunner::class)
class AndroidDeviceTest {
    @Test
    fun `the files folder is the private folder of the app`() {
        val context = RuntimeEnvironment.getApplication()

        assertEquals(context.filesDir.path, AndroidDevice(context).filesFolder().toString())
    }

    @Test
    fun `the size that Android has rounded up is not used`() {
        val context = RuntimeEnvironment.getApplication()
        val memoryInfo = ActivityManager.MemoryInfo().apply {
            totalMem = EMULATOR_BYTES
            advertisedMem = EMULATOR_BYTES_ROUNDED_BY_ANDROID
        }
        shadowOf(context.getSystemService(ActivityManager::class.java)).setMemoryInfo(memoryInfo)

        assertEquals(EMULATOR_BYTES, AndroidDevice(context).totalMemoryBytes())
    }

    @Test
    fun `the phone is too hot from the moderate level on`() {
        val reasons = listOf(
            PowerManager.THERMAL_STATUS_NONE to null,
            PowerManager.THERMAL_STATUS_LIGHT to null,
            PowerManager.THERMAL_STATUS_MODERATE to RestReason.TOO_HOT,
            PowerManager.THERMAL_STATUS_SEVERE to RestReason.TOO_HOT,
            PowerManager.THERMAL_STATUS_CRITICAL to RestReason.TOO_HOT,
            PowerManager.THERMAL_STATUS_EMERGENCY to RestReason.TOO_HOT,
            PowerManager.THERMAL_STATUS_SHUTDOWN to RestReason.TOO_HOT,
        )

        assertEquals(reasons, reasons.map { (level, _) -> level to reasonToRestAt(level, isBatterySaverOn = false) })
    }

    @Test
    fun `battery saver is a reason to rest and is named before the heat`() {
        val levels = listOf(PowerManager.THERMAL_STATUS_NONE, PowerManager.THERMAL_STATUS_SEVERE)

        levels.forEach { assertEquals(RestReason.BATTERY_SAVER, reasonToRestAt(it, isBatterySaverOn = true)) }
    }

    private fun reasonToRestAt(level: Int, isBatterySaverOn: Boolean): RestReason? {
        val context = RuntimeEnvironment.getApplication()
        shadowOf(context.getSystemService(PowerManager::class.java)).apply {
            setCurrentThermalStatus(level)
            setIsPowerSaveMode(isBatterySaverOn)
        }
        return AndroidDevice(context).reasonToRest()
    }
}
