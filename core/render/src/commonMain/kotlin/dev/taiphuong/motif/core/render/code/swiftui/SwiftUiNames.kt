package dev.taiphuong.motif.core.render.code.swiftui

import dev.taiphuong.motif.core.render.code.LONGEST_LINE
import dev.taiphuong.motif.core.render.code.argumentsIn
import dev.taiphuong.motif.core.render.code.escaped
import dev.taiphuong.motif.core.render.code.linesInside
import dev.taiphuong.motif.core.render.code.nameInCode
import dev.taiphuong.motif.domain.design.blocks.Block

private const val UI_KIT_PREFIX = "UI"
private val takenNames = setOf(
    "AnyView",
    "ContentUnavailableView",
    "ContentView",
    "EmptyView",
    "EquatableView",
    "NavigationSplitView",
    "NavigationView",
    "ProgressView",
    "ScrollView",
    "SubscriptionView",
    "TabView",
    "TimelineView",
    "TupleView",
)
private val brackets = Regex("""( *)([^"(\[]*[(\[])(.+)([)\]],?(?: \{\})?)""")

internal fun swiftText(text: String): String = "\"${escaped(text)}\""

internal fun viewNameOf(title: String): String {
    val name = nameInCode(title)
    val isTaken = name.startsWith(UI_KIT_PREFIX) || "${name}View" in takenNames
    return if (isTaken) "${name}DesignView" else "${name}View"
}

internal fun Block.text(index: Int): String = swiftText(value(index))

internal fun swiftArray(texts: List<String>): String = "[${texts.joinToString { swiftText(it) }}]"

internal fun linesInStack(lines: List<String>, gap: Int): List<String> =
    if (lines.size == 1) lines else linesInside("VStack(spacing: $gap)", lines)

internal fun inShortLines(line: String): List<String> {
    val parts = brackets.matchEntire(line)
    if (line.length <= LONGEST_LINE || parts == null) return listOf(line)
    val (indent, start, arguments, end) = parts.destructured
    val argumentLines = argumentsIn(arguments).map { "$indent    $it" }
    val withCommas = argumentLines.dropLast(1).map { "$it," } + argumentLines.last()
    return listOf(indent + start) + withCommas.flatMap(::inShortLines) + (indent + end)
}
