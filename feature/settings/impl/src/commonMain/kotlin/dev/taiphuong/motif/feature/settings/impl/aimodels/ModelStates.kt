package dev.taiphuong.motif.feature.settings.impl.aimodels

import dev.taiphuong.motif.domain.generation.repository.ModelState

internal fun ModelState.canBeDeleted(): Boolean = this == ModelState.Ready || canBeResumed()

internal fun ModelState.isBusy(): Boolean = when (this) {
    is ModelState.WaitingForWifi, is ModelState.Downloading, ModelState.Checking -> true
    is ModelState.NotInstalled, is ModelState.Failed, ModelState.Ready -> false
}

internal fun ModelState.canBeResumed(): Boolean = when (this) {
    is ModelState.NotInstalled -> savedBytes > 0
    is ModelState.Failed -> savedBytes > 0
    is ModelState.WaitingForWifi, is ModelState.Downloading, ModelState.Checking, ModelState.Ready -> false
}

internal fun ModelState.partialBytes(): Long? = when (this) {
    is ModelState.NotInstalled -> savedBytes.takeIf { it > 0 }
    is ModelState.WaitingForWifi -> savedBytes
    is ModelState.Downloading -> savedBytes
    is ModelState.Failed -> savedBytes.takeIf { it > 0 }
    ModelState.Checking, ModelState.Ready -> null
}
