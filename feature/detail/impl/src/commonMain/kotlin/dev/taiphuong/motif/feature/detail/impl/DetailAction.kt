package dev.taiphuong.motif.feature.detail.impl

import dev.taiphuong.motif.domain.design.TokenValue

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
