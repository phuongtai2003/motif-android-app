package dev.taiphuong.motif.data.generation.device

import android.app.ActivityManager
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
}
