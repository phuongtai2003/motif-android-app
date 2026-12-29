package dev.taiphuong.motif.feature.detail.impl.component.color

import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver

internal data class OpenColor(val token: String, val hsv: Hsv, val hexText: String) {
    constructor(token: String, hex: String) : this(token, hexToHsv(hex), hex)
}

internal val OpenColorSaver: Saver<OpenColor?, Any> = listSaver<OpenColor?, Any>(
    save = { openColor ->
        openColor?.run { listOf(token, hsv.hue, hsv.saturation, hsv.brightness, hexText) }.orEmpty()
    },
    restore = { saved ->
        val (token, hue, saturation, brightness, hexText) = saved
        OpenColor(token as String, Hsv(hue as Float, saturation as Float, brightness as Float), hexText as String)
    },
)
