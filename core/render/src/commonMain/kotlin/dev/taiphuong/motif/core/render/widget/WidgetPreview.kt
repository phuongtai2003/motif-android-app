package dev.taiphuong.motif.core.render.widget

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.tooling.preview.Preview
import dev.taiphuong.motif.domain.design.blocks.ARRANGED_TEMPLATE
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.design.widget.readWidget
import kotlin.time.Clock
import kotlin.time.Instant

private val previewClock = object : Clock {
    override fun now(): Instant = Instant.parse("2027-05-14T12:00:00Z")
}

private val previewRecipe = Recipe(
    template = ARRANGED_TEMPLATE,
    title = "Slow Month",
    slots = emptyMap(),
    tokens = mapOf(
        "bg" to TokenValue.Color("#DDF5E8"),
        "surface" to TokenValue.Color("#FFFFFF"),
        "primary" to TokenValue.Color("#0B7A75"),
        "accent" to TokenValue.Color("#FFC9A3"),
        "text" to TokenValue.Color("#21382E"),
        "radius" to TokenValue.Number(26),
        "space" to TokenValue.Number(18),
    ),
    tags = emptyList(),
    blocks = readWidget("art: 🐢\nlabel: Slow and steady", WidgetKind.MONTH),
)

@Preview(widthDp = 412, heightDp = 915)
@Composable
private fun WidgetPreview() {
    CompositionLocalProvider(LocalClock provides previewClock) { WidgetHomeScreen(previewRecipe) }
}
