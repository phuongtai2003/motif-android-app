package dev.taiphuong.motif.domain.taste.usecase

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fake.FakeTasteRepository
import dev.taiphuong.motif.core.testing.fake.FakeTasteSettingsRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.fixture.ctaButton01
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.core.testing.fixture.sampleDesign
import dev.taiphuong.motif.core.testing.fixture.sampleReadyMade
import dev.taiphuong.motif.core.testing.fixture.sampleThemeTexts
import dev.taiphuong.motif.core.testing.fixture.sampler01
import dev.taiphuong.motif.core.testing.fixture.variedPresets
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.repository.FeedWriteResult
import dev.taiphuong.motif.domain.taste.model.DesignMaterial
import dev.taiphuong.motif.domain.taste.model.Feel
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.model.TagKind
import dev.taiphuong.motif.domain.taste.model.Tastes
import dev.taiphuong.motif.domain.taste.rule.PageWish
import dev.taiphuong.motif.domain.taste.rule.planPage
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

private const val SEED = 7

class AddQuickMixTest {
    private val templates = listOf(musicCard03, sampler01, ctaButton01)
    private val samples = List(10) { sampleDesign(it + 1L, title = "Sample ${it + 1}") }
    private val designRepository = FakeDesignRepository(samples, templates)
    private val templateRepository = FakeTemplateRepository(templates, presets = variedPresets)
    private val tasteRepository = FakeTasteRepository()
    private val tasteSettingsRepository = FakeTasteSettingsRepository()
    private val readTastes = ReadTastes(tasteRepository, tasteSettingsRepository)
    private val addQuickMix = AddQuickMix(designRepository, planFeedPageWith(readTastes))

    @Test
    fun `20 designs of the type are stored in one call`() = runTest {
        val result = addQuickMix(ComponentType.BUTTON, Random(SEED))

        assertEquals(FeedWriteResult.Written, result)
        assertEquals(List(20) { ctaButton01.id }, designRepository.addedPages.single().map { it.template })
    }

    @Test
    fun `the page is planned after ten samples and comes after them`() = runTest {
        val wish = PageWish(type = null, Tastes(), newestFirst = samples.reversed())
        val page = planPage(DesignMaterial(templates, variedPresets, sampleThemeTexts), wish, Random(SEED))

        addQuickMix(type = null, Random(SEED))

        val feed = designRepository.newestOfFeed(count = 100).reversed().map { it.recipe }
        assertEquals(samples.map { it.recipe } + page, feed)
    }

    @Test
    fun `a page that can't be written fails and adds nothing`() = runTest {
        designRepository.failsWrites = true

        val result = addQuickMix(type = null, Random(SEED))

        assertEquals(FeedWriteResult.Failed, result)
        assertEquals(samples.reversed(), designRepository.newestOfFeed(count = 100))
    }

    @Test
    fun `most designs have the style with a high weight`() = runTest {
        val likesRetro = FakeTasteRepository(learned = mapOf(Tag(TagKind.STYLE, "retro") to 100.0))

        val readTastesOfRetro = ReadTastes(likesRetro, tasteSettingsRepository)
        AddQuickMix(designRepository, planFeedPageWith(readTastesOfRetro))(type = null, Random(SEED))

        val retroCount = designRepository.addedPages.single().count { "retro" in it.tags }
        assertTrue(retroCount > 10, "$retroCount of 20 designs are retro")
    }

    @Test
    fun `calm sliders give slow and smooth presses`() = runTest {
        tasteSettingsRepository.setFeel(Feel(energy = 0f))

        addQuickMix(type = null, Random(SEED))

        designRepository.addedPages.single().map { it.tokens }.forEach { tokens ->
            assertEquals(TokenValue.Option("smooth"), tokens["pressEase"])
            assertTrue(assertIs<TokenValue.Number>(tokens["pressDuration"]).value in 400..600)
        }
    }

    @Test
    fun `weights that can't be read fail and add nothing`() = runTest {
        tasteRepository.failsReads = true

        val result = addQuickMix(type = null, Random(SEED))

        assertEquals(FeedWriteResult.Failed, result)
        assertEquals(emptyList(), designRepository.addedPages)
    }

    @Test
    fun `with ready-made designs a quick mix stores a mixed page`() = runTest {
        val repository = FakeTemplateRepository(templates, presets = variedPresets, readyMade = sampleReadyMade)

        AddQuickMix(designRepository, PlanFeedPage(designRepository, repository, readTastes))(type = null, Random(SEED))

        assertMixedPage(designRepository.addedPages.single())
    }

    private fun planFeedPageWith(readTastes: ReadTastes) =
        PlanFeedPage(designRepository, templateRepository, readTastes)
}
