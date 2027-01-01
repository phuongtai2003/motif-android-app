package dev.taiphuong.motif.feature.detail.impl

import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.domain.design.blocks.BlockLook
import dev.taiphuong.motif.domain.design.model.CompiledPrompt
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TemplateManifest
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.model.resolved
import dev.taiphuong.motif.domain.design.model.usesToken
import dev.taiphuong.motif.domain.design.prompt.VaguePrompt
import dev.taiphuong.motif.domain.design.repository.DesignVersion
import dev.taiphuong.motif.feature.detail.impl.prompt.PromptView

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
    val areLooksLocked: Boolean = false,
    val includeScreenSizes: Boolean = true,
    val isLoading: Boolean = true,
    val versions: List<DesignVersion> = emptyList(),
    val remix: RemixUiState = RemixUiState(),
    val asksBefore: AfterChanges? = null,
    val vague: VaguePrompt? = null,
    val otherDesigns: List<Recipe> = emptyList(),
    val promptView: PromptView = PromptView.FULL,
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

internal data class RemixUiState(
    val text: String = "",
    val hasModel: Boolean = false,
    val workingOn: String? = null,
    val problem: RemixProblem? = null,
) {
    val isWorking: Boolean get() = workingOn != null
}

internal enum class RemixProblem {
    NOTHING_CHANGED,
    NOTHING_CHANGED_WITH_LOCKS,
    TOO_SLOW,
    NO_MEMORY,
    NO_SPACE,
    MODEL_HUNG,
    NOT_STORED,
    OTHER,
}

internal sealed interface AfterChanges {
    data object GoBack : AfterChanges

    data class ShowVersion(val id: DesignId) : AfterChanges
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

internal fun Recipe.colorsShownBy(manifest: TemplateManifest): List<String> =
    copy(tokens = tokens.filterKeys { it in manifest.tokens }).distinctColors()

internal sealed interface DetailIntent {
    data class SelectSize(val size: DesignSize) : DetailIntent

    data class SetExpanded(val expanded: Boolean) : DetailIntent

    data class TogglePhrase(val token: String) : DetailIntent

    data class SetIncludeScreenSizes(val include: Boolean) : DetailIntent

    data class SelectPromptView(val view: PromptView) : DetailIntent

    data class SetToken(val name: String, val value: TokenValue) : DetailIntent

    data class SetTokenLocked(val name: String, val isLocked: Boolean) : DetailIntent

    data class SetPanelLocked(val panel: TokenPanel, val isLocked: Boolean) : DetailIntent

    data class SetTemplateLocked(val isLocked: Boolean) : DetailIntent

    data class SetLook(val look: BlockLook) : DetailIntent

    data class SetLooksLocked(val isLocked: Boolean) : DetailIntent

    data object Shuffle : DetailIntent

    data object ToggleSave : DetailIntent

    data object AddToCollection : DetailIntent

    data object GoBack : DetailIntent

    data object StayWithChanges : DetailIntent

    data object DiscardChanges : DetailIntent

    data object KeepChanges : DetailIntent

    data class SetRemixText(val text: String) : DetailIntent

    data class Remix(val wish: String) : DetailIntent

    data object CancelRemix : DetailIntent

    data class ShowVersion(val id: DesignId) : DetailIntent

    data object OpenAiModels : DetailIntent
}

internal sealed interface DetailEffect {
    data class ShowMessage(val message: DetailMessage) : DetailEffect

    data class Navigate(val key: NavKey) : DetailEffect

    data object GoBack : DetailEffect

    data object LeaveMissingDesign : DetailEffect
}

internal enum class DetailMessage { SAVED, SAVED_AS_NEW, REMOVED_FROM_SAVED, COULD_NOT_SAVE, EVERYTHING_LOCKED }

internal enum class DesignSize(val width: Int, val height: Int) {
    PHONE(360, 740),
    FOLDABLE(670, 840),
    TABLET(1280, 800),
}
