package dev.taiphuong.motif.domain.taste.usecase

import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fake.FakeTasteRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.fixture.ctaButton01
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.core.testing.fixture.sampleDesign
import dev.taiphuong.motif.core.testing.fixture.sampleThemeTexts
import dev.taiphuong.motif.core.testing.fixture.sampler01
import dev.taiphuong.motif.core.testing.fixture.variedPresets
import dev.taiphuong.motif.domain.design.model.ComponentType
import dev.taiphuong.motif.domain.design.repository.FeedWriteResult
import dev.taiphuong.motif.domain.taste.model.DesignMaterial
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.model.TagKind
import dev.taiphuong.motif.domain.taste.model.Tastes
import dev.taiphuong.motif.domain.taste.rule.PageWish
import dev.taiphuong.motif.domain.taste.rule.planPage
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

private const val SEED = 7

class AddQuickMixTest {
    private val templates = listOf(musicCard03, sampler01, ctaButton01)
    private val samples = List(10) { sampleDesign(it + 1L, title = "Sample ${it + 1}") }
    private val designRepository = FakeDesignRepository(samples, templates)
    private val templateRepository = FakeTemplateRepository(templates, presets = variedPresets)
    private val tasteRepository = FakeTasteRepository()
    private val addQuickMix = AddQuickMix(designRepository, templateRepository, tasteRepository)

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

        AddQuickMix(designRepository, templateRepository, likesRetro)(type = null, Random(SEED))

        val retroCount = designRepository.addedPages.single().count { "retro" in it.tags }
        assertTrue(retroCount > 10, "$retroCount of 20 designs are retro")
    }

    @Test
    fun `weights that can't be read fail and add nothing`() = runTest {
        tasteRepository.failsReads = true

        val result = addQuickMix(type = null, Random(SEED))

        assertEquals(FeedWriteResult.Failed, result)
        assertEquals(emptyList(), designRepository.addedPages)
    }
}
