package dev.taiphuong.motif.core.render.templates

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import dev.taiphuong.motif.core.render.DesignView
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TokenValue

internal val musicCard03PreviewRecipe = Recipe(
    template = "music_card_03",
    title = "music player card",
    slots = mapOf("title" to "Midnight Player", "subtitle" to "Low Tide Radio"),
    tokens = mapOf(
        "bg" to TokenValue.Color("#1B1740"),
        "surface" to TokenValue.Color("#FFFFFF"),
        "surfaceAlpha" to TokenValue.Number(14),
        "primary" to TokenValue.Color("#6C5CE7"),
        "accent" to TokenValue.Color("#FF8FB1"),
        "text" to TokenValue.Color("#FFFFFF"),
        "radius" to TokenValue.Number(28),
        "blur" to TokenValue.Number(24),
        "space" to TokenValue.Number(20),
        "font" to TokenValue.Option("sans"),
        "pressEase" to TokenValue.Option("spring"),
        "pressDuration" to TokenValue.Number(220),
    ),
    tags = emptyList(),
)

@Preview(widthDp = 360, heightDp = 740)
@Composable
private fun MusicCard03Preview() {
    DesignView(recipe = musicCard03PreviewRecipe, highlightedToken = null)
}
