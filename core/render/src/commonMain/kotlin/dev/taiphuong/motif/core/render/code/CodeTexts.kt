package dev.taiphuong.motif.core.render.code

import androidx.compose.ui.unit.Dp
import kotlin.math.roundToInt

private const val NAME_WITHOUT_LETTERS = "MotifDesign"
private const val LONGEST_LINE = 120

private val quotedTextOrWord = Regex(""""[^"\\]*(?:\\.[^"\\]*)*"|[\p{L}_][\p{L}\p{Nd}_]*""")

private val call = Regex("""( *)(\w+)\((.+)\)""")
private val argument = Regex("""(?:"[^"\\]*(?:\\.[^"\\]*)*"|[^,"])+""")

internal fun kotlinText(text: String): String {
    val escaped = text
        .replace("\\", "\\\\")
        .replace("\"", "\\\"")
        .replace("$", "\\$")
        .replace("\n", "\\n")
        .replace("\r", "\\r")
        .replace("\t", "\\t")
    return "\"$escaped\""
}

internal fun functionNameOf(title: String, takenNames: Set<String>): String {
    val words = title.map { if (it.isLetterOrDigit()) it else ' ' }.joinToString("").split(' ')
    val name = words.joinToString("") { word -> word.replaceFirstChar(Char::uppercaseChar) }
    return when {
        name.firstOrNull()?.isLetter() != true -> NAME_WITHOUT_LETTERS
        name in takenNames -> "${name}Design"
        else -> name
    }
}

internal fun wordsIn(code: String): List<MatchResult> =
    quotedTextOrWord.findAll(code).filterNot { it.isQuotedText() }.toList()

internal fun namesIn(code: String): Set<String> = wordsIn(code).map { it.value }.toSet()

internal fun String.replaceWords(newWord: (String) -> String): String =
    quotedTextOrWord.replace(this) { if (it.isQuotedText()) it.value else newWord(it.value) }

private fun MatchResult.isQuotedText(): Boolean = value.startsWith('"')

internal fun Dp.code(): String = "${value.code()}.dp"

internal fun Float.code(): String = ((this * 10).roundToInt() / 10f).toString().removeSuffix(".0")

internal fun List<String>.indented(): List<String> = map { "    $it" }

internal fun linesInside(call: String, content: List<String>): List<String> =
    linesInside(listOf(call), content)

internal fun linesInside(call: List<String>, content: List<String>): List<String> =
    call.dropLast(1) + "${call.last()} {" + content.indented() + "}"

internal fun callInShortLines(line: String): List<String> {
    val parts = call.matchEntire(line)
    if (line.length <= LONGEST_LINE || parts == null) return listOf(line)
    val (indent, name, arguments) = parts.destructured
    val argumentLines = argument.findAll(arguments).map { "$indent    ${it.value.trim()}," }
    return listOf("$indent$name(") + argumentLines + "$indent)"
}
