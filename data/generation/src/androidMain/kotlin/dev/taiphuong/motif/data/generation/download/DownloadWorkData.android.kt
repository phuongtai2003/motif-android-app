package dev.taiphuong.motif.data.generation.download

import androidx.work.Data
import androidx.work.workDataOf
import dev.taiphuong.motif.domain.generation.model.ModelId

private const val MODEL_ID = "modelId"
private const val SAVED_BYTES = "savedBytes"
private const val IS_CHECKING = "isChecking"

internal fun DownloadProgress.toData(): Data = when (this) {
    is DownloadProgress.Transferring -> workDataOf(SAVED_BYTES to savedBytes)
    DownloadProgress.Checking -> workDataOf(IS_CHECKING to true)
}

internal fun Data.toDownloadProgress(): DownloadProgress = if (getBoolean(IS_CHECKING, false)) {
    DownloadProgress.Checking
} else {
    DownloadProgress.Transferring(getLong(SAVED_BYTES, 0))
}

internal fun ModelId.toData(): Data = workDataOf(MODEL_ID to value)

internal fun Data.toModelId(): ModelId? = getString(MODEL_ID)?.let { ModelId(it) }
