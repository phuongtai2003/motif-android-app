package dev.taiphuong.motif.core.render

import androidx.compose.runtime.Composable
import dev.taiphuong.motif.core.render.templates.MusicCard03

internal val templateRegistry: Map<String, @Composable (DesignTokens, Slots) -> Unit> = mapOf(
    "music_card_03" to { t, s -> MusicCard03(t, s) },
)
