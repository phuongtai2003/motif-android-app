package dev.taiphuong.motif.domain.design.blocks

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TemplateManifest
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.model.placeholder
import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import dev.taiphuong.motif.domain.design.widget.sizesPrompt
import dev.taiphuong.motif.domain.design.widget.widgetPrompt
import kotlin.math.roundToInt

const val ARRANGED_TEMPLATE = "arranged"

val defaultTokens: Map<String, TokenValue> = linkedMapOf(
    "bg" to TokenValue.Color("#FFF4EC"),
    "surface" to TokenValue.Color("#FFFFFF"),
    "surfaceAlpha" to TokenValue.Number(100),
    "primary" to TokenValue.Color("#C8452B"),
    "accent" to TokenValue.Color("#F2A541"),
    "text" to TokenValue.Color("#2B1712"),
    "radius" to TokenValue.Number(20),
    "blur" to TokenValue.Number(0),
    "space" to TokenValue.Number(20),
    "borderWidth" to TokenValue.Number(0),
    "font" to TokenValue.Option("sans"),
    "pressEase" to TokenValue.Option("spring"),
    "pressDuration" to TokenValue.Number(220),
)

private val kindsToPress = setOf(
    BlockKind.CHECKLIST,
    BlockKind.PLAYER,
    BlockKind.STARS,
    BlockKind.BUTTON,
    BlockKind.SECOND_BUTTON,
    BlockKind.SWITCH,
    BlockKind.STEPPER,
    BlockKind.KEYS,
    BlockKind.CHOICE,
    BlockKind.CALENDAR,
    BlockKind.NAVIGATION,
)

private val looksInPanelColor = setOf(
    BlockLook.LIST_CARDS,
    BlockLook.CHAT_BUBBLES,
    BlockLook.SECOND_BUTTON_SOFT,
    BlockLook.FIELD_FILLED,
    BlockLook.KEYS_TILES,
    BlockLook.CHOICE_JOINED,
    BlockLook.CHOICE_CHIPS,
    BlockLook.CALENDAR_TILES,
    BlockLook.NAVIGATION_PILL,
    BlockLook.NAVIGATION_FLOATING,
)

suspend fun TemplateRepository.manifestOf(recipe: Recipe): TemplateManifest? =
    recipe.blocks?.toManifest(recipe.title) ?: template(recipe.template)

fun BlockArrangement.toManifest(title: String): TemplateManifest {
    val titleWithoutBraces = title.filterNot { it == '{' || it == '}' }
    val prompt = if (widget == null) promptOf(titleWithoutBraces) else widgetPrompt(titleWithoutBraces)
    return TemplateManifest(
        id = ARRANGED_TEMPLATE,
        type = type,
        component = type.componentName,
        styles = emptyList(),
        slots = emptyMap(),
        tokens = tokensIn(prompt),
        prompt = prompt,
        responsivePrompt = widget?.sizesPrompt() ?: responsivePrompt(),
    )
}

private val ComponentType.componentName: String
    get() = if (this == ComponentType.SCREEN) "phone screen" else name.lowercase().replace('_', ' ')

private fun tokensIn(prompt: String): Map<String, TokenValue> {
    val named = placeholder.findAll(prompt).map { it.groupValues[1] }.toSet()
    val used = if ("pressEase" in named) named + "pressDuration" else named
    return defaultTokens.filterKeys { it in used }
}

private fun BlockArrangement.promptOf(title: String): String {
    val article = if (type.componentName.first() in "aeiou") "an" else "a"
    return listOfNotNull(
        "Design $article ${type.componentName} ${quote(title)} on a {bg} background, " +
            "with {text} text in {font}.",
        "From top to bottom: ${rows.groupedByPanel().joinToString(" ", transform = ::sentenceOf)}",
        panelSentence(),
        "Everything has {space}, {radius} and {borderWidth}.",
        "What can be pressed has {pressEase}.".takeIf { kinds.any { it in kindsToPress } },
    ).joinToString(" ")
}

private fun BlockArrangement.sentenceOf(group: List<BlockRow>): String {
    val parts = group.map { row -> partOf(row) }
    val sentence = if (group.first().isOnPanel) "a panel with ${parts.joinToString(", then ")}" else parts.single()
    return "${sentence.replaceFirstChar(Char::uppercase)}."
}

private fun BlockArrangement.partOf(row: BlockRow): String {
    val sentences = row.blocks.map { it.sentence(lookOf(it.kind)) }
    return if (sentences.size == 1) sentences.single() else "side by side, ${sentences.joinToString(" and ")}"
}

private fun BlockArrangement.panelSentence(): String? = when {
    rows.any { it.isOnPanel } ->
        "Panels are {surface}, {surfaceAlpha}, with {blur} behind them. " +
            "Where they are see-through, a large {accent} circle and a large {primary} circle lie behind them."

    kinds.any { lookOf(it) in looksInPanelColor } ->
        "The panel color is {surface}, {surfaceAlpha}, with {blur} behind it."

    else -> null
}

private fun BlockArrangement.responsivePrompt(): String =
    if (hasTwoColumnsWhenWide) {
        "On screens that are wider than high, show the same parts in two columns side by side."
    } else {
        val width = pageSizeOf(type).width.roundToInt()
        "Keep the ${type.componentName} at most ${width}px wide and centered on larger screens."
    }
