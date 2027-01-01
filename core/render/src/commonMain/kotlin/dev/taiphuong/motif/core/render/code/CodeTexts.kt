package dev.taiphuong.motif.core.render.code

import kotlin.math.roundToInt

private const val NAME_WITHOUT_LETTERS = "MotifDesign"
internal const val LONGEST_LINE = 120

private const val QUOTED_TEXT = """"[^"\\]*(?:\\.[^"\\]*)*""""
private val quotedTextOrWord = Regex("""$QUOTED_TEXT|[\p{L}_][\p{L}\p{Nd}_]*""")
private val argument =
    Regex("""(?:$QUOTED_TEXT|\[(?:$QUOTED_TEXT|[^\]"])*\]|\((?:$QUOTED_TEXT|[^)"])*\)|[^,"\[(])+""")

internal fun escaped(text: String): String = text
    .replace("\\", "\\\\")
    .replace("\"", "\\\"")
    .replace("\n", "\\n")
    .replace("\r", "\\r")
    .replace("\t", "\\t")

internal fun nameInCode(title: String): String {
    val words = title.map { if (it.isLetterOrDigit()) it else ' ' }.joinToString("").split(' ')
    val name = words.joinToString("") { word -> word.replaceFirstChar(Char::uppercaseChar) }
    return if (name.firstOrNull()?.isLetter() == true) name else NAME_WITHOUT_LETTERS
}

internal fun wordsIn(code: String): List<MatchResult> =
    quotedTextOrWord.findAll(code).filterNot { it.isQuotedText() }.toList()

internal fun namesIn(code: String): Set<String> = wordsIn(code).map { it.value }.toSet()

internal fun String.replaceWords(newWord: (String) -> String): String =
    quotedTextOrWord.replace(this) { if (it.isQuotedText()) it.value else newWord(it.value) }

private fun MatchResult.isQuotedText(): Boolean = value.startsWith('"')

internal fun Float.inTenths(): String = ((this * 10).roundToInt() / 10f).toString().removeSuffix(".0")

internal fun Float.inHundredths(): String = ((this * 100).roundToInt() / 100f).toString()

internal fun argumentsIn(text: String): List<String> = argument.findAll(text).map { it.value.trim() }.toList()

internal fun List<String>.indented(): List<String> = map { "    $it" }

internal fun linesInside(call: String, content: List<String>): List<String> =
    linesInside(listOf(call), content)

internal fun linesInside(call: List<String>, content: List<String>): List<String> =
    call.dropLast(1) + "${call.last()} {" + content.indented() + "}"
