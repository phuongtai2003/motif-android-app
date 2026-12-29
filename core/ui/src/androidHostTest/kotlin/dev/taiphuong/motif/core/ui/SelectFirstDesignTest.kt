package dev.taiphuong.motif.core.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.v2.createComposeRule
import dev.taiphuong.motif.core.model.DesignId
import kotlin.test.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SelectFirstDesignTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val tidalGlass = DesignId(1)
    private val lemonPress = DesignId(2)
    private val selectedDesigns = mutableListOf<DesignId>()
    private val laterSelectedDesigns = mutableListOf<DesignId>()
    private var firstDesign by mutableStateOf<DesignId?>(null)
    private var onSelect by mutableStateOf<(DesignId) -> Unit>({ selectedDesigns += it })

    @Test
    fun `the first design is selected once, also when the screen is drawn again`() {
        show(tidalGlass)

        onSelect = { laterSelectedDesigns += it }
        composeRule.waitForIdle()

        assertEquals(listOf(tidalGlass), selectedDesigns)
        assertEquals(emptyList(), laterSelectedDesigns)
    }

    @Test
    fun `another first design is selected too`() {
        show(tidalGlass)

        change(lemonPress)

        assertEquals(listOf(tidalGlass, lemonPress), selectedDesigns)
    }

    @Test
    fun `nothing is selected until the first design is known`() {
        show(null)
        assertEquals(emptyList(), selectedDesigns)

        change(lemonPress)

        assertEquals(listOf(lemonPress), selectedDesigns)
    }

    private fun show(design: DesignId?) {
        firstDesign = design
        composeRule.setContent { SelectFirstDesign(firstDesign, onSelect) }
        composeRule.waitForIdle()
    }

    private fun change(design: DesignId) {
        firstDesign = design
        composeRule.waitForIdle()
    }
}
