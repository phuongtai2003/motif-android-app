package dev.taiphuong.motif.domain.generation.model

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.model.typesKnownToModels
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SortingCasesTest {
    @Test
    fun `there are 40 different requests of 1 to 300 characters`() {
        assertEquals(40, sortingCases.size)
        assertEquals(40, sortingCases.map { it.text }.toSet().size)
        assertTrue(sortingCases.all { it.text.isNotBlank() && it.text.length <= 300 })
    }

    @Test
    fun `there are two requests for each component type none for a screen and 20 widgets covering all kinds`() {
        val requestsOfType = typesKnownToModels.associateWith { type -> sortingCases.count { it.component == type } }

        assertEquals(typesKnownToModels.associateWith { 2 } + (ComponentType.SCREEN to 0), requestsOfType)
        val widgets = sortingCases.filter { it.component == ComponentType.WIDGET }
        assertEquals(20, widgets.size)
        assertEquals(WidgetKind.entries.toSet(), widgets.mapNotNull { it.widget }.toSet())
    }
}
