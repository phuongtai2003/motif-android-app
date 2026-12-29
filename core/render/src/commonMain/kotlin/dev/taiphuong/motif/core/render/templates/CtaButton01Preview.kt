package dev.taiphuong.motif.core.render.templates

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import dev.taiphuong.motif.core.render.DesignView
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TokenValue

internal val ctaButton01PreviewRecipe = Recipe(
    template = "cta_button_01",
    title = "call-to-action button pair",
    slots = mapOf("label" to "Get started", "secondary" to "Maybe later"),
    tokens = mapOf(
        "bg" to TokenValue.Color("#FFF4EC"),
        "surface" to TokenValue.Color("#FFFFFF"),
        "surfaceAlpha" to TokenValue.Number(100),
        "primary" to TokenValue.Color("#C8452B"),
        "accent" to TokenValue.Color("#F2A541"),
        "text" to TokenValue.Color("#2B1712"),
        "radius" to TokenValue.Number(28),
        "space" to TokenValue.Number(16),
        "borderWidth" to TokenValue.Number(2),
        "font" to TokenValue.Option("sans"),
        "pressEase" to TokenValue.Option("smooth"),
        "pressDuration" to TokenValue.Number(180),
    ),
    tags = emptyList(),
)

@Preview(widthDp = 360, heightDp = 740)
@Composable
private fun CtaButton01Preview() {
    DesignView(recipe = ctaButton01PreviewRecipe, highlightedToken = null)
}
