package dev.taiphuong.motif.domain.design

import dev.taiphuong.motif.core.model.DesignId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class DesignTest {
    @Test
    fun `a blank title is rejected`() {
        assertFailsWith<IllegalArgumentException> { Design(DesignId(1), title = "  ") }
    }

    @Test
    fun `a design with a title is created`() {
        assertEquals("Tidal Glass", Design(DesignId(1), title = "Tidal Glass").title)
    }
}
