package dev.taiphuong.motif.core.render.templates

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import dev.taiphuong.motif.core.render.DesignView
import dev.taiphuong.motif.domain.design.Recipe
import dev.taiphuong.motif.domain.design.musicCard03
import dev.taiphuong.motif.domain.design.resolved

@Preview(widthDp = 360, heightDp = 740)
@Composable
private fun MusicCard03Preview() {
    val recipe = Recipe(
        template = musicCard03.id,
        title = musicCard03.component,
        slots = emptyMap(),
        tokens = emptyMap(),
        tags = emptyList(),
    )
    DesignView(recipe = recipe.resolved(musicCard03), highlightedToken = null)
}
