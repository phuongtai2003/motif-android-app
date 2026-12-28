package dev.taiphuong.motif.core.render

import androidx.compose.runtime.Composable
import dev.taiphuong.motif.core.render.templates.CtaButton01
import dev.taiphuong.motif.core.render.templates.MusicCard03
import dev.taiphuong.motif.core.render.templates.Sampler01

internal val templateRegistry: Map<String, @Composable (DesignTokens, Slots) -> Unit> = mapOf(
    "music_card_03" to { t, s -> MusicCard03(t, s) },
    "sampler_01" to { t, s -> Sampler01(t, s) },
    "cta_button_01" to { t, s -> CtaButton01(t, s) },
)
