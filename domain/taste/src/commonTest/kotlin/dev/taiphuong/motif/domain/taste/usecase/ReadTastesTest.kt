package dev.taiphuong.motif.domain.taste.usecase

import dev.taiphuong.motif.core.testing.fake.FakeTasteRepository
import dev.taiphuong.motif.core.testing.fake.FakeTasteSettingsRepository
import dev.taiphuong.motif.domain.taste.model.Feel
import dev.taiphuong.motif.domain.taste.model.Picks
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.model.TagKind
import dev.taiphuong.motif.domain.taste.model.Tastes
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.test.runTest

private val retro = Tag(TagKind.STYLE, "retro")

class ReadTastesTest {
    private val tasteRepository = FakeTasteRepository(picks = Picks(listOf(retro)))
    private val calm = Feel(energy = 0.1f)
    private val readTastes = ReadTastes(tasteRepository, FakeTasteSettingsRepository(sliders = calm))

    @Test
    fun `tastes have the weights and the sliders`() = runTest {
        assertEquals(Tastes(mapOf(retro to 11.0), calm), readTastes())
    }

    @Test
    fun `without readable weights there are no tastes`() = runTest {
        tasteRepository.failsReads = true

        assertNull(readTastes())
    }
}
