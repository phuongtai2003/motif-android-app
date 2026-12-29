package dev.taiphuong.motif.data.design

import dev.taiphuong.motif.data.design.mapper.parseThemeTexts
import dev.taiphuong.motif.domain.design.model.ThemeTexts
import java.io.File
import kotlin.test.assertEquals
import org.junit.Test

private typealias TextSet = Map<String, String>

class ThemeTextsDocumentTest {
    private val savedFile = File("../../docs/theme-texts.md")
    private val newFile = File("build/theme-texts.md")

    private val intro = """
        # Theme texts

        The texts and the words that Motif puts into new designs. Each row has a name: row 3 under "travel" is "travel 3", as on the sheets that show the texts on their templates. Title, Body and Action belong to the sample card, Label and Secondary to the two buttons. The card and the buttons never show together.

        A test in `:data:design` keeps this file equal to what the app has. Don't edit it by hand: change `data/design/assets/theme-texts.json` and copy the new file that the test writes.
    """.trimIndent()

    @Test
    fun `docs theme-texts holds a numbered row for every set and all words`() {
        val expected = documentOf(parseThemeTexts(THEME_TEXTS_JSON))
        val saved = if (savedFile.exists()) savedFile.readText() else ""

        if (saved != expected) newFile.apply { parentFile!!.mkdirs() }.writeText(expected)

        assertEquals(
            expected,
            saved,
            "docs/theme-texts.md is out of date. Read the new texts, then run this in the project folder: " +
                "cp data/design/build/theme-texts.md docs/theme-texts.md",
        )
    }

    private fun documentOf(texts: ThemeTexts): String {
        val templatesOfOneTheme = texts.themes.flatMap { it.sets.keys }
            .groupingBy { it }.eachCount()
            .filterValues { it == 1 }.keys
        val themes = texts.themes.map { theme ->
            section(theme.name, setTable((theme.sets - templatesOfOneTheme).values))
        }
        val componentNames = readManifests().associate { it.id to it.component }
        val templates = texts.themes.flatMap { it.sets.entries }
            .filter { it.key in templatesOfOneTheme }
            .map { (template, sets) -> section(componentNames.getValue(template), setTable(listOf(sets))) }
        val words = listOf(
            section("First word of a name", wordTable("Tone", texts.toneWords)),
            section("Second word of a name", wordTable("Theme", texts.themes.associate { it.name to it.words })),
        )
        return (listOf(intro) + themes + templates + words).joinToString("\n\n", postfix = "\n")
    }

    private fun section(heading: String, table: String) = "## $heading\n\n$table"

    private fun setTable(setsOfTemplates: Collection<List<TextSet>>): String {
        val columns = setsOfTemplates.flatMap { it.first().keys }.map { it.replaceFirstChar(Char::uppercase) }
        val rows = List(setsOfTemplates.maxOf { it.size }) { index ->
            listOf("${index + 1}") + setsOfTemplates.flatMap { it[index].values }
        }
        return table(listOf("#") + columns, rows)
    }

    private fun wordTable(owner: String, words: Map<String, List<String>>): String =
        table(listOf(owner, "Words"), words.map { (name, wordsOfName) -> listOf(name, wordsOfName.joinToString()) })

    private fun table(header: List<String>, rows: List<List<String>>): String =
        (listOf(header, header.map { "---" }) + rows).joinToString("\n") { it.joinToString(" | ", "| ", " |") }
}
