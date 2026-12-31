package dev.taiphuong.motif.domain.generation.usecase

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.testing.fake.FakeCollectionRepository
import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fake.FakeModelEngine
import dev.taiphuong.motif.core.testing.fake.FakeModelRepository
import dev.taiphuong.motif.core.testing.fake.FakeTasteRepository
import dev.taiphuong.motif.core.testing.fake.FakeTasteSettingsRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.fixture.arrangingModel
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.core.testing.fixture.sampleReadyMade
import dev.taiphuong.motif.domain.design.model.DesignWishes
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.rule.colorBehindText
import dev.taiphuong.motif.domain.design.rule.contrastRatio
import dev.taiphuong.motif.domain.design.rule.strongestTextColor
import dev.taiphuong.motif.domain.generation.arrange.ArrangeDesign
import dev.taiphuong.motif.domain.generation.arrange.RealReply
import dev.taiphuong.motif.domain.generation.arrange.components
import dev.taiphuong.motif.domain.generation.arrange.firstScreens
import dev.taiphuong.motif.domain.generation.arrange.moreScreens
import dev.taiphuong.motif.domain.generation.engine.EngineReply
import dev.taiphuong.motif.domain.generation.engine.ModelSession
import dev.taiphuong.motif.domain.taste.usecase.RateDesign
import dev.taiphuong.motif.domain.taste.usecase.ReadTastes
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest

private const val LOWEST_CONTRAST_OF_OUR_PALETTES = 1.9

class CreatedShapesTest {
    @Test
    fun `the primary color of each real reply stands out from the page and the panel and carries text`() = runTest {
        val replies = firstScreens + moreScreens + components
        assertEquals(52, replies.size)

        replies.forEach { real ->
            val recipe = createdFrom(real)
            val primary = recipe.color("primary")
            val panel = checkNotNull(colorBehindText(recipe.tokens))

            assertTrue(contrastRatio(primary, recipe.color("bg")) >= LOWEST_CONTRAST_OF_OUR_PALETTES, real.text)
            assertTrue(contrastRatio(primary, panel) >= LOWEST_CONTRAST_OF_OUR_PALETTES, real.text)
            assertTrue(contrastRatio(strongestTextColor(primary), primary) >= 4.5, real.text)
        }
    }

    private suspend fun TestScope.createdFrom(real: RealReply): Recipe {
        val engine = FakeModelEngine()
        if (real.type == ComponentType.SCREEN) engine.queueReplies(EngineReply.Text("Look: big", stats = null))
        engine.queueReplies(EngineReply.Text(real.reply, stats = null))
        val models = FakeModelRepository(listOf(arrangingModel), allModels = listOf(arrangingModel))
        val templates = FakeTemplateRepository(listOf(musicCard03), readyMade = sampleReadyMade)
        val designs = FakeDesignRepository()
        val tastes = FakeTasteRepository()
        val session = ModelSession(engine, models, backgroundScope)
        CreateDesign(
            templates,
            ReadTastes(tastes, FakeTasteSettingsRepository()),
            GenerateRecipe(session),
            ArrangeDesign(session, templates),
            models,
            RateDesign(designs, FakeCollectionRepository(), templates, tastes),
        )(real.text, DesignWishes(real.type), random = Random(1))
        return designs.observeSavedDesigns().first().single().recipe
    }

    private fun Recipe.color(token: String): String = (tokens.getValue(token) as TokenValue.Color).hex
}
