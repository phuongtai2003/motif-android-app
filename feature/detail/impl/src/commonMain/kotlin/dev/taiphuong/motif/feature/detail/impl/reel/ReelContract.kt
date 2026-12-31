package dev.taiphuong.motif.feature.detail.impl.reel

import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.model.TemplateManifest

private const val DESIGNS_READ_AHEAD = 2

internal data class ReelDesign(val design: Design, val manifest: TemplateManifest)

internal data class ReelUiState(
    val ids: List<DesignId> = emptyList(),
    val shown: Int = 0,
    val designs: Map<DesignId, ReelDesign?> = emptyMap(),
) {
    val shownId: DesignId? get() = ids.getOrNull(shown)
    val shownDesign: ReelDesign? get() = shownId?.let(designs::get)
}

internal fun ReelUiState.withNewIds(newIds: List<DesignId>) = copy(ids = ids + (newIds - ids.toSet()))

internal fun ReelUiState.showing(id: DesignId): ReelUiState =
    if (id in ids) copy(shown = ids.indexOf(id)) else copy(ids = listOf(id) + ids, shown = 0)

internal fun ReelUiState.idsAroundShown(): List<DesignId> =
    ids.slice((shown - DESIGNS_READ_AHEAD..shown + DESIGNS_READ_AHEAD).filter { it in ids.indices })

internal sealed interface ReelIntent {
    data class Open(val id: DesignId) : ReelIntent

    data class Show(val page: Int, val from: DesignId? = null) : ReelIntent

    data object ToggleSave : ReelIntent

    data object ShowPrompt : ReelIntent

    data object Customize : ReelIntent

    data object Left : ReelIntent

    data object GoBack : ReelIntent
}

internal sealed interface ReelEffect {
    data class KeepPlace(val id: DesignId) : ReelEffect

    data class Navigate(val key: NavKey) : ReelEffect

    data object ShowSaveFailure : ReelEffect

    data object GoBack : ReelEffect

    data object LeaveMissingDesign : ReelEffect
}
