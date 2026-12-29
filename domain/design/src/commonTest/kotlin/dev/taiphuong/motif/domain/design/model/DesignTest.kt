package dev.taiphuong.motif.domain.design.model

import dev.taiphuong.motif.core.model.DesignId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse

class DesignTest {
    private fun recipe(title: String) = Recipe(
        template = "music_card_03",
        title = title,
        slots = emptyMap(),
        tokens = emptyMap(),
        tags = emptyList(),
    )

    @Test
    fun `a blank title is rejected`() {
        assertFailsWith<IllegalArgumentException> { Design(DesignId(1), recipe(title = "  ")) }
    }

    @Test
    fun `a design has the title of its recipe`() {
        assertEquals("Tidal Glass", Design(DesignId(1), recipe(title = "Tidal Glass")).title)
    }

    @Test
    fun `a design is not saved until it is marked as saved`() {
        assertFalse(Design(DesignId(1), recipe(title = "Tidal Glass")).isSaved)
    }

    @Test
    fun `a negative number of collections is rejected`() {
        assertFailsWith<IllegalArgumentException> {
            Design(DesignId(1), recipe(title = "Tidal Glass"), collectionCount = -1)
        }
    }
}
