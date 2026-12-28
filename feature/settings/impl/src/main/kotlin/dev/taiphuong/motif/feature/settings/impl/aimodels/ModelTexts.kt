package dev.taiphuong.motif.feature.settings.impl.aimodels

import android.content.res.Resources
import dev.taiphuong.motif.domain.generation.DownloadFailure
import dev.taiphuong.motif.domain.generation.ModelInfo
import dev.taiphuong.motif.domain.generation.ModelItem
import dev.taiphuong.motif.domain.generation.ModelState
import dev.taiphuong.motif.feature.settings.impl.R

private const val BYTES_PER_GB = 1_000_000_000.0
private const val BYTES_PER_MB = 1_000_000L
private const val SMALLEST_BYTES_IN_GB = 100_000_000L
private const val BYTES_PER_TENTH_OF_GB = 100_000_000L

internal fun Resources.sizeText(bytes: Long): String = if (bytes < SMALLEST_BYTES_IN_GB) {
    getString(R.string.settings_model_size_mb, bytes / BYTES_PER_MB)
} else {
    getString(R.string.settings_model_size_gb, bytes / BYTES_PER_GB)
}

internal fun Resources.missingSizeText(missingBytes: Long): String {
    val shownStep = if (missingBytes < SMALLEST_BYTES_IN_GB) BYTES_PER_MB else BYTES_PER_TENTH_OF_GB
    return sizeText(missingBytes.roundedUpTo(shownStep))
}

private fun Long.roundedUpTo(step: Long): Long = (this + step - 1) / step * step

internal fun Resources.savedText(savedBytes: Long, sizeBytes: Long): String = if (savedBytes < SMALLEST_BYTES_IN_GB) {
    getString(R.string.settings_model_saved_mb, savedBytes / BYTES_PER_MB, sizeText(sizeBytes))
} else {
    getString(R.string.settings_model_saved_gb, savedBytes / BYTES_PER_GB, sizeText(sizeBytes))
}

internal fun Resources.sizeAndMemoryText(model: ModelInfo): String =
    getString(R.string.settings_model_size_and_memory, sizeText(model.sizeBytes), model.memoryGb)

internal fun Resources.stateText(item: ModelItem): String {
    val sizeBytes = item.info.sizeBytes
    return when (val state = item.state) {
        is ModelState.NotInstalled -> notInstalledText(state.savedBytes, sizeBytes)

        is ModelState.WaitingForWifi ->
            getString(R.string.settings_model_waiting_for_wifi, savedText(state.savedBytes, sizeBytes))

        is ModelState.Downloading ->
            getString(R.string.settings_model_downloading, savedText(state.savedBytes, sizeBytes))

        ModelState.Checking -> getString(R.string.settings_model_checking)

        ModelState.Ready -> readyText(item.isPicked)

        is ModelState.Failed -> failureText(state.reason)
    }
}

private fun Resources.notInstalledText(savedBytes: Long, sizeBytes: Long): String {
    if (savedBytes == 0L) return getString(R.string.settings_model_not_installed)
    return getString(R.string.settings_model_paused, savedText(savedBytes, sizeBytes))
}

private fun Resources.readyText(isPicked: Boolean): String =
    getString(if (isPicked) R.string.settings_model_in_use else R.string.settings_model_ready)

private fun Resources.failureText(reason: DownloadFailure): String = when (reason) {
    is DownloadFailure.NoSpace -> getString(R.string.settings_model_no_space, missingSizeText(reason.missingBytes))
    DownloadFailure.NoAccess -> getString(R.string.settings_model_no_access)
    DownloadFailure.CheckFailed -> getString(R.string.settings_model_check_failed)
    DownloadFailure.ServerError -> getString(R.string.settings_model_server_error)
}
