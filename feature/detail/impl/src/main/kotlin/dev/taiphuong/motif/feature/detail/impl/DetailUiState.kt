package dev.taiphuong.motif.feature.detail.impl

import dev.taiphuong.motif.domain.design.CompiledPrompt
import dev.taiphuong.motif.domain.design.Design
import dev.taiphuong.motif.domain.design.Recipe
import dev.taiphuong.motif.domain.design.TemplateManifest

internal data class DetailUiState(
    val design: Design? = null,
    val recipe: Recipe? = null,
    val manifest: TemplateManifest? = null,
    val prompt: CompiledPrompt? = null,
    val size: DesignSize = DesignSize.PHONE,
    val isExpanded: Boolean = false,
    val highlightedToken: String? = null,
    val includeScreenSizes: Boolean = true,
    val isLoading: Boolean = true,
)
