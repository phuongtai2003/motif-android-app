package dev.taiphuong.motif.domain.practice.reading

import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.generation.rule.asOneLineWithoutQuotes

internal val wordsOfBlocks = mapOf(
    BlockKind.HEADING to "heading",
    BlockKind.TEXT to "text",
    BlockKind.CAPTION to "caption",
    BlockKind.BIG_VALUE to "big number",
    BlockKind.TWO_SIDES to "two sides",
    BlockKind.LINES to "song lines",
    BlockKind.PICTURE to "picture",
    BlockKind.LIST to "list",
    BlockKind.CHECKLIST to "checklist",
    BlockKind.TABLE to "table",
    BlockKind.TAGS to "tags",
    BlockKind.CHAT to "chat",
    BlockKind.BARS to "bar chart",
    BlockKind.CURVE to "line chart",
    BlockKind.RING to "ring",
    BlockKind.PROGRESS to "progress bar",
    BlockKind.PLAYER to "play button",
    BlockKind.STARS to "stars",
    BlockKind.BUTTON to "button",
    BlockKind.SECOND_BUTTON to "text button",
    BlockKind.FIELD to "text field",
    BlockKind.SWITCH to "switch",
    BlockKind.SLIDER to "slider",
    BlockKind.STEPPER to "stepper",
    BlockKind.KEYS to "keypad",
    BlockKind.CHOICE to "choices",
    BlockKind.CALENDAR to "calendar",
    BlockKind.NAVIGATION to "menu bar",
    BlockKind.LOADER to "loading dots",
)

internal fun buildGuessPrompt(guess: String): String {
    val words = asOneLineWithoutQuotes(guess)
    return """
Read how someone describes a UI design: "$words"

Answer with these five lines. Copy the words of the description exactly, in their own language, then "=" and what they mean. Write "not said" when the description does not say it. Never guess.
type: screen, widget, card, button, input, toggle, navigation, list, chart, loader, date picker or empty state
colors: the words of each color = its #RRGGBB
font: the words about the letters = serif, sans or mono
shape: the words about the shape = sharp corners, round corners, tight space, airy space, thin border or thick border
parts: the words of each part = one of this list: ${wordsOfBlocks.values.joinToString(", ")}

Example. "sushi prices on a dark red page, letters like on an old typewriter, thin lines around everything"
type: page = screen
colors: dark red = #7F1D1D
font: letters like on an old typewriter = mono
shape: thin lines around everything = thin border
parts: prices = list

Example. "nút màu xanh lá, chữ trắng"
type: nút = button
colors: xanh lá = #22C55E; trắng = #FFFFFF
font: not said
shape: not said
parts: nút = button

Now read: "$words"
""".removePrefix("\n")
}
