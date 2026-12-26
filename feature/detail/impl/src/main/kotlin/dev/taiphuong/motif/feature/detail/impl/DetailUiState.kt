package dev.taiphuong.motif.feature.detail.impl

import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.domain.design.CompiledPrompt
import dev.taiphuong.motif.domain.design.Design
import dev.taiphuong.motif.domain.design.Recipe
import dev.taiphuong.motif.domain.design.TemplateManifest
import dev.taiphuong.motif.domain.design.TokenValue
import dev.taiphuong.motif.domain.design.resolved

internal data class DetailUiState(
    val design: Design? = null,
    val recipe: Recipe? = null,
    val manifest: TemplateManifest? = null,
    val prompt: CompiledPrompt? = null,
    val swatches: List<String> = emptyList(),
    val size: DesignSize = DesignSize.PHONE,
    val isExpanded: Boolean = false,
    val highlightedToken: String? = null,
    val includeScreenSizes: Boolean = true,
    val isLoading: Boolean = true,
    val message: DetailMessage? = null,
    val designForCollections: DesignId? = null,
) {
    val isChanged: Boolean get() = recipe != manifest?.let { design?.recipe?.resolved(it) }

    val isSaved: Boolean get() = design?.isSaved == true && !isChanged

    val collectionsToLeave: Int get() = if (isSaved) design?.collectionCount ?: 0 else 0
}

internal fun Recipe.distinctColors(): List<String> = tokenLabels.keys
    .mapNotNull { name -> tokens[name] as? TokenValue.Color }
    .map { it.hex.uppercase() }
    .distinct()
