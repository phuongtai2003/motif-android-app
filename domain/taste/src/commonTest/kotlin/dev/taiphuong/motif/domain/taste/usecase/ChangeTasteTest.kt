package dev.taiphuong.motif.domain.taste.usecase

import dev.taiphuong.motif.core.testing.fake.FakeCollectionRepository
import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fake.FakeTasteRepository
import dev.taiphuong.motif.core.testing.fake.FakeTasteSettingsRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.fixture.sampleDesign
import dev.taiphuong.motif.domain.taste.model.DesignRating
import dev.taiphuong.motif.domain.taste.model.Feel
import dev.taiphuong.motif.domain.taste.model.Picks
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.model.TagKind
import dev.taiphuong.motif.domain.taste.model.TasteChange
import dev.taiphuong.motif.domain.taste.repository.TasteRepository
import dev.taiphuong.motif.domain.taste.repository.TasteSettingsRepository
import dev.taiphuong.motif.domain.taste.repository.TasteWriteResult
import dev.taiphuong.motif.domain.taste.rule.OneTasteChangeAtATime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

private const val SLOW_WRITE_MILLIS = 1_000L

@OptIn(ExperimentalCoroutinesApi::class)
class ChangeTasteTest {
    private val music = Tag(TagKind.THEME, "music")
    private val travel = Tag(TagKind.THEME, "travel")
    private val neon = Tag(TagKind.STYLE, "neon")
    private val warm = Tag(TagKind.TONE, "warm")
    private val calm = Feel(energy = 0.1f)
    private val lively = Feel(energy = 0.9f)
    private val tastes = FakeTasteRepository(mapOf(neon to 2.0), Picks(listOf(music, travel, neon)))
    private val settings = FakeTasteSettingsRepository(sliders = calm)
    private val changeTaste = ChangeTaste(tastes, settings, OneTasteChangeAtATime())
    private val eachChange = listOf(
        TasteChange.Toggle(music),
        TasteChange.Slide(lively),
        TasteChange.StartOver(Picks(listOf(warm)), lively),
        TasteChange.Reset,
    )

    @Test
    fun `a pick is stored and taken back and Feed starts again`() = runTest {
        assertEquals(TasteWriteResult.Written, changeTaste(TasteChange.Toggle(warm)))
        assertEquals(TasteWriteResult.Written, changeTaste(TasteChange.Toggle(music)))

        assertEquals(Picks(listOf(travel, neon, warm)), tastes.picks())
        assertTrue(settings.wantsFreshFeed())
    }

    @Test
    fun `a moved slider is stored and Feed starts again`() = runTest {
        assertEquals(TasteWriteResult.Written, changeTaste(TasteChange.Slide(lively)))

        assertEquals(lively, settings.feel())
        assertTrue(settings.wantsFreshFeed())
    }

    @Test
    fun `starting over replaces picks and sliders and keeps what was learned`() = runTest {
        tastes.replaceAnswers(listOf(neon))

        assertEquals(TasteWriteResult.Written, changeTaste(TasteChange.StartOver(Picks(listOf(warm)), lively)))

        assertEquals(Picks(listOf(warm)), tastes.picks())
        assertEquals(mapOf(neon to 3.0, warm to 11.0), tastes.weights())
        assertEquals(lively, settings.feel())
        assertTrue(settings.wantsFreshFeed())
    }

    @Test
    fun `a reset forgets everything and puts the sliders in the middle`() = runTest {
        assertEquals(TasteWriteResult.Written, changeTaste(TasteChange.Reset))

        assertEquals(Picks(), tastes.picks())
        assertEquals(emptyMap(), tastes.weights())
        assertEquals(Feel(), settings.feel())
        assertTrue(settings.wantsFreshFeed())
    }

    @Test
    fun `the last pick and a pick too many and the same feel change nothing`() = runTest {
        val fiveThemes = List(5) { Tag(TagKind.THEME, "theme $it") }
        tastes.replacePicks(Picks(fiveThemes + neon))
        val changes = listOf(TasteChange.Toggle(neon), TasteChange.Toggle(music), TasteChange.Slide(calm))

        assertEquals(List(3) { TasteWriteResult.Written }, changes.map { changeTaste(it) })

        assertEquals(Picks(fiveThemes + neon), tastes.picks())
        assertEquals(calm, settings.feel())
        assertFalse(settings.wantsFreshFeed())
    }

    @Test
    fun `picks that can't be read fail and stay`() = runTest {
        tastes.failsReads = true

        assertEquals(TasteWriteResult.Failed, changeTaste(TasteChange.Toggle(music)))

        tastes.failsReads = false
        assertEquals(Picks(listOf(music, travel, neon)), tastes.picks())
        assertFalse(settings.wantsFreshFeed())
    }

    @Test
    fun `nothing changes when the wish can't be stored`() = runTest {
        val withoutWishes = object : TasteSettingsRepository by settings {
            override suspend fun setWantsFreshFeed(isWanted: Boolean) = TasteWriteResult.Failed
        }

        val results = eachChange.map { ChangeTaste(tastes, withoutWishes, OneTasteChangeAtATime())(it) }

        assertEquals(List(4) { TasteWriteResult.Failed }, results)
        assertOldTaste()
        assertFalse(settings.wantsFreshFeed())
    }

    @Test
    fun `a failed change leaves the old taste and the wish from before`() = runTest {
        tastes.failsWrites = true
        val withoutSliders = object : TasteSettingsRepository by settings {
            override suspend fun setFeel(feel: Feel) = TasteWriteResult.Failed
        }

        listOf(false, true).forEach { wasWanted ->
            settings.setWantsFreshFeed(wasWanted)
            eachChange.forEach { change ->
                assertEquals(
                    TasteWriteResult.Failed,
                    ChangeTaste(tastes, withoutSliders, OneTasteChangeAtATime())(change),
                )
                assertOldTaste()
                assertEquals(wasWanted, settings.wantsFreshFeed())
            }
        }
    }

    @Test
    fun `the old sliders come back when the database fails`() = runTest {
        tastes.failsWrites = true

        listOf(TasteChange.StartOver(Picks(listOf(warm)), lively), TasteChange.Reset).forEach { change ->
            assertEquals(TasteWriteResult.Failed, changeTaste(change))
            assertOldTaste()
            assertFalse(settings.wantsFreshFeed())
        }
    }

    @Test
    fun `a running and a waiting change are whole when their screen closes`() = runTest {
        val slowTastes = object : TasteRepository by tastes {
            override suspend fun replacePicks(picks: Picks): TasteWriteResult {
                delay(SLOW_WRITE_MILLIS)
                return tastes.replacePicks(picks)
            }
        }
        val changeTaste = ChangeTaste(slowTastes, settings, OneTasteChangeAtATime())
        val screen = launch {
            launch { changeTaste(TasteChange.StartOver(Picks(listOf(warm)), lively)) }
            launch { changeTaste(TasteChange.Toggle(music)) }
        }
        runCurrent()

        screen.cancel()
        advanceUntilIdle()

        assertEquals(Picks(listOf(warm, music)), tastes.picks())
        assertEquals(lively, settings.feel())
        assertTrue(settings.wantsFreshFeed())
    }

    @Test
    fun `an unsave after a reset takes nothing back and a new save teaches again`() = runTest {
        val design = sampleDesign(id = 1, title = "Design").run { copy(recipe = recipe.copy(tags = listOf("warm"))) }
        val designs = FakeDesignRepository(listOf(design))
        val collections = FakeCollectionRepository(listOf(design))
        val rateDesign = RateDesign(designs, collections, FakeTemplateRepository(), tastes)
        rateDesign(DesignRating.Save(design.id))

        changeTaste(TasteChange.Reset)
        rateDesign(DesignRating.Unsave(design.id))
        assertEquals(emptyMap(), tastes.weights())

        rateDesign(DesignRating.Save(design.id))
        assertEquals(mapOf(warm to 2.0), tastes.weights())
    }

    private suspend fun assertOldTaste() {
        assertEquals(Picks(listOf(music, travel, neon)), tastes.picks())
        assertEquals(mapOf(music to 11.0, travel to 11.0, neon to 13.0), tastes.weights())
        assertEquals(calm, settings.feel())
    }
}
