package dev.taiphuong.motif.core.render.code.compose

import dev.taiphuong.motif.core.render.code.LONGEST_LINE
import dev.taiphuong.motif.core.render.code.argumentsIn
import dev.taiphuong.motif.core.render.code.linesInside
import dev.taiphuong.motif.core.render.code.nameInCode
import dev.taiphuong.motif.domain.design.blocks.Block

private val call = Regex("""( *)(\w+)\((.+)\)""")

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
    val name = nameInCode(title)
    return if (name in takenNames) "${name}Design" else name
}

internal fun Block.text(index: Int): String = kotlinText(value(index))

internal fun Block.texts(): String = lines.first().joinToString { kotlinText(it) }

internal fun linesInColumn(lines: List<String>, gap: Int): List<String> = when {
    lines.size == 1 -> lines
    gap == 0 -> linesInside("Column", lines)
    else -> linesInside("Column(verticalArrangement = Arrangement.spacedBy($gap.dp))", lines)
}

internal fun callInShortLines(line: String): List<String> {
    val parts = call.matchEntire(line)
    if (line.length <= LONGEST_LINE || parts == null) return listOf(line)
    val (indent, name, arguments) = parts.destructured
    val argumentLines = argumentsIn(arguments).map { "$indent    $it," }
    return listOf("$indent$name(") + argumentLines + "$indent)"
}
