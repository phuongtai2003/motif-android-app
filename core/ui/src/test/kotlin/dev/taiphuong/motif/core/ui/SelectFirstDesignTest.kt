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

    private val tidalGlass = cardCell(1, "Tidal Glass")
    private val lemonPress = buttonCell(2, "Lemon Press")
    private val selectedDesigns = mutableListOf<DesignId>()
    private var cells by mutableStateOf(emptyList<DesignCell>())

    @Test
    fun `the first design is selected once, also when its cell changes`() {
        show(tidalGlass, lemonPress)

        change(tidalGlass.copy(isSaved = true))

        assertEquals(listOf(tidalGlass.id), selectedDesigns)
    }

    @Test
    fun `another first design is selected too`() {
        show(tidalGlass, lemonPress)

        change(lemonPress, tidalGlass)

        assertEquals(listOf(tidalGlass.id, lemonPress.id), selectedDesigns)
    }

    @Test
    fun `nothing is selected until the first cell comes`() {
        show()
        assertEquals(emptyList(), selectedDesigns)

        change(lemonPress)

        assertEquals(listOf(lemonPress.id), selectedDesigns)
    }

    private fun show(vararg firstCells: DesignCell) {
        cells = firstCells.toList()
        composeRule.setContent { SelectFirstDesign(cells = cells, onSelect = { selectedDesigns += it }) }
        composeRule.waitForIdle()
    }

    private fun change(vararg newCells: DesignCell) {
        cells = newCells.toList()
        composeRule.waitForIdle()
    }
}
