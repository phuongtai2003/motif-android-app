package dev.taiphuong.motif.feature.detail.impl

import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.domain.design.model.CompiledPrompt
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TemplateManifest
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.model.resolved
import dev.taiphuong.motif.domain.design.model.usesToken

internal data class DetailUiState(
    val design: Design? = null,
    val recipe: Recipe? = null,
    val manifest: TemplateManifest? = null,
    val prompt: CompiledPrompt? = null,
    val swatches: List<String> = emptyList(),
    val size: DesignSize = DesignSize.PHONE,
    val isExpanded: Boolean = false,
    val highlightedToken: String? = null,
    val lockedTokens: Set<String> = emptySet(),
    val isTemplateLocked: Boolean = true,
    val includeScreenSizes: Boolean = true,
    val isLoading: Boolean = true,
    val message: DetailMessage? = null,
    val designForCollections: DesignId? = null,
) {
    val isChanged: Boolean get() = recipe != manifest?.let { design?.recipe?.resolved(it) }

    val isSaved: Boolean get() = design?.isSaved == true && !isChanged

    val collectionsToLeave: Int get() = if (isSaved) design?.collectionCount ?: 0 else 0

    fun isLocked(panel: TokenPanel): Boolean {
        if (recipe == null || manifest == null) return false
        val shownTokens = manifest.tokensOf(panel).filter { recipe.usesToken(it) }
        return shownTokens.isNotEmpty() && lockedTokens.containsAll(shownTokens)
    }
}

internal fun DetailUiState.withSavedMark(isSaved: Boolean) = copy(design = design?.copy(isSaved = isSaved))

internal fun DetailUiState.withMarksOf(stored: Design) =
    copy(design = design?.copy(isSaved = stored.isSaved, collectionCount = stored.collectionCount))

internal fun DetailUiState.withTokensLocked(names: Set<String>, isLocked: Boolean) =
    copy(lockedTokens = if (isLocked) lockedTokens + names else lockedTokens - names)

internal fun DetailUiState.withPanelLocked(panel: TokenPanel, isLocked: Boolean) =
    withTokensLocked(manifest?.tokensOf(panel).orEmpty(), isLocked)

private fun TemplateManifest.tokensOf(panel: TokenPanel): Set<String> =
    tokenLabels.filter { (name, label) -> label.panel == panel && name in tokens }.keys

internal fun Recipe.distinctColors(): List<String> = tokenLabels.keys
    .mapNotNull { name -> tokens[name] as? TokenValue.Color }
    .map { it.hex.uppercase() }
    .distinct()

internal sealed interface DetailAction {
    data class SelectSize(val size: DesignSize) : DetailAction

    data class SetExpanded(val expanded: Boolean) : DetailAction

    data class TogglePhrase(val token: String) : DetailAction

    data class SetIncludeScreenSizes(val include: Boolean) : DetailAction

    data class SetToken(val name: String, val value: TokenValue) : DetailAction

    data class SetTokenLocked(val name: String, val isLocked: Boolean) : DetailAction

    data class SetPanelLocked(val panel: TokenPanel, val isLocked: Boolean) : DetailAction

    data class SetTemplateLocked(val isLocked: Boolean) : DetailAction

    data object Shuffle : DetailAction

    data object ToggleSave : DetailAction

    data object AddToCollection : DetailAction

    data object CollectionsOpened : DetailAction

    data object DismissMessage : DetailAction
}

internal enum class DetailMessage { SAVED, SAVED_AS_NEW, REMOVED_FROM_SAVED, COULD_NOT_SAVE, EVERYTHING_LOCKED }

internal enum class DesignSize(val width: Int, val height: Int) {
    PHONE(360, 740),
    FOLDABLE(670, 840),
    TABLET(1280, 800),
}
