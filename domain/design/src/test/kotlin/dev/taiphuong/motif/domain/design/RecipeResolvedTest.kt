package dev.taiphuong.motif.domain.design

import dev.taiphuong.motif.core.testing.musicCard03
import kotlin.test.Test
import kotlin.test.assertEquals

class RecipeResolvedTest {
    @Test
    fun `missing tokens and slots get the defaults of the manifest and given values are kept`() {
        val primary = TokenValue.Color("#2FA8A0")
        val radius = TokenValue.Number(32)
        val recipe = Recipe(
            template = "music_card_03",
            title = "Tidal Glass",
            slots = mapOf("title" to "Slow Harbor"),
            tokens = mapOf("primary" to primary, "radius" to radius),
            tags = listOf("calm"),
        )

        val resolved = recipe.resolved(musicCard03)

        assertEquals(musicCard03.tokens + mapOf("primary" to primary, "radius" to radius), resolved.tokens)
        assertEquals(12, resolved.tokens.size)
        assertEquals(mapOf("title" to "Slow Harbor", "subtitle" to "Low Tide Radio"), resolved.slots)
        assertEquals("Tidal Glass", resolved.title)
    }
}
