package dev.taiphuong.motif.domain.taste.usecase

import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fake.FakeTasteRepository
import dev.taiphuong.motif.core.testing.fake.FakeTasteSettingsRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.core.testing.fixture.sampleDesign
import dev.taiphuong.motif.core.testing.fixture.variedPresets
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.repository.DesignRepository
import dev.taiphuong.motif.domain.design.repository.FeedWriteResult
import dev.taiphuong.motif.domain.taste.model.Picks
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.model.TagKind
import dev.taiphuong.motif.domain.taste.model.TasteChange
import dev.taiphuong.motif.domain.taste.repository.TasteRepository
import dev.taiphuong.motif.domain.taste.repository.TasteWriteResult
import dev.taiphuong.motif.domain.taste.rule.OneTasteChangeAtATime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class FreshFeedWishTest {
    private val music = Tag(TagKind.THEME, "music")
    private val designs = FakeDesignRepository(listOf(sampleDesign(1, "Old")), listOf(musicCard03))
    private val templates = FakeTemplateRepository(listOf(musicCard03), presets = variedPresets)
    private val tastes = FakeTasteRepository()

    private val oneAtATime = OneTasteChangeAtATime()

    @Test
    fun `a pick that is made while Feed starts again waits for it and keeps its wish`() = runTest {
        val settings = FakeTasteSettingsRepository(wantsFreshFeed = true)
        val pageIsPlanned = CompletableDeferred<Unit>()
        val mayWrite = CompletableDeferred<Unit>()
        val slowDesigns = object : DesignRepository by designs {
            override suspend fun startFeedAgain(recipes: List<Recipe>): FeedWriteResult {
                pageIsPlanned.complete(Unit)
                mayWrite.await()
                return designs.startFeedAgain(recipes)
            }
        }
        val readTastes = ReadTastes(tastes, settings)
        val start =
            launch {
                StartFeedAgain(slowDesigns, PlanFeedPage(slowDesigns, templates, readTastes), settings, oneAtATime)()
            }
        pageIsPlanned.await()

        val change = launch { ChangeTaste(tastes, settings, oneAtATime)(TasteChange.Toggle(music)) }
        runCurrent()
        assertEquals(Picks(), tastes.picks())
        mayWrite.complete(Unit)
        joinAll(start, change)

        assertEquals(1, designs.freshPages.size)
        assertEquals(Picks(listOf(music)), tastes.picks())
        assertTrue(settings.wantsFreshFeed())
    }

    @Test
    fun `Feed that shows while a pick is stored waits for it and starts again with that pick`() = runTest {
        val settings = FakeTasteSettingsRepository()
        val mayStore = CompletableDeferred<Unit>()
        var picksOfPage: Picks? = null
        val slowTastes = object : TasteRepository by tastes {
            override suspend fun setPicked(tag: Tag, isPicked: Boolean): TasteWriteResult {
                mayStore.await()
                return tastes.setPicked(tag, isPicked)
            }

            override suspend fun weights(): Map<Tag, Double>? {
                picksOfPage = tastes.picks()
                return tastes.weights()
            }
        }
        val readTastes = ReadTastes(slowTastes, settings)
        val change = launch { ChangeTaste(slowTastes, settings, oneAtATime)(TasteChange.Toggle(music)) }
        runCurrent()
        assertTrue(settings.wantsFreshFeed())

        val start =
            launch { StartFeedAgain(designs, PlanFeedPage(designs, templates, readTastes), settings, oneAtATime)() }
        runCurrent()
        assertEquals(emptyList(), designs.freshPages)
        mayStore.complete(Unit)
        joinAll(change, start)

        assertEquals(1, designs.freshPages.size)
        assertEquals(Picks(listOf(music)), picksOfPage)
        assertFalse(settings.wantsFreshFeed())
    }
}
