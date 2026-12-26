package dev.taiphuong.motif.core.ui

import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.domain.design.ComponentType
import dev.taiphuong.motif.domain.design.Design
import dev.taiphuong.motif.domain.design.Recipe
import dev.taiphuong.motif.domain.design.TemplateManifest
import dev.taiphuong.motif.domain.design.resolved

data class DesignCell(
    val id: DesignId,
    val title: String,
    val type: ComponentType,
    val recipe: Recipe,
    val isSaved: Boolean,
)

fun List<Design>.toCells(templates: Map<String, TemplateManifest>): List<DesignCell> =
    mapNotNull { design ->
        templates[design.recipe.template]?.let { template ->
            DesignCell(design.id, design.title, template.type, design.recipe.resolved(template), design.isSaved)
        }
    }
