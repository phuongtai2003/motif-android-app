package dev.taiphuong.motif.domain.taste.usecase

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.model.typesInFeed
import dev.taiphuong.motif.core.testing.fixture.ctaButton01
import dev.taiphuong.motif.domain.design.model.Recipe
import kotlin.test.assertEquals

internal fun assertMixedPage(page: List<Recipe>) {
    val expected = typesInFeed.associateWith { 1 } +
        mapOf(ComponentType.SCREEN to 8, ComponentType.CARD to 3)
    assertEquals(expected, page.groupingBy(::typeOf).eachCount())
}

private fun typeOf(recipe: Recipe): ComponentType = recipe.blocks?.type
    ?: if (recipe.template == ctaButton01.id) ComponentType.BUTTON else ComponentType.CARD
