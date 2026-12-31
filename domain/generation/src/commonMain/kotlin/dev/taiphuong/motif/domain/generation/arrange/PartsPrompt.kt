package dev.taiphuong.motif.domain.generation.arrange

import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.generation.rule.asOneLineWithoutQuotes

private const val MOST_PARTS = 5

private val partsToLookAt = mapOf(
    BlockKind.BIG_VALUE to "one huge number, time or word",
    BlockKind.TWO_SIDES to "two sides with a number each",
    BlockKind.PICTURE to "one large picture",
    BlockKind.LIST to "rows with picture, title, detail and value",
    BlockKind.CHECKLIST to "things to tick off",
    BlockKind.TABLE to "a table with columns",
    BlockKind.LINES to "words of a song, a poem or steps",
    BlockKind.TEXT to "a paragraph to read",
    BlockKind.BARS to "a bar chart",
    BlockKind.CURVE to "a line chart",
    BlockKind.RING to "a circle with a percentage",
    BlockKind.PROGRESS to "how far something is",
    BlockKind.CHAT to "messages between two people",
    BlockKind.TAGS to "a few short words",
    BlockKind.STARS to "a rating",
)

private val partsToTouch = mapOf(
    BlockKind.KEYS to "a grid of keys, with digits, letters or words",
    BlockKind.PLAYER to "play and pause",
    BlockKind.CHOICE to "pick one of a few words",
    BlockKind.STEPPER to "a number with minus and plus",
    BlockKind.CALENDAR to "a calendar",
    BlockKind.FIELD to "a field to type in",
    BlockKind.SWITCH to "on or off",
    BlockKind.SLIDER to "set a level",
    BlockKind.BUTTON to "one main action",
)

private val word = Regex("[a-z]+")

private val partsExamples = """
    Screen: remote control for the TV
    Look: item. Touch: keys, slider
    Screen: the tide at a small beach
    Look: big, curve, item. Touch: switch
    Screen: a quiz question about whales
    Look: art, text, progress. Touch: choice
    Screen: things to pack for the lake
    Look: check, progress. Touch: input
    Screen: tickets for the opera tonight
    Look: cells, art, big. Touch: button
    Screen: my running week
    Look: bars, big, item. Touch: none
""".trimIndent()

internal val BlockKind.isToTouch: Boolean get() = this in partsToTouch

internal fun buildPartsPrompt(text: String): String = buildString {
    appendLine(
        "What is on a phone screen? Pick 2 or 3 parts to look at and 0 to 2 parts to touch, " +
            "the most important one first. Pick only what this exact screen is about.",
    )
    appendLine()
    appendLine("Parts to look at:")
    partsToLookAt.forEach { (kind, meaning) -> appendLine("${kind.partName}: $meaning") }
    appendLine("Parts to touch:")
    partsToTouch.forEach { (kind, meaning) -> appendLine("${kind.partName}: $meaning") }
    appendLine()
    appendLine(partsExamples)
    appendLine("Screen: ${asOneLineWithoutQuotes(text)}")
}

internal fun readParts(reply: String): List<BlockKind> {
    val kindsByName = (partsToLookAt.keys + partsToTouch.keys).associateBy { it.partName }
    val parts = word.findAll(reply.trim().substringBefore("\n\n").lowercase())
        .mapNotNull { kindsByName[it.value] }
        .distinct()
        .take(MOST_PARTS)
        .toList()
    return if (BlockKind.FIELD in parts) (parts + BlockKind.BUTTON).distinct() else parts
}

private val BlockKind.partName: String get() = if (this == BlockKind.CHAT) "chat" else lineKeys.first()
