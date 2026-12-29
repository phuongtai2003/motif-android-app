package dev.taiphuong.motif.architecture

import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Test

private const val FEED = "feature/feed/impl/src/commonMain/kotlin/dev/taiphuong/motif/feature/feed/impl"

class PreviewRulesTest {
    private val sources = readAll(productionCodeFiles)

    @Test
    fun `the rule finds the screens that the entries and MotifApp call`() {
        val screens = screensOf(sources)

        assertTrue(screens.containsAll(listOf("Feed", "AddToCollection", "DatabaseError")), "Found only $screens")
    }

    @Test
    fun `each screen has a preview beside it that draws its content`() {
        assertEquals(
            emptyList(),
            screensWithoutPreview(sources),
            "Put an XxxPreview.kt beside the XxxScreen.kt, with a @Preview that draws XxxContent.",
        )
    }

    @Test
    fun `a screen without a preview and one whose preview draws something else or lies elsewhere are found`() {
        val files = mapOf(
            "$FEED/navigation/PlantedEntry.kt" to
                "NoneScreen(a)\nWrongContent(a)\nAwaySheet(a)\nPlainScreen()\nGoodScreen(a)",
            "$FEED/NoneScreen.kt" to "internal fun NoneScreen() {}",
            "$FEED/WrongContent.kt" to "internal fun WrongContent() {}",
            "$FEED/WrongPreview.kt" to "@Preview\nfun WrongPreview() { OtherContent() }",
            "$FEED/AwaySheet.kt" to "internal fun AwaySheet() {}",
            "$FEED/component/AwayPreview.kt" to "@Preview\nfun AwayPreview() { AwayContent() }",
            "$FEED/PlainScreen.kt" to "internal fun PlainScreen() {}",
            "$FEED/PlainPreview.kt" to "fun PlainPreview() { PlainContent() }",
            "$FEED/GoodScreen.kt" to "internal fun GoodScreen() {}",
            "$FEED/GoodPreview.kt" to "@Preview(widthDp = 412)\nfun GoodPreview() { GoodContent(state) }",
        )

        assertEquals(listOf("None", "Wrong", "Away", "Plain"), screensWithoutPreview(files))
    }

    private fun screensOf(files: Map<String, String>): List<String> {
        val callerOfScreens = Regex(""".+/(\w+Entry(\.(android|ios))?|MotifApp)\.kt""")
        val screenCall = Regex("""\b([A-Z]\w*?)(?:Screen|Content|Sheet)\(""")
        return files.filterKeys(callerOfScreens::matches).values
            .flatMap { text -> screenCall.findAll(text).map { it.groupValues[1] } }
            .distinct()
    }

    private fun screensWithoutPreview(files: Map<String, String>): List<String> =
        screensOf(files).filterNot { hasPreview(it, files) }

    private fun hasPreview(screen: String, files: Map<String, String>): Boolean {
        val declaration = Regex("""\bfun $screen(Screen|Content|Sheet)\(""")
        val content = Regex("""\b${screen}Content\(""")
        return filesThatName(declaration, files)
            .mapNotNull { files[it.substringBeforeLast('/') + "/${screen}Preview.kt"] }
            .any { "@Preview" in it && content.containsMatchIn(it) }
    }
}
