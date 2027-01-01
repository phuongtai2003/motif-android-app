package dev.taiphuong.motif.core.render.code

import dev.taiphuong.motif.core.render.code.compose.ComposeCode
import dev.taiphuong.motif.core.render.code.compose.composeCodeOf
import dev.taiphuong.motif.core.render.code.swiftui.swiftUiCodeOf
import dev.taiphuong.motif.core.render.readyMadeByTheme
import dev.taiphuong.motif.core.render.recipesInRandomLooks
import dev.taiphuong.motif.core.render.recipesWithLeastRoom
import dev.taiphuong.motif.core.render.templateFiles
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Test

private const val LONGEST_LINE = 120
private val quotedText = Regex(""""[^"\\]*(?:\\.[^"\\]*)*"""")
private val pairsOfBrackets = listOf('(' to ')', '{' to '}', '[' to ']')

class ExportOfDesignsTest {
    @Test
    fun `every ready-made design and every template has code`() {
        val readyMade = readyMadeByTheme.values.flatMap { recipesInRandomLooks(it) + recipesWithLeastRoom(it) }
        val recipes = readyMade + templateFiles.map { it.defaults }
        assertTrue(readyMade.isNotEmpty())

        val problems = recipes.flatMap { recipe ->
            composeCodeOf(recipe).problems().map { problem -> "${recipe.title}: $problem" }
        }
        assertEquals(emptyList(), problems)
    }

    @Test
    fun `every ready-made design with blocks to read alone has SwiftUI code`() {
        val recipes = readyMadeByTheme.values.flatMap { recipesInRandomLooks(it) + recipesWithLeastRoom(it) }
            .filter { checkNotNull(it.blocks).kinds.all(kindsToRead::contains) }
        assertTrue(recipes.isNotEmpty())

        val problems = recipes.flatMap { recipe ->
            swiftUiCodeOf(recipe).problemsInLines().map { problem -> "${recipe.title}: $problem" }
        }
        assertEquals(emptyList(), problems)
    }
}

private fun ComposeCode.problems(): List<String> {
    val code = body.replace(quotedText, "")
    val names = namesIn(code)
    val unused = imports.filterNot { it.endsWith(".getValue") || it.endsWith(".setValue") }
        .filterNot { it.substringAfterLast('.') in names }
    return unused.map { "unused $it" } + body.problemsInLines()
}

private fun String.problemsInLines(): List<String> {
    val code = replace(quotedText, "")
    val tooLong = lines().filter { it.length > LONGEST_LINE }
    val open = pairsOfBrackets.filter { (start, end) -> code.count { it == start } != code.count { it == end } }
    return tooLong.map { "too long $it" } + open.map { "brackets $it" }
}
