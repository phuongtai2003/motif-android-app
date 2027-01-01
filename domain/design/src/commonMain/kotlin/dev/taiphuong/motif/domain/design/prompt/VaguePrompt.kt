package dev.taiphuong.motif.domain.design.prompt

import dev.taiphuong.motif.domain.design.blocks.quote
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TemplateManifest
import dev.taiphuong.motif.domain.design.model.TokenWording

data class VaguePrompt(val text: String, val leftOpen: List<PromptDetail>)

fun vaguePromptOf(
    recipe: Recipe,
    manifest: TemplateManifest,
    wording: Map<String, TokenWording>,
    styles: Set<String>,
): VaguePrompt {
    val type = manifest.type.word
    val style = recipe.tags.firstOrNull { it in styles }
    val typeWords = listOfNotNull(recipe.blocks?.widget?.word, type)
    val named = (listOfNotNull(style) + typeWords).joinToString(" ")
    return VaguePrompt(
        text = "Design a nice $named called ${quote(recipe.title)}.",
        leftOpen = detailsOf(recipe, manifest, wording).filter { it.text !in typeWords },
    )
}
