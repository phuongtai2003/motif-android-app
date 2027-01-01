package dev.taiphuong.motif.domain.design.repository

import dev.taiphuong.motif.domain.design.model.Design

data class DesignVersion(val design: Design, val kind: VersionKind)

sealed interface VersionKind {
    data object First : VersionKind

    data object ByHand : VersionKind

    data class Remix(val wish: String) : VersionKind
}
