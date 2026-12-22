package dev.taiphuong.motif.feature.detail.impl

internal sealed interface DetailAction {
    data class SelectSize(val size: DesignSize) : DetailAction

    data class SetExpanded(val expanded: Boolean) : DetailAction

    data class TogglePhrase(val token: String) : DetailAction

    data class SetIncludeScreenSizes(val include: Boolean) : DetailAction
}
