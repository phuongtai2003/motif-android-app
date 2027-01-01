package dev.taiphuong.motif.domain.generation.arrange

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.design.blocks.toLines
import dev.taiphuong.motif.domain.design.model.TokenSpec
import dev.taiphuong.motif.domain.design.model.sharedTokens
import dev.taiphuong.motif.domain.design.rule.blocks
import dev.taiphuong.motif.domain.generation.model.requestName
import dev.taiphuong.motif.domain.generation.rule.asOneLineWithoutQuotes

private const val FEWEST_PARTS_WITHOUT_ROWS = 2

internal val colorNames: List<String> = sharedTokens.filterValues { it == TokenSpec.Color }.keys.toList()

internal fun offeredKinds(type: ComponentType, parts: List<BlockKind>): List<BlockKind> {
    if (type != ComponentType.SCREEN) return type.blocks.main + type.blocks.others
    val kinds = buildList {
        add(BlockKind.HEADING)
        add(BlockKind.CAPTION)
        addAll(parts)
        if (parts.none { it.isToTouch }) add(BlockKind.BUTTON)
        if (parts.size < FEWEST_PARTS_WITHOUT_ROWS) add(BlockKind.LIST)
        if (BlockKind.BUTTON in this) add(BlockKind.SECOND_BUTTON)
    }
    return kinds.distinct()
}

internal fun buildArrangePrompt(
    request: ArrangeRequest,
    parts: List<BlockKind>,
    examples: List<ArrangeExample>,
): String = buildString {
    val task = "one ${promptNameOf(request.type)}: ${asOneLineWithoutQuotes(request.text)}"
    appendLine("You are a designer. Design $task")
    appendLine()
    appendLine(
        "You write it as short lines of text. Each line is one block: \"kind: value | value\". " +
            "The kinds you may use:",
    )
    offeredKinds(request.type, parts).forEach { appendLine(hintOf(it)) }
    appendLine()
    if (request.type == ComponentType.SCREEN) {
        appendLine("Write || between blocks to put them side by side. Start a line with > to put it on a panel.")
        appendLine()
    }
    appendLine(
        "${stepsOf(request, parts)} Show the thing itself, not a text about it. Say nothing twice. " +
            "Names, texts and numbers are invented, specific and agree with each other.",
    )
    appendLine()
    examples.forEach {
        appendLine(textOf(it, request.asksForColors))
        appendLine()
    }
    appendLine("Now design $task")
}

private fun stepsOf(request: ArrangeRequest, parts: List<BlockKind>): String {
    val name = "First write \"name:\", a short name."
    val colors = " Then \"colors:\", five colors #RRGGBB that fit the subject: " +
        "a calm background, panels, buttons, a second color and texts."
    val namedParts = if (parts.isEmpty()) "" else ", ${parts.joinToString(" and ") { it.lineKeys.first() }} among them"
    val hasOrder = request.type == ComponentType.SCREEN || request.type == ComponentType.CARD
    val order = if (hasOrder) ", the most important one first" else ""
    val blocks = " Then ${lineCountOf(request.type)} with the blocks$namedParts$order, then stop."
    return name + (if (request.asksForColors) colors else "") + blocks
}

internal fun textOf(example: ArrangeExample, showsColors: Boolean): String = buildList {
    add("Example, ${example.design.subject}:")
    add("name: ${example.design.title}")
    if (showsColors) add("colors: ${colorNames.joinToString(" ") { example.palette.colors.getValue(it).hex }}")
    addAll(example.design.blocks.toLines())
}.joinToString("\n")

private fun promptNameOf(type: ComponentType): String = when (type) {
    ComponentType.SCREEN -> "phone screen"
    ComponentType.INPUT -> "text field"
    ComponentType.NAVIGATION -> "navigation bar"
    else -> type.requestName
}

private fun lineCountOf(type: ComponentType): String = when (type) {
    ComponentType.SCREEN -> "6 to 9 lines"
    ComponentType.WIDGET, ComponentType.CARD -> "3 to 5 lines"
    ComponentType.BUTTON, ComponentType.TOGGLE, ComponentType.LOADER -> "1 or 2 lines"
    ComponentType.INPUT, ComponentType.DATE_PICKER -> "2 or 3 lines"
    ComponentType.NAVIGATION -> "1 line"
    ComponentType.LIST -> "4 to 6 lines, all rows of one kind,"
    ComponentType.CHART -> "2 to 4 lines, one of them the chart,"
    ComponentType.EMPTY_STATE -> "3 or 4 lines"
}

private fun hintOf(kind: BlockKind): String = when (kind) {
    BlockKind.HEADING -> "title: heading"

    BlockKind.TEXT -> "text: one or two sentences to read"

    BlockKind.CAPTION -> "label: small caption"

    BlockKind.BIG_VALUE -> "big: one number, time or word that matters most | caption"

    BlockKind.TWO_SIDES -> "versus: name | number | name | number"

    BlockKind.LINES ->
        "lines: Hold the light | until the morning | we are home   " +
            "(three lines of the song, poem or steps, in your own words)"

    BlockKind.PICTURE -> "art: one emoji, drawn large"

    BlockKind.LIST -> "item: emoji | title | detail | value   (one line for each row)"

    BlockKind.CHECKLIST -> "check: thing to do | done or open   (one line for each)"

    BlockKind.TABLE ->
        "cells: text | text | text   (one line for each row of a table, the first row names the columns)"

    BlockKind.TAGS -> "tags: word | word | word"

    BlockKind.CHAT -> "them: a message from the other person\nme: a message from me"

    BlockKind.BARS -> "bars: 4 to 7 numbers with spaces between"

    BlockKind.CURVE -> "curve: 6 to 9 numbers with spaces between"

    BlockKind.RING -> "ring: percent | caption"

    BlockKind.PROGRESS -> "progress: percent | left text | right text"

    BlockKind.PLAYER -> "player: percent | time now | time at the end"

    BlockKind.STARS -> "stars: a whole number from 1 to 5"

    BlockKind.BUTTON -> "button: main action"

    BlockKind.SECOND_BUTTON -> "link: second action"

    BlockKind.FIELD -> "input: what to type, such as Your email   (one line for each field)"

    BlockKind.SWITCH -> "switch: text | on or off"

    BlockKind.SLIDER -> "slider: text | percent"

    BlockKind.STEPPER -> "stepper: text | number"

    BlockKind.KEYS ->
        "keys: key | key | key   (3 or 4 keys on a line, one line for each row, until every key is there)"

    BlockKind.CHOICE -> "choice: word | word | word"

    BlockKind.CALENDAR -> "days: month | day that is picked"

    BlockKind.NAVIGATION -> "nav: emoji and word | emoji and word | emoji and word   (3 to 5)"

    BlockKind.LOADER -> "loader: what is happening"
}
