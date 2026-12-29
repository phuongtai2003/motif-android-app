package dev.taiphuong.motif.domain.taste.usecase

import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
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
import dev.taiphuong.motif.domain.taste.model.Tastes
import dev.taiphuong.motif.domain.taste.rule.PageWish
import dev.taiphuong.motif.domain.taste.rule.planPage
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest

private const val SEED = 7

class AddQuickMixTest {
    private val templates = listOf(musicCard03, sampler01, ctaButton01)
    private val samples = List(10) { sampleDesign(it + 1L, title = "Sample ${it + 1}") }
    private val designRepository = FakeDesignRepository(samples, templates)
    private val addQuickMix =
        AddQuickMix(designRepository, FakeTemplateRepository(templates, presets = variedPresets))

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
}
