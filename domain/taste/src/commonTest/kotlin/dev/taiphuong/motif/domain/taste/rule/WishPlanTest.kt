package dev.taiphuong.motif.domain.taste.rule

import dev.taiphuong.motif.core.testing.fixture.ctaButton01
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.core.testing.fixture.sampleThemeTexts
import dev.taiphuong.motif.core.testing.fixture.sampler01
import dev.taiphuong.motif.core.testing.fixture.variedPresets
import dev.taiphuong.motif.domain.design.model.ComponentType
import dev.taiphuong.motif.domain.design.model.DesignWishes
import dev.taiphuong.motif.domain.taste.model.DesignMaterial
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.model.TagKind
import dev.taiphuong.motif.domain.taste.model.Tastes
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private const val PLANS = 200

class WishPlanTest {
    private val material =
        DesignMaterial(listOf(musicCard03, sampler01, ctaButton01), variedPresets, sampleThemeTexts)
    private val typeOfTemplate = material.templates.associate { it.id to it.type }
    private val tastes = Tastes(
        mapOf(
            Tag(TagKind.THEME, "food") to 1_000.0,
            Tag(TagKind.STYLE, "minimal") to 1_000.0,
            Tag(TagKind.TONE, "warm") to 1_000.0,
        ),
    )

    @Test
    fun `every wish holds against tastes far from it`() {
        listOf(
            DesignWishes(ComponentType.BUTTON, "travel", listOf("retro"), "neon"),
            DesignWishes(component = ComponentType.BUTTON),
            DesignWishes(component = ComponentType.CARD),
            DesignWishes(theme = "travel"),
            DesignWishes(styles = listOf("retro")),
            DesignWishes(styles = listOf("retro", "playful")),
            DesignWishes(tone = "neon"),
        ).forEach { wishes ->
            plansFor(wishes).forEach { plan ->
                val type = typeOfTemplate.getValue(plan.recipe.template)
                assertTrue(wishes.component == null || type == wishes.component, "$plan")
                assertTrue(wishes.theme == null || plan.theme == wishes.theme, "$plan")
                assertTrue(wishes.styles.isEmpty() || plan.style in wishes.styles, "$plan")
                assertTrue(wishes.tone == null || plan.tone == wishes.tone, "$plan")
            }
        }
    }

    @Test
    fun `two wished styles both come up`() {
        val plans = plansFor(DesignWishes(styles = listOf("retro", "playful")))

        assertEquals(setOf("retro", "playful"), plans.map { it.style }.toSet())
    }

    @Test
    fun `without wishes the tastes show and the type stays open`() {
        val plans = plansFor(DesignWishes())

        assertTrue(plans.count { it.theme == "food" } > PLANS / 2)
        assertTrue(plans.count { it.style == "minimal" } > PLANS / 2)
        assertTrue(plans.count { it.tone == "warm" } > PLANS / 2)
        assertEquals(setOf(sampler01.id, ctaButton01.id), templatesOf(plans))
    }

    @Test
    fun `a wish for music gets the player with and without the type card`() {
        listOf(null, ComponentType.CARD).forEach { type ->
            assertEquals(setOf(musicCard03.id), templatesOf(plansFor(DesignWishes(type, theme = "music"))))
        }
    }

    @Test
    fun `a card without a wished theme is never the player`() {
        assertEquals(setOf(sampler01.id), templatesOf(plansFor(DesignWishes(ComponentType.CARD))))
    }

    @Test
    fun `the tags hold the theme only when it was wished`() {
        plansFor(DesignWishes(theme = "travel")).forEach { plan ->
            assertEquals(listOf("travel", plan.style, plan.tone), plan.recipe.tags)
        }
        plansFor(DesignWishes()).forEach { plan ->
            assertEquals(listOf(plan.style, plan.tone), plan.recipe.tags)
        }
    }

    private fun plansFor(wishes: DesignWishes): List<PlannedDesign> =
        List(PLANS) { seed -> planDesign(material, wishes, tastes, Random(seed)) }

    private fun templatesOf(plans: List<PlannedDesign>): Set<String> = plans.map { it.recipe.template }.toSet()
}
