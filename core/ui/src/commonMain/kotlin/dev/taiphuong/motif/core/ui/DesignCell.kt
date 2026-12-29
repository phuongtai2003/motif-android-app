package dev.taiphuong.motif.core.ui

import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.domain.design.model.ComponentType
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TemplateManifest
import dev.taiphuong.motif.domain.design.model.resolved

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
        templates[design.recipe.template]?.let { template ->
            DesignCell(
                id = design.id,
                title = design.title,
                type = template.type,
                recipe = design.recipe.resolved(template),
                isSaved = design.isSaved,
                collectionCount = design.collectionCount,
            )
        }
    }
