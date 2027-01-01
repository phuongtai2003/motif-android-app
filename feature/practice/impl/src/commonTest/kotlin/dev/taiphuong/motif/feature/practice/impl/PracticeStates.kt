package dev.taiphuong.motif.feature.practice.impl

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.testing.fixture.slowMonth
import dev.taiphuong.motif.domain.design.blocks.ARRANGED_TEMPLATE
import dev.taiphuong.motif.domain.design.blocks.readBlocks
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.prompt.DetailKind
import dev.taiphuong.motif.domain.design.prompt.PromptDetail
import dev.taiphuong.motif.domain.practice.model.CheckedGuess
import dev.taiphuong.motif.domain.practice.model.GuessResult
import dev.taiphuong.motif.domain.practice.model.PastGuesses

private val soupDetails = listOf(
    PromptDetail(DetailKind.TYPE, "screen"),
    PromptDetail(DetailKind.BACKGROUND, "cream background"),
    PromptDetail(DetailKind.PANELS, "white panels"),
    PromptDetail(DetailKind.MAIN_COLOR, "red main color"),
    PromptDetail(DetailKind.SECOND_COLOR, "bright orange second color"),
    PromptDetail(DetailKind.TEXT_COLOR, "dark brown text"),
    PromptDetail(DetailKind.CORNERS, "slightly rounded corners"),
    PromptDetail(DetailKind.SPACE, "generous padding"),
    PromptDetail(DetailKind.BORDER, "hairline border"),
    PromptDetail(DetailKind.FONT, "clean sans-serif font"),
    PromptDetail(DetailKind.PART, "heading"),
    PromptDetail(DetailKind.PART, "picture"),
    PromptDetail(DetailKind.PART, "list"),
    PromptDetail(DetailKind.PART, "stepper"),
    PromptDetail(DetailKind.PART, "button"),
)

private val cardDetails = listOf(
    PromptDetail(DetailKind.TYPE, "card"),
    PromptDetail(DetailKind.BACKGROUND, "cream background"),
    PromptDetail(DetailKind.PANELS, "cream panels"),
    PromptDetail(DetailKind.MAIN_COLOR, "deep lime main color"),
    PromptDetail(DetailKind.SECOND_COLOR, "orange second color"),
    PromptDetail(DetailKind.TEXT_COLOR, "dark brown text"),
    PromptDetail(DetailKind.CORNERS, "slightly rounded corners"),
    PromptDetail(DetailKind.SPACE, "comfortable padding"),
    PromptDetail(DetailKind.BORDER, "thin border"),
    PromptDetail(DetailKind.FONT, "monospace font"),
    PromptDetail(DetailKind.PART, "heading"),
    PromptDetail(DetailKind.PART, "text"),
    PromptDetail(DetailKind.PART, "tags"),
    PromptDetail(DetailKind.PART, "button"),
)

private val namedOfSoup = setOf("screen", "cream background", "red main color", "picture", "list", "button")

private val past = PastGuesses(
    count = 10,
    averagePercent = 48,
    oftenLeftOut = listOf(DetailKind.FONT, DetailKind.CORNERS, DetailKind.SPACE),
)

private val seedBlocks = """
    title: Swap seeds on the bench
    text: Take one, leave one. The beans are from 1998 and still keen.
    tags: Beans | Dill | Mystery
    button: I bring dill
""".trimIndent()

internal val seedCard = Design(
    id = DesignId(2),
    recipe = Recipe(
        template = ARRANGED_TEMPLATE,
        title = "Seed Swap",
        slots = emptyMap(),
        tokens = previewDesign.recipe.tokens + mapOf(
            "bg" to TokenValue.Color("#EFE8DC"),
            "surface" to TokenValue.Color("#FBF7EF"),
            "primary" to TokenValue.Color("#6B7A3A"),
            "accent" to TokenValue.Color("#B5653A"),
            "text" to TokenValue.Color("#2A2418"),
            "radius" to TokenValue.Number(12),
            "space" to TokenValue.Number(19),
            "borderWidth" to TokenValue.Number(2),
            "font" to TokenValue.Option("mono"),
        ),
        tags = listOf("calm"),
        blocks = readBlocks(seedBlocks, ComponentType.CARD),
    ),
)

internal val monthWidget = Design(DesignId(3), slowMonth)

internal val soupChecked = CheckedGuess(
    result = soupDetails.partition { it.text in namedOfSoup }.let { (found, missed) -> GuessResult(found, missed) },
    past = past,
    isStored = true,
)

internal val soupResult = previewGuess.copy(checked = soupChecked)

internal val nothingFound = previewGuess.copy(
    text = "Something nice about food",
    checked = CheckedGuess(GuessResult(found = emptyList(), missed = soupDetails), past, isStored = true),
)

internal val everythingFound = PracticeUiState(
    design = seedCard,
    text = "Cream card with a thin border and a typewriter font. A headline, a short text, three little tags and an " +
        "olive green button. Slightly rounded corners, comfortable padding, dark brown text, orange accents",
    checked = CheckedGuess(GuessResult(found = cardDetails, missed = emptyList()), past, isStored = true),
    isLoading = false,
)
