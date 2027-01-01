package dev.taiphuong.motif.core.render.code

import dev.taiphuong.motif.core.render.code.compose.ComposeCode
import dev.taiphuong.motif.core.render.code.compose.composeCodeOf
import dev.taiphuong.motif.core.render.code.swiftui.swiftUiCodeOf
import dev.taiphuong.motif.core.render.readyMadeByTheme
import dev.taiphuong.motif.core.render.recipesInRandomLooks
import dev.taiphuong.motif.core.render.recipesWithLeastRoom
import dev.taiphuong.motif.core.render.templateFiles
import dev.taiphuong.motif.domain.design.model.Recipe
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Test

private const val LONGEST_LINE = 120
private val quotedText = Regex(""""[^"\\]*(?:\\.[^"\\]*)*"""")
private val pairsOfBrackets = listOf('(' to ')', '{' to '}', '[' to ']')

private val readyMade = readyMadeByTheme.values.flatMap { recipesInRandomLooks(it) + recipesWithLeastRoom(it) }

class ExportOfDesignsTest {
    @Test
    fun `every ready-made design and every template has Compose code`() {
        assertEquals(emptyList(), problemsOfAllDesigns { composeCodeOf(it).problems() })
    }

    @Test
    fun `every ready-made design and every template has SwiftUI code`() {
        assertEquals(emptyList(), problemsOfAllDesigns { swiftUiCodeOf(it).problemsInLines() })
    }

    private fun problemsOfAllDesigns(problemsOf: (Recipe) -> List<String>): List<String> {
        assertTrue(readyMade.isNotEmpty())
        val recipes = readyMade + templateFiles.map { it.defaults }
        return recipes.flatMap { recipe -> problemsOf(recipe).map { problem -> "${recipe.title}: $problem" } }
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
