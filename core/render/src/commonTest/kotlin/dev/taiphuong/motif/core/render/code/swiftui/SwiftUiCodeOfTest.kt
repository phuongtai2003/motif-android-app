package dev.taiphuong.motif.core.render.code.swiftui

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.render.blocks.BlocksStyle
import dev.taiphuong.motif.core.render.blocks.midnight
import dev.taiphuong.motif.core.render.code.recipeOf
import dev.taiphuong.motif.core.render.code.withNumber
import dev.taiphuong.motif.domain.design.blocks.BlockLook
import dev.taiphuong.motif.domain.design.blocks.readBlocks
import dev.taiphuong.motif.domain.design.model.Recipe
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse

private const val LONGEST_LINE = 120

private val quotedText = Regex(""""[^"\\]*(?:\\.[^"\\]*)*"""")
private val commaAfterLastArgument = Regex(""",\s*[)\]]""")
private val definedName =
    Regex("""(?m)^(?:private )?(?:struct|func|let|extension) (\w+)|^ {4}func (style)|^ {4}init\((hex)""")

private val everyKind = """
    label: Today
    title: Soup
    art: 🍜
    art: 🥄 || text: Stir it slowly.
    big: 4 | Plates
    versus: Soup | 58 | Stew | 55
    lines: Turn it down | and wait | then eat
    item: 🧅 | Onions | cut small | 2
    item: 🥕 | Carrots
    check: Cut the onions | done
    cells: Day | Soup
    cells: Mon | Ramen
    tags: Warm | Quick
    me: Two more minutes, then you can bring the bowls and the big spoon.
    bars: 4 7 5.5 9 -2
    curve: 3 7 9 8
    ring: 82 | Of the soup is left
    ring: 20 || ring: 64 | Warm
    progress: 64 | Step 3 of 5 | 18 min left
    player: 46 | 1:32 | 3:20
    stars: 4.5
    button: Start cooking
    link: Not now
    input: Add a note
    switch: Keep it warm | on
    slider: Heat | 64
    stepper: Salt | -2
    keys: 1 | | Delete
    choice: Mild | Warm | Hot
    days: October | 14
    nav: 🍜 Soup | Shopping
    loader: Heating the big pot
""".trimIndent()

class SwiftUiCodeOfTest {
    @Test
    fun `the code imports only SwiftUI with and without blur`() {
        val glass = recipeOf("> title: Night train", style = BlocksStyle.GLASS, palette = midnight)
        val withBlur = swiftUiCodeOf(glass)
        val withoutBlur = swiftUiCodeOf(glass.withNumber("blur", 0))

        assertContains(withBlur, ".blur(radius: 14)")
        assertFalse(".blur(" in withoutBlur)
        (codeOfEveryLookAndTemplate() + withBlur + withoutBlur).forEach { code ->
            assertEquals(listOf("import SwiftUI"), code.lines().filter { it.startsWith("import") })
        }
    }

    @Test
    fun `each value and view and helper is used and defined once`() {
        codeOfEveryLookAndTemplate().forEach { code ->
            val names = definedName.findAll(code).map { found -> found.groupValues.drop(1).first { it.isNotEmpty() } }
                .filterNot { it == "View" || it == "Color" }
                .toList()
            assertEquals(names.distinct(), names)
            assertEquals(emptyList(), names.filter { Regex("\\b$it\\b").findAll(code).count() < 2 })
        }
    }

    @Test
    fun `a design without a text in a style has no helper for it`() {
        val code = swiftUiCodeOf(recipeOf("art: 🍜", BlockLook.PICTURE_PLAIN))

        assertFalse("TextStyle" in code)
        assertFalse("SmallerWhilePressed" in code)
    }

    @Test
    fun `no text is a literal because SwiftUI would read its stars and percent signs as formatting`() {
        codeOfEveryLookAndTemplate().forEach { code ->
            assertEquals(emptyList(), code.lines().filter { "Text(\"" in it })
        }
    }

    @Test
    fun `no line is too long and no list of arguments ends with a comma`() {
        codeOfEveryLookAndTemplate().forEach { code ->
            assertEquals(emptyList(), code.lines().filter { it.length > LONGEST_LINE })
            assertFalse(commaAfterLastArgument.containsMatchIn(code.replace(quotedText, "text")))
        }
    }

    private fun codeOfEveryLookAndTemplate(): List<String> = codeOfEveryLook() + codeOfEveryTemplate()

    private fun codeOfEveryTemplate(): List<String> {
        val names = listOf("title", "subtitle", "body", "action", "label", "secondary")
        val recipe = recipeOf("> title: Soup", style = BlocksStyle.GLASS, palette = midnight)
            .copy(blocks = null, slots = names.associateWith { "Save *50%* now, %@" })
        return listOf("cta_button_01", "music_card_03", "sampler_01")
            .map { template -> recipe.copy(template = template) }
            .flatMap { listOf(it, it.withNumber("blur", 0)) }
            .map(::swiftUiCodeOf)
    }

    private fun codeOfEveryLook(): List<String> {
        val kinds = checkNotNull(readBlocks(everyKind, ComponentType.SCREEN)).kinds
        val linesOnPanel = everyKind.lines().joinToString("\n") { "> $it" }
        val palettes = listOf(midnight, midnight.copy(surface = "#FFFFFF"))
        return (0 until kinds.maxOf { it.looks.size }).flatMap { index ->
            val looks: Array<BlockLook> = kinds.map { it.looks[index % it.looks.size] }.toTypedArray()
            palettes.flatMap { palette ->
                val onPage = recipeOf(everyKind, *looks, palette = palette)
                val onPanel = recipeOf(linesOnPanel, *looks, palette = palette)
                listOf(onPage, onPanel, onPage.withRowsOf(onPanel)).map(::swiftUiCodeOf)
            }
        }
    }

    private fun Recipe.withRowsOf(other: Recipe): Recipe {
        val arrangement = checkNotNull(blocks)
        return copy(blocks = arrangement.copy(rows = arrangement.rows + checkNotNull(other.blocks).rows))
    }
}
