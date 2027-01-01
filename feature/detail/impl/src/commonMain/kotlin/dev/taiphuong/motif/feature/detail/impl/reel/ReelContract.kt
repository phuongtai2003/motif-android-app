package dev.taiphuong.motif.feature.detail.impl.reel

import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.model.DesignList
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.model.TemplateManifest
import dev.taiphuong.motif.domain.design.widget.WidgetKind

private const val DESIGNS_READ_AHEAD = 2

internal data class ReelDesign(val design: Design, val manifest: TemplateManifest)

internal fun ReelDesign.showsAddToHomeScreen(showsWidgets: Boolean): Boolean {
    val kind = design.recipe.blocks?.widget ?: return false
    return showsWidgets && kind != WidgetKind.WEATHER
}

internal data class ReelUiState(
    val ids: List<DesignId> = emptyList(),
    val lastStoredDesign: DesignId? = null,
    val shown: Int = 0,
    val designs: Map<DesignId, ReelDesign?> = emptyMap(),
    val feedWithLastPage: DesignList.Feed? = null,
    val showsWidgets: Boolean = true,
) {
    val lastPage: Int? get() = ids.size.takeIf { feedWithLastPage != null && ids.isNotEmpty() }
    val pageCount: Int get() = if (lastPage == null) ids.size else ids.size + 1
    val isOnLastPage: Boolean get() = shown == lastPage
    val designsLeft: Int get() = ids.lastIndex - shown
    val keptId: DesignId? get() = ids.getOrNull(shown) ?: ids.lastOrNull()
    val shownId: DesignId? get() = ids.getOrNull(shown)
    val shownDesign: ReelDesign? get() = shownId?.let(designs::get)
}

internal fun ReelUiState.withNewIds(newIds: List<DesignId>) =
    copy(ids = ids + (newIds - ids.toSet()), lastStoredDesign = newIds.lastOrNull())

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

    data object AddToHomeScreen : ReelIntent

    data object Left : ReelIntent

    data object GoBack : ReelIntent
}

internal sealed interface ReelEffect {
    data class KeepPlace(val id: DesignId, val isOnLastPage: Boolean = false) : ReelEffect

    data class Navigate(val key: NavKey) : ReelEffect

    data object ShowSaveFailure : ReelEffect

    data object ShowAddWidgetFailure : ReelEffect

    data object GoBack : ReelEffect

    data object LeaveMissingDesign : ReelEffect
}
