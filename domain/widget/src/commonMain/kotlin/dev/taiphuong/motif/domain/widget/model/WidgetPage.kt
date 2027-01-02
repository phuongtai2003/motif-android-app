package dev.taiphuong.motif.domain.widget.model

import kotlin.jvm.JvmInline

@JvmInline
value class PageKey(val value: String) {
    init {
        require(value.isNotBlank()) { "A page key can't be blank." }
    }
}

class WidgetPage(
    val area: WidgetArea,
    val key: PageKey,
    val texts: List<LiveText>,
    val picture: ByteArray,
    val pieces: List<TextPicture> = emptyList(),
)

class TextPicture(
    val name: LiveTextName,
    val text: String,
    val left: Float,
    val top: Float,
    val width: Float,
    val height: Float,
    val advance: Float,
    val advances: Map<String, Float>,
    val picture: ByteArray,
)
