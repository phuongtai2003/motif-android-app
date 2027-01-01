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
)
