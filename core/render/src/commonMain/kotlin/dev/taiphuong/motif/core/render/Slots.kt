package dev.taiphuong.motif.core.render

import androidx.compose.runtime.Immutable

@Immutable
class Slots(private val values: Map<String, String>) {
    operator fun get(name: String): String = values[name].orEmpty()
}
