package dev.taiphuong.motif.domain.practice.words

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.practice.model.Meaning

internal class GuessPhrase(
    val words: List<String>,
    val meanings: Set<Meaning>,
    val allowsWordsBetween: Boolean = false,
)

private class WordPairs(val meaning: Meaning, val first: String, val second: String)

private const val BIG = "big, huge, large, giant, enormous, oversized"
private const val VALUES = "number, digit, value, figure, price, temperature, score, time, type, " +
    "total, amount, countdown, timer"
private const val LINES = "border, outline, line, frame"

private val phrasesOfTypes = mapOf(
    ComponentType.SCREEN to "screen, page, app",
    ComponentType.WIDGET to "widget",
    ComponentType.CARD to "card, widget, tile",
    ComponentType.BUTTON to "button, pill button, cta",
    ComponentType.INPUT to
        "input, input field, text field, text box, field, search, search bar, search field, search box, " +
        "box to type in",
    ComponentType.TOGGLE to "toggle, switch, toggle switch",
    ComponentType.NAVIGATION to "navigation, navigation bar, nav bar, navbar, nav, tab, tab bar, bottom bar, " +
        "bottom menu, menu bar",
    ComponentType.LIST to "list",
    ComponentType.CHART to "chart, graph, diagram, bar chart, bar graph, line chart, line graph, ring chart, " +
        "circle chart",
    ComponentType.LOADER to "loader, spinner, loading screen, loading animation, loading, loading dots",
    ComponentType.DATE_PICKER to "calendar, date picker, day picker",
    ComponentType.EMPTY_STATE to "empty, empty state",
)

private val phrasesOfBlocks = mapOf(
    BlockKind.HEADING to "heading, headline, title, header",
    BlockKind.TEXT to "text, paragraph, sentence, story, description, quote, body text, short text, comment, note",
    BlockKind.CAPTION to "caption, subtitle, label, small text, badge, pill",
    BlockKind.TWO_SIDES to "versus, vs, against, scoreboard, score board, two sides",
    BlockKind.LINES to "lyrics, poem, verse, song lines, centered lines",
    BlockKind.PICTURE to "picture, image, illustration, icon, emoji, drawing, photo, artwork",
    BlockKind.LIST to "list, rows, row, item",
    BlockKind.CHECKLIST to "checklist, check list, to do, to do list, todo, todo list, ticks, tick, checkbox, " +
        "check box",
    BlockKind.TABLE to "table, columns",
    BlockKind.TAGS to "tag, chip, badge, label",
    BlockKind.CHAT to "chat, message, bubble, conversation",
    BlockKind.BARS to "bars, bar chart, bar graph, histogram",
    BlockKind.CURVE to "line chart, line graph, curve, graph",
    BlockKind.RING to "ring, donut, doughnut, circular progress, gauge, circle chart, ring chart",
    BlockKind.PROGRESS to "progress, progress bar, progress line, loading bar",
    BlockKind.PLAYER to "player, play, playback, audio, sound wave, waveform, music player, play button",
    BlockKind.STARS to "star, rating, star rating",
    BlockKind.BUTTON to "button, pill button, cta",
    BlockKind.SECOND_BUTTON to "link, second button, secondary button, text button, outline button, outlined button, " +
        "underlined, underlined text, underlined link",
    BlockKind.FIELD to "field, input, input field, text field, text box, textbox, search, search bar, search field, " +
        "search box, box to type in",
    BlockKind.SWITCH to "switch, toggle, toggle switch",
    BlockKind.SLIDER to "slider, knob",
    BlockKind.STEPPER to "stepper, counter, plus, minus",
    BlockKind.KEYS to "keys, keypad, key pad, keyboard, number pad, dial pad",
    BlockKind.CHOICE to "choice, option, radio, radio button, chip, segmented, choose, select, picker, answers, " +
        "switcher",
    BlockKind.CALENDAR to "calendar, month, month view",
    BlockKind.NAVIGATION to
        "navigation, navigation bar, nav bar, navbar, nav, tab, tab bar, bottom bar, bottom menu, " +
        "menu bar",
    BlockKind.LOADER to "loader, spinner, loading, loading dots, dots",
)

private val phrasesOfLook = mapOf(
    Meaning.Font("sans") to "sans, sans serif",
    Meaning.Font("serif") to
        "serif, book font, book letters, classic font, elegant font, newspaper font, old style font",
    Meaning.Font("mono") to
        "mono, mono font, monospace, monospaced, monospace font, typewriter, terminal, code font, " +
        "coding font",
    Meaning.Corners.ROUND to "rounded, rounder, soft corner, pill shape, pill shaped, pill button",
    Meaning.Corners.SHARP to "sharp, angular, no rounding, not rounded, no rounded corner, no round corner, " +
        "without rounded corner, without round corner",
    Meaning.Space.TIGHT to "tight, compact, dense, little space, narrow spacing",
    Meaning.Space.COMFORTABLE to "comfortable",
    Meaning.Space.AIRY to
        "airy, spacious, roomy, generous, lots of space, lots of room, room between, lots of white space, " +
        "white space, whitespace, breathing room, wide spacing, loose",
    Meaning.Border.ANY to "border, bordered, outline, outlined, frame, framed",
    Meaning.SeeThrough to "glass, glassy, frosted, blur, blurry, blurred, transparent, translucent, see through, " +
        "almost solid",
)

private val pairsWithWordsBetween = listOf(
    WordPairs(Meaning.Block(BlockKind.BIG_VALUE), BIG, VALUES),
    WordPairs(Meaning.Block(BlockKind.BIG_VALUE), VALUES, BIG),
    WordPairs(Meaning.Corners.ROUND, "round", "corner, edge, panel, card, box"),
    WordPairs(Meaning.Corners.ROUND, "corner, edge", "round"),
    WordPairs(Meaning.Corners.SHARP, "square, squared, hard", "corner, edge"),
    WordPairs(Meaning.Corners.SHARP, "corner, edge", "square, sharp"),
    WordPairs(Meaning.Space.COMFORTABLE, "medium, normal", "spacing, padding"),
    WordPairs(Meaning.Border.THIN, "thin, hairline, fine, subtle, slim, delicate", LINES),
    WordPairs(Meaning.Border.THICK, "thick, bold, heavy, strong, fat, chunky", LINES),
    WordPairs(Meaning.Border.NONE, "no, without", "border, outline"),
    WordPairs(Meaning.LightPage, "light, bright", "mode, theme, background, screen, page"),
)

internal val guessPhrases: List<GuessPhrase> =
    (fixedPhrases() + phrasesWithWordsBetween()).sortedByDescending { it.words.size }

private fun fixedPhrases(): List<GuessPhrase> {
    val phrasesByMeaning: Map<Meaning, String> =
        phrasesOfTypes.mapKeys { Meaning.Type(it.key) } +
            phrasesOfBlocks.mapKeys { Meaning.Block(it.key) } +
            phrasesOfLook +
            (Meaning.QuoteOfWidget to "quote")
    return phrasesByMeaning
        .flatMap { (meaning, phrases) -> phrases.split(", ").map { it to meaning } }
        .groupBy({ (phrase, _) -> phrase }, { (_, meaning) -> meaning })
        .map { (phrase, meanings) -> GuessPhrase(phrase.split(" "), meanings.toSet()) }
}

private fun phrasesWithWordsBetween(): List<GuessPhrase> = pairsWithWordsBetween.flatMap { pairs ->
    pairs.first.split(", ").flatMap { first ->
        pairs.second.split(", ").map { second ->
            GuessPhrase(listOf(first, second), setOf(pairs.meaning), allowsWordsBetween = true)
        }
    }
}
