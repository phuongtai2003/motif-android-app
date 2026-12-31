package dev.taiphuong.motif.domain.taste.usecase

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
import dev.taiphuong.motif.domain.design.repository.FeedWriteResult
import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import dev.taiphuong.motif.domain.taste.model.DesignMaterial
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.model.TagKind
import dev.taiphuong.motif.domain.taste.model.TasteChange
import dev.taiphuong.motif.domain.taste.model.Tastes
import dev.taiphuong.motif.domain.taste.rule.OneTasteChangeAtATime
import dev.taiphuong.motif.domain.taste.rule.PageWish
import dev.taiphuong.motif.domain.taste.rule.planPage
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate

private const val SEED = 7
private val today = LocalDate(2026, 12, 31)

class StartFeedAgainTest {
    private val templates = listOf(musicCard03, sampler01, ctaButton01)
    private val oldDesigns = List(10) { sampleDesign(it + 1L, title = "Old ${it + 1}") }
    private val designRepository = FakeDesignRepository(oldDesigns, templates)
    private val tasteRepository = FakeTasteRepository()
    private val tasteSettingsRepository = FakeTasteSettingsRepository(wantsFreshFeed = true)
    private val startFeedAgain = startFeedAgainWith(FakeTemplateRepository(templates, presets = variedPresets))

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
        assertEquals(today, tasteSettingsRepository.feedDay())
    }

    @Test
    fun `a page that can't be written leaves the old feed and the wish as it was before`() = runTest {
        designRepository.failsWrites = true

        listOf(true, false).forEach { wasWanted ->
            tasteSettingsRepository.setWantsFreshFeed(wasWanted)

            assertEquals(FeedWriteResult.Failed, startFeedAgain())

            assertEquals(oldDesigns.reversed(), designRepository.newestOfFeed(count = 100))
            assertEquals(wasWanted, tasteSettingsRepository.wantsFreshFeed())
            assertNull(tasteSettingsRepository.feedDay())
        }
    }

    @Test
    fun `a wish that can't be taken away leaves the old feed and writes no page`() = runTest {
        tasteSettingsRepository.failsWrites = true

        assertEquals(FeedWriteResult.Failed, startFeedAgain())

        assertEquals(emptyList(), designRepository.freshPages)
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

    @Test
    fun `with ready-made designs a changed taste starts Feed again with a mixed page`() = runTest {
        val repository = FakeTemplateRepository(templates, presets = variedPresets, readyMade = sampleReadyMade)
        tasteSettingsRepository.setWantsFreshFeed(false)
        ChangeTaste(tasteRepository, tasteSettingsRepository, OneTasteChangeAtATime())(
            TasteChange.Toggle(Tag(TagKind.THEME, "food")),
        )

        assertTrue(tasteSettingsRepository.wantsFreshFeed())
        startFeedAgainWith(repository)(random = Random(SEED))

        assertMixedPage(designRepository.freshPages.single())
    }

    private fun startFeedAgainWith(templateRepository: TemplateRepository) = StartFeedAgain(
        designRepository,
        PlanFeedPage(
            designRepository,
            templateRepository,
            ReadTastes(tasteRepository, tasteSettingsRepository),
        ),
        tasteSettingsRepository,
        OneTasteChangeAtATime(),
        today = { today },
    )
}
