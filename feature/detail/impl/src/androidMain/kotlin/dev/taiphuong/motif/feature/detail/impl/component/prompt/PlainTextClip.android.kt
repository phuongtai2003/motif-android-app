package dev.taiphuong.motif.feature.detail.impl.component.prompt

import android.content.ClipData
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.toClipEntry

internal actual fun plainTextClip(label: String, text: String): ClipEntry =
    ClipData.newPlainText(label, text).toClipEntry()
