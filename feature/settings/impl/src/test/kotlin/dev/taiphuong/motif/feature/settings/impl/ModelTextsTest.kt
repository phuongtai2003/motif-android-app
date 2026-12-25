package dev.taiphuong.motif.feature.settings.impl

import kotlin.test.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

private const val LARGE_MODEL_BYTES = 3_486_040_064

@RunWith(RobolectricTestRunner::class)
class ModelTextsTest {
    private val resources = RuntimeEnvironment.getApplication().resources

    @Test
    fun `a size is written in GB with one decimal place`() {
        assertEquals("2.5 GB", resources.sizeText(2_481_831_936))
    }

    @Test
    fun `a size below a tenth of a GB is written in MB`() {
        assertEquals("40 MB", resources.sizeText(40_000_000))
    }

    @Test
    fun `a size of a tenth of a GB is written in GB`() {
        assertEquals("0.1 GB", resources.sizeText(100_000_000))
    }

    @Test
    fun `saved bytes in GB share the unit of the total`() {
        assertEquals("1.9 of 3.5 GB", resources.savedText(1_900_000_000, LARGE_MODEL_BYTES))
    }

    @Test
    fun `saved bytes below a tenth of a GB have their own unit`() {
        assertEquals("40 MB of 3.5 GB", resources.savedText(40_000_000, LARGE_MODEL_BYTES))
    }
}
