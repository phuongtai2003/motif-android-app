package dev.taiphuong.motif.feature.detail.impl

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.model.resolved
import dev.taiphuong.motif.feature.detail.impl.component.stage.Stage

@Composable
internal fun StageTemplatesPicture(darkTheme: Boolean) = StagesPicture(darkTheme) {
    listOf(musicCardDesign.recipe.resolved(musicCard03), sampler, ctaButton).forEach { recipe ->
        Stage(recipe, DesignSize.PHONE, highlightedToken = null, Modifier.size(360.dp, 200.dp))
    }
}

@Composable
internal fun StageSizesPicture(darkTheme: Boolean) = StagesPicture(darkTheme) {
    DesignSize.entries.forEach { size ->
        val recipe = musicCardDesign.recipe.resolved(musicCard03)
        Stage(recipe, size, highlightedToken = null, Modifier.size(328.dp, 315.dp))
    }
}

@Composable
private fun StagesPicture(darkTheme: Boolean, stages: @Composable ColumnScope.() -> Unit) {
    MotifTheme(darkTheme = darkTheme) {
        Surface(color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier.padding(26.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                content = stages,
            )
        }
    }
}

private val sampler = Recipe(
    template = "sampler_01",
    title = "Quiet Orchard",
    slots = mapOf(
        "title" to "Under the Pear Tree",
        "body" to "Pick what is ripe, leave the rest, and come back on Sunday.",
        "action" to "Save my spot",
    ),
    tokens = mapOf(
        "bg" to TokenValue.Color("#E9F0E1"),
        "surface" to TokenValue.Color("#FFFDF7"),
        "surfaceAlpha" to TokenValue.Number(60),
        "primary" to TokenValue.Color("#4C7A4F"),
        "accent" to TokenValue.Color("#E8A87C"),
        "radius" to TokenValue.Number(24),
        "blur" to TokenValue.Number(12),
    ),
    tags = emptyList(),
)

private val ctaButton = Recipe(
    template = "cta_button_01",
    title = "First Light",
    slots = mapOf("label" to "Get started", "secondary" to "Maybe later"),
    tokens = mapOf(
        "bg" to TokenValue.Color("#FFF4EC"),
        "primary" to TokenValue.Color("#C8452B"),
        "accent" to TokenValue.Color("#F2A541"),
        "radius" to TokenValue.Number(28),
        "borderWidth" to TokenValue.Number(2),
    ),
    tags = emptyList(),
)
