package dev.taiphuong.motif.feature.onboarding.impl.component

import androidx.compose.ui.test.junit4.v2.createComposeRule
import dev.taiphuong.motif.domain.taste.model.Feel
import kotlin.test.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class TasteLineTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `a slider has a word only below 35 and above 65 percent`() {
        val summaries = mapOf(
            Feel(energy = 0.34f) to "Calm",
            Feel(energy = 0.35f) to "Balanced",
            Feel(energy = 0.65f) to "Balanced",
            Feel(energy = 0.66f) to "Energetic",
            Feel(sharpness = 0.34f) to "Soft",
            Feel(sharpness = 0.66f) to "Sharp",
            Feel(density = 0.34f) to "Airy",
            Feel(density = 0.66f) to "Compact",
            Feel(energy = 0.66f, sharpness = 0.34f) to "Energetic and soft",
            Feel(energy = 0.34f, sharpness = 0.66f, density = 0.66f) to "Calm, sharp and compact",
        )
        val shown = mutableMapOf<Feel, String>()

        composeRule.setContent { summaries.keys.forEach { feel -> shown[feel] = feelSummary(feel) } }
        composeRule.waitForIdle()

        assertEquals(summaries, shown)
    }
}
