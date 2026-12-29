package dev.taiphuong.motif.feature.settings.impl.aimodels.component

import androidx.compose.runtime.Composable
import dev.taiphuong.motif.core.designsystem.withDecimals
import dev.taiphuong.motif.core.designsystem.withPhoneDigits
import dev.taiphuong.motif.domain.generation.model.ModelInfo
import dev.taiphuong.motif.domain.generation.repository.DownloadFailure
import dev.taiphuong.motif.domain.generation.repository.ModelItem
import dev.taiphuong.motif.domain.generation.repository.ModelState
import dev.taiphuong.motif.feature.settings.impl.Res
import dev.taiphuong.motif.feature.settings.impl.settings_model_check_failed
import dev.taiphuong.motif.feature.settings.impl.settings_model_checking
import dev.taiphuong.motif.feature.settings.impl.settings_model_downloading
import dev.taiphuong.motif.feature.settings.impl.settings_model_in_use
import dev.taiphuong.motif.feature.settings.impl.settings_model_no_access
import dev.taiphuong.motif.feature.settings.impl.settings_model_no_space
import dev.taiphuong.motif.feature.settings.impl.settings_model_not_installed
import dev.taiphuong.motif.feature.settings.impl.settings_model_paused
import dev.taiphuong.motif.feature.settings.impl.settings_model_ready
import dev.taiphuong.motif.feature.settings.impl.settings_model_saved_gb
import dev.taiphuong.motif.feature.settings.impl.settings_model_saved_mb
import dev.taiphuong.motif.feature.settings.impl.settings_model_server_error
import dev.taiphuong.motif.feature.settings.impl.settings_model_size_and_memory
import dev.taiphuong.motif.feature.settings.impl.settings_model_size_gb
import dev.taiphuong.motif.feature.settings.impl.settings_model_size_mb
import dev.taiphuong.motif.feature.settings.impl.settings_model_waiting_for_wifi
import org.jetbrains.compose.resources.stringResource

private const val BYTES_PER_GB = 1_000_000_000.0
private const val BYTES_PER_MB = 1_000_000L
private const val SMALLEST_BYTES_IN_GB = 100_000_000L
private const val BYTES_PER_TENTH_OF_GB = 100_000_000L

@Composable
internal fun sizeText(bytes: Long): String = if (bytes < SMALLEST_BYTES_IN_GB) {
    stringResource(Res.string.settings_model_size_mb, bytes.inMegabytes())
} else {
    stringResource(Res.string.settings_model_size_gb, (bytes / BYTES_PER_GB).withDecimals(1))
}

@Composable
internal fun missingSizeText(missingBytes: Long): String {
    val shownStep = if (missingBytes < SMALLEST_BYTES_IN_GB) BYTES_PER_MB else BYTES_PER_TENTH_OF_GB
    return sizeText(missingBytes.roundedUpTo(shownStep))
}

private fun Long.inMegabytes(): String = (this / BYTES_PER_MB).toInt().withPhoneDigits()

private fun Long.roundedUpTo(step: Long): Long = (this + step - 1) / step * step

@Composable
internal fun savedText(savedBytes: Long, sizeBytes: Long): String = if (savedBytes < SMALLEST_BYTES_IN_GB) {
    stringResource(Res.string.settings_model_saved_mb, savedBytes.inMegabytes(), sizeText(sizeBytes))
} else {
    stringResource(Res.string.settings_model_saved_gb, (savedBytes / BYTES_PER_GB).withDecimals(1), sizeText(sizeBytes))
}

@Composable
internal fun sizeAndMemoryText(model: ModelInfo): String =
    stringResource(
        Res.string.settings_model_size_and_memory,
        sizeText(model.sizeBytes),
        model.memoryGb.withPhoneDigits(),
    )

@Composable
internal fun stateText(item: ModelItem): String {
    val sizeBytes = item.info.sizeBytes
    return when (val state = item.state) {
        is ModelState.NotInstalled -> notInstalledText(state.savedBytes, sizeBytes)

        is ModelState.WaitingForWifi ->
            stringResource(Res.string.settings_model_waiting_for_wifi, savedText(state.savedBytes, sizeBytes))

        is ModelState.Downloading ->
            stringResource(Res.string.settings_model_downloading, savedText(state.savedBytes, sizeBytes))

        ModelState.Checking -> stringResource(Res.string.settings_model_checking)

        ModelState.Ready -> readyText(item.isPicked)

        is ModelState.Failed -> failureText(state.reason)
    }
}

@Composable
private fun notInstalledText(savedBytes: Long, sizeBytes: Long): String {
    if (savedBytes == 0L) return stringResource(Res.string.settings_model_not_installed)
    return stringResource(Res.string.settings_model_paused, savedText(savedBytes, sizeBytes))
}

@Composable
private fun readyText(isPicked: Boolean): String =
    stringResource(if (isPicked) Res.string.settings_model_in_use else Res.string.settings_model_ready)

@Composable
private fun failureText(reason: DownloadFailure): String = when (reason) {
    is DownloadFailure.NoSpace -> stringResource(
        Res.string.settings_model_no_space,
        missingSizeText(reason.missingBytes),
    )

    DownloadFailure.NoAccess -> stringResource(Res.string.settings_model_no_access)

    DownloadFailure.CheckFailed -> stringResource(Res.string.settings_model_check_failed)

    DownloadFailure.ServerError -> stringResource(Res.string.settings_model_server_error)
}
