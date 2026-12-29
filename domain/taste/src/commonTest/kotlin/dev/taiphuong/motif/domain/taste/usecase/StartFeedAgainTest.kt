package dev.taiphuong.motif.domain.taste.usecase

import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fake.FakeTasteRepository
import dev.taiphuong.motif.core.testing.fake.FakeTasteSettingsRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.fixture.ctaButton01
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.core.testing.fixture.sampleDesign
import dev.taiphuong.motif.core.testing.fixture.sampleThemeTexts
import dev.taiphuong.motif.core.testing.fixture.sampler01
import dev.taiphuong.motif.core.testing.fixture.variedPresets
import dev.taiphuong.motif.domain.design.repository.FeedWriteResult
import dev.taiphuong.motif.domain.taste.model.DesignMaterial
import dev.taiphuong.motif.domain.taste.model.Tastes
import dev.taiphuong.motif.domain.taste.rule.PageWish
import dev.taiphuong.motif.domain.taste.rule.planPage
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

private const val SEED = 7

class StartFeedAgainTest {
    private val templates = listOf(musicCard03, sampler01, ctaButton01)
    private val oldDesigns = List(10) { sampleDesign(it + 1L, title = "Old ${it + 1}") }
    private val designRepository = FakeDesignRepository(oldDesigns, templates)
    private val tasteRepository = FakeTasteRepository()
    private val tasteSettingsRepository = FakeTasteSettingsRepository(wantsFreshFeed = true)
    private val startFeedAgain = StartFeedAgain(
        designRepository,
        FakeTemplateRepository(templates, presets = variedPresets),
        tasteSettingsRepository,
        ReadTastes(tasteRepository, tasteSettingsRepository),
    )

    @Test
    fun `the feed holds only the new page with the first designs at its start and the wish is gone`() = runTest {
        val wish = PageWish(type = null, Tastes(), newestFirst = emptyList())
        val material = DesignMaterial(templates, variedPresets, sampleThemeTexts)
        val firstDesigns = planPage(material, wish, Random(SEED)).take(5)

        val result = startFeedAgain(firstDesigns, Random(SEED))

        val feed = designRepository.newestOfFeed(count = 100).reversed().map { it.recipe }
        assertEquals(FeedWriteResult.Written, result)
        assertEquals(20, feed.size)
        assertEquals(firstDesigns, feed.take(5))
        assertFalse(tasteSettingsRepository.wantsFreshFeed())
    }

    @Test
    fun `a page that can't be written leaves the old feed and the wish`() = runTest {
        designRepository.failsWrites = true

        assertEquals(FeedWriteResult.Failed, startFeedAgain())

        assertEquals(oldDesigns.reversed(), designRepository.newestOfFeed(count = 100))
        assertTrue(tasteSettingsRepository.wantsFreshFeed())
    }

    @Test
    fun `weights that can't be read leave the old feed and the wish`() = runTest {
        tasteRepository.failsReads = true

        assertEquals(FeedWriteResult.Failed, startFeedAgain())

        assertEquals(oldDesigns.reversed(), designRepository.newestOfFeed(count = 100))
        assertTrue(tasteSettingsRepository.wantsFreshFeed())
    }
}
