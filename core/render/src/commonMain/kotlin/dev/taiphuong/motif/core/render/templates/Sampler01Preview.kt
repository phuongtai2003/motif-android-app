package dev.taiphuong.motif.core.render.templates

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import dev.taiphuong.motif.core.render.DesignView
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TokenValue

internal val sampler01PreviewRecipe = Recipe(
    template = "sampler_01",
    title = "sample card",
    slots = mapOf(
        "title" to "Weekend Plans",
        "body" to "Three friends, two bikes and a ferry that leaves at nine.",
        "action" to "Count me in",
    ),
    tokens = mapOf(
        "bg" to TokenValue.Color("#EEF1F6"),
        "surface" to TokenValue.Color("#FFFFFF"),
        "surfaceAlpha" to TokenValue.Number(70),
        "primary" to TokenValue.Color("#3D5AFE"),
        "accent" to TokenValue.Color("#FF7A59"),
        "text" to TokenValue.Color("#1B1F2A"),
        "radius" to TokenValue.Number(20),
        "blur" to TokenValue.Number(16),
        "space" to TokenValue.Number(20),
        "borderWidth" to TokenValue.Number(1),
        "font" to TokenValue.Option("sans"),
        "pressEase" to TokenValue.Option("spring"),
        "pressDuration" to TokenValue.Number(220),
    ),
    tags = emptyList(),
)

@Preview(widthDp = 360, heightDp = 740)
@Composable
private fun Sampler01Preview() {
    DesignView(recipe = sampler01PreviewRecipe, highlightedToken = null)
}
