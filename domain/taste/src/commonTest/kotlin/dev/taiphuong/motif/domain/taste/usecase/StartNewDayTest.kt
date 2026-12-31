package dev.taiphuong.motif.domain.taste.usecase

import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fake.FakeTasteRepository
import dev.taiphuong.motif.core.testing.fake.FakeTasteSettingsRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.fixture.ctaButton01
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.core.testing.fixture.sampleDesign
import dev.taiphuong.motif.core.testing.fixture.sampleReadyMade
import dev.taiphuong.motif.core.testing.fixture.sampler01
import dev.taiphuong.motif.core.testing.fixture.variedPresets
import dev.taiphuong.motif.domain.design.model.DesignSource
import dev.taiphuong.motif.domain.design.repository.FeedWriteResult
import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import dev.taiphuong.motif.domain.taste.rule.OneTasteChangeAtATime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate

private val yesterday = LocalDate(2026, 12, 30)
private val today = LocalDate(2026, 12, 31)
private val tomorrow = LocalDate(2027, 1, 1)

class StartNewDayTest {
    private val templates = listOf(musicCard03, sampler01, ctaButton01)
    private val seenDesigns = List(3) { sampleDesign(it + 1L, title = "Seen ${it + 1}") }
    private val designRepository = FakeDesignRepository(templates = templates)
    private val tasteRepository = FakeTasteRepository()
    private val tasteSettingsRepository = FakeTasteSettingsRepository()
    private val startNewDay = startNewDayWith(FakeTemplateRepository(templates, presets = variedPresets))

    @Test
    fun `nothing changes on the day on which Feed started`() = runTest {
        feedWithUnseen(count = 5)
        tasteSettingsRepository.setFeedDay(today)

        assertEquals(FeedWriteResult.Written, startNewDay())

        assertEquals(emptyList(), designRepository.newDayPages)
        assertEquals(1, designRepository.observeFeedNumber().first())
    }

    @Test
    fun `any other day fills Feed up to 20 unseen designs and is stored`() = runTest {
        val mixedByUnseen = mapOf(0 to 20, 5 to 15, 25 to 0)
        listOf(yesterday, tomorrow).forEach { feedDay ->
            mixedByUnseen.forEach { (unseen, mixed) ->
                designRepository.newDayPages.clear()
                feedWithUnseen(unseen)
                tasteSettingsRepository.setFeedDay(feedDay)

                assertEquals(FeedWriteResult.Written, startNewDay())

                assertEquals(mixed, designRepository.newDayPages.single().size)
                assertEquals(unseen + mixed, designRepository.unseenInFeed())
                assertEquals(2, designRepository.observeFeedNumber().first())
                assertEquals(today, tasteSettingsRepository.feedDay())
            }
        }
    }

    @Test
    fun `a Feed without a day starts too`() = runTest {
        feedWithUnseen(count = 5)

        assertEquals(FeedWriteResult.Written, startNewDay())

        assertEquals(15, designRepository.newDayPages.single().size)
        assertEquals(today, tasteSettingsRepository.feedDay())
    }

    @Test
    fun `a day that was forgotten starts again on the same date with the night designs first`() = runTest {
        feedWithUnseen(count = 5)
        tasteSettingsRepository.setFeedDay(today)
        val nightDesigns = List(2) { sampleDesign(it + 50L, title = "Night $it").recipe }
        designRepository.addToFeed(nightDesigns, DesignSource.DAILY)
        tasteSettingsRepository.setFeedDay(null)

        assertEquals(FeedWriteResult.Written, startNewDay())

        val first = designRepository.observeFirstOfFeed(type = null).first()
        assertEquals("Night 0", first?.let { designRepository.design(it) }?.title)
        assertEquals(today, tasteSettingsRepository.feedDay())
    }

    @Test
    fun `a new day that fails leaves Feed and the day and the next call starts it`() = runTest {
        val failures = listOf<(Boolean) -> Unit>(
            { tasteRepository.failsReads = it },
            { designRepository.failsReads = it },
            { designRepository.failsWrites = it },
        )
        failures.forEach { setFailing ->
            feedWithUnseen(count = 5)
            tasteSettingsRepository.setFeedDay(yesterday)
            setFailing(true)

            assertEquals(FeedWriteResult.Failed, startNewDay())
            assertEquals(1, designRepository.observeFeedNumber().first())
            assertEquals(yesterday, tasteSettingsRepository.feedDay())

            setFailing(false)
            assertEquals(FeedWriteResult.Written, startNewDay())
            assertEquals(20, designRepository.unseenInFeed())
            assertEquals(today, tasteSettingsRepository.feedDay())
        }
    }

    @Test
    fun `with ready-made designs a new day stores a mixed page`() = runTest {
        feedWithUnseen(count = 0)
        val repository = FakeTemplateRepository(templates, presets = variedPresets, readyMade = sampleReadyMade)

        startNewDayWith(repository)()

        assertMixedPage(designRepository.newDayPages.single())
    }

    private fun startNewDayWith(templateRepository: TemplateRepository) = StartNewDay(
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

    private suspend fun feedWithUnseen(count: Int) {
        designRepository.setDesigns(seenDesigns + List(count) { sampleDesign(it + 10L, title = "Unseen $it") })
        designRepository.markSeen(seenDesigns.map { it.id }.toSet())
    }
}
