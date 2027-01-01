package dev.taiphuong.motif.domain.generation.model

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.model.typesKnownToModels
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SortingCasesTest {
    @Test
    fun `there are 20 different requests of 1 to 300 characters`() {
        assertEquals(20, sortingCases.size)
        assertEquals(20, sortingCases.map { it.text }.toSet().size)
        assertTrue(sortingCases.all { it.text.isNotBlank() && it.text.length <= 300 })
    }

    @Test
    fun `there are two requests for each component type and none for a screen`() {
        val requestsOfType = typesKnownToModels.associateWith { type -> sortingCases.count { it.component == type } }

        assertEquals(typesKnownToModels.associateWith { 2 } + (ComponentType.SCREEN to 0), requestsOfType)
    }
}
