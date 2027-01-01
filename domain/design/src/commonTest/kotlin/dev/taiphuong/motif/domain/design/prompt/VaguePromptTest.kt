package dev.taiphuong.motif.domain.design.prompt

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.testing.fixture.sampleTokenWording
import dev.taiphuong.motif.domain.design.blocks.ARRANGED_TEMPLATE
import dev.taiphuong.motif.domain.design.blocks.readBlocks
import dev.taiphuong.motif.domain.design.blocks.toManifest
import dev.taiphuong.motif.domain.design.model.Recipe
import kotlin.test.Test
import kotlin.test.assertEquals

private val styles = setOf("playful", "retro")

class VaguePromptTest {
    @Test
    fun `a screen is named with its style and title but not its theme or tone`() {
        val text = vagueTextOf(ComponentType.SCREEN, "button: Start", "Rainy Ladle", listOf("food", "playful", "warm"))

        assertEquals("Design a nice playful screen called “Rainy Ladle”.", text)
    }

    @Test
    fun `a navigation is called a navigation bar`() {
        val lines = "nav: Home | Search | Profile"

        val text = vagueTextOf(ComponentType.NAVIGATION, lines, "Dock", listOf("retro"))

        assertEquals("Design a nice retro navigation bar called “Dock”.", text)
    }

    @Test
    fun `a design without a style leaves the word out`() {
        val text = vagueTextOf(ComponentType.DATE_PICKER, "days: May | 12", "What now?", listOf("warm"))

        assertEquals("Design a nice date picker called “What now?”.", text)
    }

    private fun vagueTextOf(type: ComponentType, lines: String, title: String, tags: List<String>): String {
        val blocks = checkNotNull(readBlocks(lines, type))
        val recipe = Recipe(ARRANGED_TEMPLATE, title, emptyMap(), emptyMap(), tags, blocks)
        return vaguePromptOf(recipe, blocks.toManifest(title), sampleTokenWording, styles).text
    }
}
