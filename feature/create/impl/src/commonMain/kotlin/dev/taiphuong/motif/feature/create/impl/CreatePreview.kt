package dev.taiphuong.motif.feature.create.impl

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.ui.DesignCell
import dev.taiphuong.motif.domain.design.model.DesignWishes
import dev.taiphuong.motif.domain.design.model.Palette
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.model.TonePreset

private val earthyPalettes = listOf(
    paletteOf("#EFE8DC", "#FBF7EF", "#6B7A3A", "#B5653A", "#2A2418"),
    paletteOf("#E3CDB6", "#F7EBDD", "#96472B", "#C98A2B", "#33201A"),
    paletteOf("#2B3526", "#3E4A37", "#CDAA62", "#7F8F48", "#F3EEDF"),
)

private val weatherRecipe = Recipe(
    template = "sampler_01",
    title = "Drizzle at Breakfast",
    slots = mapOf(
        "title" to "Drizzle at Breakfast",
        "body" to "The window is gray, the tea is warm and nobody has to leave yet.",
        "action" to "Stay inside",
    ),
    tokens = earthyPalettes.first().colors + mapOf(
        "surfaceAlpha" to TokenValue.Number(100),
        "radius" to TokenValue.Number(12),
        "blur" to TokenValue.Number(0),
        "space" to TokenValue.Number(24),
        "borderWidth" to TokenValue.Number(0),
        "font" to TokenValue.Option("sans"),
        "pressEase" to TokenValue.Option("spring"),
        "pressDuration" to TokenValue.Number(220),
    ),
    tags = listOf("weather", "minimal", "earthy"),
)

private val weatherWishes =
    DesignWishes(ComponentType.CARD, theme = "weather", styles = listOf("minimal"), tone = "earthy")

internal val previewWishes = FoundWishes(
    text = "A simple weather card for a rainy morning, in earthy colors",
    read = weatherWishes,
    wishes = weatherWishes,
    choices = TileChoices(
        typesOfTemplates = listOf(ComponentType.CARD, ComponentType.BUTTON),
        themes = listOf("weather"),
        styleSamples = mapOf("minimal" to weatherRecipe),
        tones = listOf(TonePreset("earthy", earthyPalettes)),
    ),
)

internal val previewDone = CreateUiState(
    text = previewWishes.text,
    hasModel = true,
    request = CreateRequest.Done(
        found = previewWishes,
        madeFrom = weatherWishes,
        design = DesignCell(
            id = DesignId(1),
            title = "Drizzle at Breakfast",
            type = ComponentType.CARD,
            recipe = weatherRecipe,
            isSaved = true,
            collectionCount = 0,
        ),
    ),
)

@Preview(widthDp = 412, heightDp = 915)
@Composable
internal fun CreatePreview() {
    MotifTheme(darkTheme = false) {
        CreateContent(state = previewDone, onIntent = {})
    }
}

internal fun paletteOf(bg: String, surface: String, primary: String, accent: String, text: String) = Palette(
    mapOf(
        "bg" to TokenValue.Color(bg),
        "surface" to TokenValue.Color(surface),
        "primary" to TokenValue.Color(primary),
        "accent" to TokenValue.Color(accent),
        "text" to TokenValue.Color(text),
    ),
)
