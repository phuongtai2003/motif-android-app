package dev.taiphuong.motif.core.render.code

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.render.blocks.BlocksStyle
import dev.taiphuong.motif.core.render.blocks.midnight
import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.design.blocks.BlockLook
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

private const val LONGEST_LINE = 120

private val allowedPackages = listOf("runtime", "ui", "animation", "foundation", "material3")
    .map { "androidx.compose.$it." } + "kotlin."

private val everyKind = """
    label: Today
    title: Soup
    art: 🍜
    big: 4 | Plates
    text: Stir it slowly.
    versus: Soup | 58 | Stew | 55
    lines: Turn it down | and wait | then eat
    item: 🧅 | Onions | cut small | 2
    item: 🥕 | Carrots
    check: Cut the onions | done
    cells: Day | Soup
    cells: Mon | Ramen
    tags: Warm | Quick
    them: Is it ready?
""".trimIndent()

class ComposeCodeOfTest {
    @Test
    fun `the code needs only Compose and Kotlin in every look`() {
        codeOfEveryLook().forEach { code ->
            assertNull(code.library)
            val others = code.imports.filterNot { name -> allowedPackages.any(name::startsWith) }
            assertEquals(emptyList(), others)
        }
    }

    @Test
    fun `each import is used`() {
        codeOfEveryLook().forEach { code ->
            val names = code.imports.map { it.substringAfterLast('.') } - setOf("getValue", "setValue")
            assertEquals(emptyList(), names.filterNot { Regex("\\b$it\\b").containsMatchIn(code.body) })
            assertEquals(" by " in code.body, "androidx.compose.runtime.getValue" in code.imports)
        }
    }

    @Test
    fun `no line of the code is too long`() {
        codeOfEveryLook().forEach { code ->
            assertEquals(emptyList(), code.body.lines().filter { it.length > LONGEST_LINE })
        }
    }

    @Test
    fun `only a panel with blur names the library and imports it`() {
        val glass = recipeOf("> title: Night train", style = BlocksStyle.GLASS, palette = midnight)
        val withBlur = composeCodeOf(glass)
        val withoutBlur = composeCodeOf(glass.withNumber("blur", 0))
        val withoutPanel = composeCodeOf(recipeOf("title: Night train", style = BlocksStyle.GLASS, palette = midnight))

        assertTrue(withBlur.file.startsWith("// Blur: dev.chrisbanes.haze:haze-blur:"))
        assertTrue(withBlur.shown.startsWith("// Blur: dev.chrisbanes.haze:haze-blur:"))
        assertTrue(withBlur.imports.any { it.startsWith("dev.chrisbanes.haze") })
        listOf(withoutBlur, withoutPanel).forEach { code ->
            assertNull(code.library)
            assertFalse("haze" in code.file)
            assertTrue(code.file.startsWith("import "))
        }
    }

    @Test
    fun `the free room of a page is around a centered middle and below another one`() {
        val centered = composeCodeOf(recipeOf("title: Soup\nbig: 4\ntags: Warm")).body
        val fromTheTop = composeCodeOf(recipeOf("title: Soup\ntext: Stir it slowly.\ntags: Warm")).body

        assertEquals(2, centered.split("Spacer(Modifier.weight(1f))").size - 1)
        assertEquals(1, fromTheTop.split("Spacer(Modifier.weight(1f))").size - 1)
        assertContains(
            fromTheTop,
            "Column(Modifier.padding(top = 17.dp), verticalArrangement = Arrangement.spacedBy(33.dp)) {",
        )
    }

    @Test
    fun `a single component is as wide as its page and only as high as its content`() {
        val code = composeCodeOf(recipeOf("title: Soup\ntext: Stir it slowly.", type = ComponentType.CARD)).body

        assertContains(code, ".width(360.dp)")
        assertContains(code, "@Preview(widthDp = 360)")
        assertFalse("fillMaxSize" in code)
        assertFalse("verticalScroll" in code)
    }

    private fun codeOfEveryLook(): List<ComposeCode> {
        val kinds = BlockKind.entries.filter { it <= BlockKind.CHAT }
        return (0 until kinds.maxOf { it.looks.size }).flatMap { index ->
            val looks: Array<BlockLook> = kinds.map { it.looks[index % it.looks.size] }.toTypedArray()
            val lines = everyKind.lines()
            listOf(everyKind, lines.joinToString("\n") { "> $it" }).map { composeCodeOf(recipeOf(it, *looks)) }
        }
    }
}
