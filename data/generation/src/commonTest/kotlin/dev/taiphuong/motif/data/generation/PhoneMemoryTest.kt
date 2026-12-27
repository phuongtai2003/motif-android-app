package dev.taiphuong.motif.data.generation

import android.app.ActivityManager
import kotlin.test.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf

private const val BYTES_PER_KB = 1024L
private const val EIGHT_GB_IN_BYTES = 8L * 1024 * 1024 * 1024
private const val TWELVE_GB_IN_BYTES = 12L * 1024 * 1024 * 1024
private const val EMULATOR_BYTES = 4_061_984 * BYTES_PER_KB
private const val VIVO_BYTES = 11_555_136 * BYTES_PER_KB
private const val EMULATOR_BYTES_ROUNDED_BY_ANDROID = 8_000_000_000L

@RunWith(RobolectricTestRunner::class)
class PhoneMemoryTest {
    @Test
    fun `a phone with exactly 8 GB has 8 GB`() {
        assertEquals(8, PhoneMemory { EIGHT_GB_IN_BYTES }.totalGb())
    }

    @Test
    fun `a phone with exactly 12 GB has 12 GB`() {
        assertEquals(12, PhoneMemory { TWELVE_GB_IN_BYTES }.totalGb())
    }

    @Test
    fun `a phone with one byte less than 12 GB has 12 GB`() {
        assertEquals(12, PhoneMemory { TWELVE_GB_IN_BYTES - 1 }.totalGb())
    }

    @Test
    fun `the emulator, which sees a little less than 4 GB, has 4 GB`() {
        assertEquals(4, PhoneMemory { EMULATOR_BYTES }.totalGb())
    }

    @Test
    fun `the vivo, which sees a little more than 11 GB, has 12 GB`() {
        assertEquals(12, PhoneMemory { VIVO_BYTES }.totalGb())
    }

    @Test
    fun `the size that Android has rounded up is not used`() {
        val context = RuntimeEnvironment.getApplication()
        val memoryInfo = ActivityManager.MemoryInfo().apply {
            totalMem = EMULATOR_BYTES
            advertisedMem = EMULATOR_BYTES_ROUNDED_BY_ANDROID
        }
        shadowOf(context.getSystemService(ActivityManager::class.java)).setMemoryInfo(memoryInfo)

        assertEquals(4, PhoneMemory(context).totalGb())
    }
}
