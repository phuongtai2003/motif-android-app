package dev.taiphuong.motif.feature.settings.impl

import dev.taiphuong.motif.domain.generation.ModelState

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
