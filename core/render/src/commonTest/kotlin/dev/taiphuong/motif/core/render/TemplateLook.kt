package dev.taiphuong.motif.core.render

import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TokenSpec
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.model.sharedTokens
import dev.taiphuong.motif.domain.design.rule.readableTextColor

internal enum class TemplateLook(val widthDp: Int, val heightDp: Int, val fontScale: Float = 1f) {
    WIDTH_280(widthDp = 280, heightDp = 653),
    WIDTH_600(widthDp = 600, heightDp = 840),
    WIDTH_1200(widthDp = 1200, heightDp = 800),
    LARGE_FONT(widthDp = 360, heightDp = 740, fontScale = 2f),
    SMALLEST_VALUES(widthDp = 360, heightDp = 740),
    LARGEST_VALUES(widthDp = 360, heightDp = 740),
    ;

    fun recipeOf(defaults: Recipe): Recipe = when (this) {
        SMALLEST_VALUES -> defaults.withNumbers { it.min }
        LARGEST_VALUES -> defaults.withNumbers { it.max }.withTextReadableOnSurface()
        else -> defaults
    }

    fun pictureName(template: String): String = "$template.${name.lowercase()}"
}

private fun Recipe.withNumbers(pick: (TokenSpec.Number) -> Int): Recipe = copy(
    tokens = tokens.mapValues { (name, value) ->
        (sharedTokens[name] as? TokenSpec.Number)?.let { TokenValue.Number(pick(it)) } ?: value
    },
)

private fun Recipe.withTextReadableOnSurface(): Recipe {
    val surface = tokens.getValue("surface") as TokenValue.Color
    return copy(tokens = tokens + ("text" to TokenValue.Color(readableTextColor(surface.hex))))
}
