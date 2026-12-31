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
    fun `battery saver is a reason to rest and the heat of the phone never is`() {
        val levels = PowerManager.THERMAL_STATUS_NONE..PowerManager.THERMAL_STATUS_SHUTDOWN

        levels.forEach { level ->
            assertEquals(null, reasonToRestAt(level, isBatterySaverOn = false), "level $level")
            assertEquals(RestReason.BATTERY_SAVER, reasonToRestAt(level, isBatterySaverOn = true), "level $level")
        }
    }

    @Test
    fun `the system is Android with its version and API level`() {
        assertEquals("Android 17 (API 37)", AndroidDevice(RuntimeEnvironment.getApplication()).deviceInfo().system)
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
