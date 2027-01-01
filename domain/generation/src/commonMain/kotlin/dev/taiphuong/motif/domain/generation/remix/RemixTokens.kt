package dev.taiphuong.motif.domain.generation.remix

import dev.taiphuong.motif.domain.design.blocks.CLEAR_TEXT_CONTRAST
import dev.taiphuong.motif.domain.design.blocks.readableTokens
import dev.taiphuong.motif.domain.design.blocks.withVisiblePrimary
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.rule.softenAccentBehindText
import dev.taiphuong.motif.domain.generation.arrange.colorNames

internal fun Map<String, TokenValue>.remixedWith(
    values: Map<String, TokenValue>,
    lockedTokens: Set<String>,
    hasCircleBehindText: Boolean,
): Map<String, TokenValue> {
    val newValues = values.filter { (name, value) ->
        name !in lockedTokens && name in this && !value.isSameAs(getValue(name))
    }
    val newColors = newValues.filterKeys { it in colorNames }
    val withOldColors = this + (newValues - newColors.keys)
    if (newColors.isEmpty()) return withOldColors
    val withNewColors = withOldColors + newColors
    return listOf(readableTokens(withNewColors, CLEAR_TEXT_CONTRAST), readableTokens(withNewColors))
        .map(::withVisiblePrimary)
        .map { if (hasCircleBehindText) softenAccentBehindText(it) else it }
        .firstOrNull { repaired -> lockedTokens.all { repaired[it] == this[it] } }
        ?: withOldColors
}

private fun TokenValue.isSameAs(other: TokenValue): Boolean =
    if (this is TokenValue.Color &&
        other is TokenValue.Color
    ) {
        hex.equals(other.hex, ignoreCase = true)
    } else {
        this == other
    }
