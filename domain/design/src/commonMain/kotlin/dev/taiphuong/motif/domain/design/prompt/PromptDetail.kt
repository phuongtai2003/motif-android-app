package dev.taiphuong.motif.domain.design.prompt

import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TemplateManifest
import dev.taiphuong.motif.domain.design.model.TokenWording
import dev.taiphuong.motif.domain.design.model.resolved
import dev.taiphuong.motif.domain.design.rule.tokenPhrase

enum class DetailKind {
    TYPE,
    BACKGROUND,
    PANELS,
    MAIN_COLOR,
    SECOND_COLOR,
    TEXT_COLOR,
    CORNERS,
    SPACE,
    BORDER,
    GLASS,
    FONT,
    MOTION,
    PART,
}

data class PromptDetail(val kind: DetailKind, val text: String, val block: BlockKind? = null)

fun detailsOf(recipe: Recipe, manifest: TemplateManifest, wording: Map<String, TokenWording>): List<PromptDetail> {
    val tokens = recipe.resolved(manifest).tokens
    val panels = if (recipe.blocks == null) "surface" else "panels"
    val type = PromptDetail(DetailKind.TYPE, manifest.type.word)
    val looks = manifest.tokens.keys
        .filter { it != "pressDuration" }
        .map { tokenDetail(it, words = tokenPhrase(it, tokens, wording).withoutArticleAndValue(), panels) }
    val parts = recipe.blocks?.kinds?.map { PromptDetail(DetailKind.PART, it.word, it) }
        ?: listOf(PromptDetail(DetailKind.PART, manifest.component))
    return (listOf(type) + looks + parts).sortedBy { it.kind }
}

private fun String.withoutArticleAndValue(): String = substringBefore(" (").removePrefix("a ").removePrefix("an ")
