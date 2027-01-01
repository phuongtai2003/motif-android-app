package dev.taiphuong.motif.feature.create.impl

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.ui.DesignCell
import dev.taiphuong.motif.domain.design.blocks.ARRANGED_TEMPLATE
import dev.taiphuong.motif.domain.design.blocks.defaultTokens
import dev.taiphuong.motif.domain.design.blocks.readBlocks
import dev.taiphuong.motif.domain.design.model.DesignWishes
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.design.widget.readWidget

private val loginLines = """
    label: Welcome to Green Haven
    title: Cultivate Your Calm
    text: Discover rare and vibrant plants, all curated for your home sanctuary.
    input: Username
    input: Password
    button: Enter Sanctuary
    nav: 🌿 Plants | 💧 Care Guide | 🛍️ Shop Now
""".trimIndent()

private val loginRecipe = Recipe(
    template = ARRANGED_TEMPLATE,
    title = "Verdant Bloom",
    slots = emptyMap(),
    tokens = defaultTokens + paletteOf("#E0F2F1", "#4CAF50", "#81C784", "#69F0AE", "#111111").colors,
    tags = listOf("nature", "minimal"),
    blocks = readBlocks(loginLines, ComponentType.SCREEN),
)

private val loginRequest = DesignWishes(ComponentType.SCREEN, theme = "nature")

internal val loginWishes = previewWishes.copy(
    text = "A login screen for a plant shop",
    read = loginRequest,
    wishes = loginRequest,
    choices = allChoices,
)

private val loginRequestDone = CreateRequest.Done(
    found = loginWishes,
    madeFrom = loginRequest,
    design = DesignCell(
        id = DesignId(2),
        title = loginRecipe.title,
        type = ComponentType.SCREEN,
        recipe = loginRecipe,
        isSaved = true,
        collectionCount = 0,
    ),
)

internal val loginDone = stateWith(loginRequestDone).copy(canArrange = true)

internal val loginDismissed = loginDone.copy(request = loginRequestDone.copy(isDismissed = true))

internal val loginMaking = stateWith(CreateRequest.Making(loginWishes)).copy(canArrange = true)

private val clockWidgetRecipe = Recipe(
    template = ARRANGED_TEMPLATE,
    title = "Blush Hour",
    slots = emptyMap(),
    tokens = defaultTokens + paletteOf("#FCE4EC", "#FFFFFF", "#EC407A", "#F48FB1", "#3E2723").colors,
    tags = listOf("pastel"),
    blocks = readWidget("art: 🌸\nlabel: Soft moment", WidgetKind.CLOCK),
)

private val clockWidgetRequest = DesignWishes(ComponentType.WIDGET, tone = "pastel", widget = WidgetKind.CLOCK)

internal val clockWidgetWishes = previewWishes.copy(
    text = "A clock widget in pastel pink",
    read = clockWidgetRequest,
    wishes = clockWidgetRequest,
    choices = allChoices,
)

private val clockWidgetRequestDone = CreateRequest.Done(
    found = clockWidgetWishes,
    madeFrom = clockWidgetRequest,
    design = DesignCell(
        id = DesignId(3),
        title = clockWidgetRecipe.title,
        type = ComponentType.WIDGET,
        recipe = clockWidgetRecipe,
        isSaved = true,
        collectionCount = 0,
    ),
)

internal val clockWidgetDone = stateWith(clockWidgetRequestDone).copy(canArrange = true)

private val noWidgetKindRequest = DesignWishes(ComponentType.WIDGET)

internal val noWidgetKindWishes = previewWishes.copy(
    text = "A battery widget",
    read = noWidgetKindRequest,
    wishes = noWidgetKindRequest,
    choices = allChoices,
)
