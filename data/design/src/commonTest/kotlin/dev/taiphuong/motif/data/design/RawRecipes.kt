package dev.taiphuong.motif.data.design

import dev.taiphuong.motif.domain.design.model.RawRecipe
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TokenValue

internal fun Recipe.toRaw() = RawRecipe(
    template = template,
    title = title,
    slots = slots,
    tokens = tokens.mapValues { (_, value) ->
        when (value) {
            is TokenValue.Color -> value.hex
            is TokenValue.Number -> value.value.toString()
            is TokenValue.Option -> value.name
        }
    },
    tags = tags,
)
