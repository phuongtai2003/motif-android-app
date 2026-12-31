package dev.taiphuong.motif.core.ui

import androidx.paging.PagingData
import androidx.paging.flatMap
import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.domain.design.blocks.toManifest
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TemplateManifest
import dev.taiphuong.motif.domain.design.model.resolved
import dev.taiphuong.motif.domain.design.repository.TemplateRepository

data class DesignCell(
    val id: DesignId,
    val title: String,
    val type: ComponentType,
    val recipe: Recipe,
    val isSaved: Boolean,
    val collectionCount: Int,
)

fun List<Design>.toCells(templates: Map<String, TemplateManifest>): List<DesignCell> =
    mapNotNull { design ->
        val manifest = design.recipe.blocks?.toManifest(design.title) ?: templates[design.recipe.template]
        manifest?.let {
            DesignCell(
                id = design.id,
                title = design.title,
                type = manifest.type,
                recipe = design.recipe.resolved(manifest),
                isSaved = design.isSaved,
                collectionCount = design.collectionCount,
            )
        }
    }

suspend fun PagingData<Design>.toCells(templateRepository: TemplateRepository): PagingData<DesignCell> {
    val templates = templateRepository.templates().associateBy { it.id }
    return flatMap { design -> listOf(design).toCells(templates) }
}
