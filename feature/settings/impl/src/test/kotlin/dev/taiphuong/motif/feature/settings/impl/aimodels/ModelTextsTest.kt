package dev.taiphuong.motif.feature.settings.impl.aimodels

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

    @Test
    fun `a missing size between two tenths of a GB rounds up`() {
        assertEquals("1.4 GB", resources.missingSizeText(1_340_000_000))
    }

    @Test
    fun `a missing size of exact tenths of a GB stays as it is`() {
        assertEquals("1.3 GB", resources.missingSizeText(1_300_000_000))
    }

    @Test
    fun `one byte above a tenth of a GB rounds a missing size up`() {
        assertEquals("1.4 GB", resources.missingSizeText(1_300_000_001))
    }

    @Test
    fun `a missing size between two MB rounds up`() {
        assertEquals("41 MB", resources.missingSizeText(40_000_001))
    }

    @Test
    fun `a missing size of one byte is written as one MB`() {
        assertEquals("1 MB", resources.missingSizeText(1))
    }

    @Test
    fun `a missing size that rounds up to a tenth of a GB is written in GB`() {
        assertEquals("0.1 GB", resources.missingSizeText(99_500_000))
    }
}
