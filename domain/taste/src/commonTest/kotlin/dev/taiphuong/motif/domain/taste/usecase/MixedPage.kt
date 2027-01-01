package dev.taiphuong.motif.domain.taste.usecase

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.testing.fixture.ctaButton01
import dev.taiphuong.motif.domain.design.model.Recipe
import kotlin.test.assertEquals

internal fun assertMixedPage(page: List<Recipe>) {
    val expected = ComponentType.entries.associateWith { 1 } +
        mapOf(ComponentType.SCREEN to 7, ComponentType.CARD to 2, ComponentType.WIDGET to 2)
    assertEquals(expected, page.groupingBy(::typeOf).eachCount())
}

private fun typeOf(recipe: Recipe): ComponentType = recipe.blocks?.type
    ?: if (recipe.template == ctaButton01.id) ComponentType.BUTTON else ComponentType.CARD
