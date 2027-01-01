package dev.taiphuong.motif.domain.generation.remix

import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.generation.rule.asOneLineWithoutQuotes

internal fun buildRemixPrompt(wish: String, tokens: Map<String, TokenValue>): String {
    val words = asOneLineWithoutQuotes(wish)
    val meaning = RemixWish.entries.find { it.words.equals(words, ignoreCase = true) }?.meaning
    val look = listOfNotNull("The look today: ${lookOf(tokens)}.", meaning).joinToString("\n")
    return """
You are a designer. A UI design has to become: $words
Its parts and texts stay. Only its look changes.

$look

Reply with "idea:", a few words about the new look. Then write only the lines that this wish changes, each one once:
corners: a number from 0 sharp to 40 round
space: a number from 8 tight to 32 airy
border: a number from 0 none to 4 thick
font: sans, serif or mono
colors: five colors #RRGGBB for background, panels, buttons, second color and text, in this order

Example for the wish "spooky":
idea: violet night and pumpkin light
corners: 4
colors: #120F1A #241D33 #FF7A1A #7C4DFF #F3EEFF

Example for the wish "thicker border":
idea: only a thicker border
border: 4

Now the wish is "$words". Write the lines for a design that is clearly $words:
""".removePrefix("\n")
}

private fun lookOf(tokens: Map<String, TokenValue>): String =
    remixedTokens.mapNotNull { name -> tokens[name]?.let { phraseOf(name, it) } }.joinToString(", ")

private fun phraseOf(name: String, value: TokenValue): String = when (value) {
    is TokenValue.Color -> "${value.hex} ${namesOfColors.getValue(name)}"
    is TokenValue.Number -> "${namesOfNumbers.getValue(name)} ${value.value} of ${limits.getValue(name).last}"
    is TokenValue.Option -> "${value.name} font"
}

private val namesOfColors = mapOf(
    "bg" to "background",
    "surface" to "panels",
    "primary" to "buttons",
    "accent" to "as second color",
    "text" to "text",
)

private val namesOfNumbers = mapOf("radius" to "corners", "space" to "space", "borderWidth" to "border")
