package dev.taiphuong.motif.domain.design.model

import dev.taiphuong.motif.core.testing.fixture.musicCard03
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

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

    @Test
    fun `the press duration is not used while the press is a spring`() {
        assertFalse(recipeWithPress("spring").usesToken("pressDuration"))
        assertTrue(recipeWithPress("smooth").usesToken("pressDuration"))
    }

    @Test
    fun `every other token is used while the press is a spring`() {
        val recipe = recipeWithPress("spring")

        assertTrue((musicCard03.tokens.keys - "pressDuration").all { recipe.usesToken(it) })
    }

    private fun recipeWithPress(pressEase: String) = Recipe(
        template = "music_card_03",
        title = "Tidal Glass",
        slots = emptyMap(),
        tokens = mapOf("pressEase" to TokenValue.Option(pressEase)),
        tags = emptyList(),
    ).resolved(musicCard03)
}
