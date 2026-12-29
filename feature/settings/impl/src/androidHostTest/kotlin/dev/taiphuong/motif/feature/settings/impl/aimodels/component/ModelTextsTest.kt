package dev.taiphuong.motif.feature.settings.impl.aimodels.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import dev.taiphuong.motif.core.testing.fixture.smallModel
import kotlin.test.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val LARGE_MODEL_BYTES = 3_486_040_064

@RunWith(RobolectricTestRunner::class)
class ModelTextsTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `a size is written in GB with one decimal place`() {
        assertText("2.5 GB") { sizeText(2_481_831_936) }
    }

    @Test
    fun `a size below a tenth of a GB is written in MB`() {
        assertText("40 MB") { sizeText(40_000_000) }
    }

    @Test
    fun `a size of a tenth of a GB is written in GB`() {
        assertText("0.1 GB") { sizeText(100_000_000) }
    }

    @Test
    fun `saved bytes in GB share the unit of the total`() {
        assertText("1.9 of 3.5 GB") { savedText(1_900_000_000, LARGE_MODEL_BYTES) }
    }

    @Test
    fun `saved bytes below a tenth of a GB have their own unit`() {
        assertText("40 MB of 3.5 GB") { savedText(40_000_000, LARGE_MODEL_BYTES) }
    }

    @Test
    fun `a missing size between two tenths of a GB rounds up`() {
        assertText("1.4 GB") { missingSizeText(1_340_000_000) }
    }

    @Test
    fun `a missing size of exact tenths of a GB stays as it is`() {
        assertText("1.3 GB") { missingSizeText(1_300_000_000) }
    }

    @Test
    fun `one byte above a tenth of a GB rounds a missing size up`() {
        assertText("1.4 GB") { missingSizeText(1_300_000_001) }
    }

    @Test
    fun `a missing size between two MB rounds up`() {
        assertText("41 MB") { missingSizeText(40_000_001) }
    }

    @Test
    fun `a missing size of one byte is written as one MB`() {
        assertText("1 MB") { missingSizeText(1) }
    }

    @Test
    fun `a missing size that rounds up to a tenth of a GB is written in GB`() {
        assertText("0.1 GB") { missingSizeText(99_500_000) }
    }

    @Test
    @Config(qualifiers = "ar-rEG")
    fun `both numbers of a model have the digits of the phone`() {
        assertText("٢٫٥ GB · needs ٨ GB of memory") { sizeAndMemoryText(smallModel) }
    }

    private fun assertText(expected: String, text: @Composable () -> String) {
        var shown = ""
        composeRule.setContent { shown = text() }
        composeRule.waitForIdle()
        assertEquals(expected, shown)
    }
}
