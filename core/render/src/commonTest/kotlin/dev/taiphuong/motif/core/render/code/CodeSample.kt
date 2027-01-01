package dev.taiphuong.motif.core.render.code

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.render.blocks.BlocksPalette
import dev.taiphuong.motif.core.render.blocks.BlocksStyle
import dev.taiphuong.motif.core.render.blocks.arrangedRecipe
import dev.taiphuong.motif.core.render.blocks.warm
import dev.taiphuong.motif.domain.design.blocks.BlockLook
import dev.taiphuong.motif.domain.design.blocks.readBlocks
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TokenValue

internal fun recipeOf(
    lines: String,
    vararg looks: BlockLook,
    title: String = "Sample",
    type: ComponentType = ComponentType.SCREEN,
    style: BlocksStyle = BlocksStyle.PLAYFUL,
    palette: BlocksPalette = warm,
): Recipe = arrangedRecipe(
    arrangement = checkNotNull(readBlocks(lines, type)).copy(looks = looks.associateBy { it.kind }),
    style = style,
    palette = palette,
    title = title,
)

internal fun Recipe.withNumber(token: String, number: Int): Recipe =
    copy(tokens = tokens + (token to TokenValue.Number(number)))
