package dev.taiphuong.motif.domain.design.rule

import dev.taiphuong.motif.domain.design.model.Palette
import dev.taiphuong.motif.domain.design.model.StylePreset
import dev.taiphuong.motif.domain.design.model.TokenSpec
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.model.sharedTokens
import kotlin.random.Random

fun StylePreset.rangeOf(token: String): TokenSpec = ranges[token] ?: sharedTokens.getValue(token)

fun newValue(token: String, style: StylePreset, palette: Palette, random: Random): TokenValue =
    when (val range = style.rangeOf(token)) {
        TokenSpec.Color -> palette.colors.getValue(token)
        is TokenSpec.Number -> TokenValue.Number((range.min..range.max).random(random))
        is TokenSpec.Option -> TokenValue.Option(range.options.random(random))
    }
