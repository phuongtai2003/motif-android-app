package dev.taiphuong.motif.domain.generation.model

import dev.taiphuong.motif.domain.generation.engine.RequestedBy

data class GenerationRequest(
    val component: String,
    val styles: List<String>,
    val theme: String,
    val tone: String,
    val userPrompt: String? = null,
    val recentTitles: List<String> = emptyList(),
    val isThemeChanged: Boolean = false,
    val requestedBy: RequestedBy = RequestedBy.USER,
)
