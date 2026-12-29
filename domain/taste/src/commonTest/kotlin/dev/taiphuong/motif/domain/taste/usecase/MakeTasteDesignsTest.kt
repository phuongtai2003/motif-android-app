package dev.taiphuong.motif.domain.taste.usecase

import dev.taiphuong.motif.core.testing.fake.FakeTasteRepository
import dev.taiphuong.motif.core.testing.fake.FakeTasteSettingsRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.fixture.variedPresets
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.taste.model.Feel
import dev.taiphuong.motif.domain.taste.model.Picks
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.model.TagKind
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest

class MakeTasteDesignsTest {
    private val picks = Picks(listOf(Tag(TagKind.STYLE, "retro"), Tag(TagKind.TONE, "cool")))
    private val tasteRepository = FakeTasteRepository(picks = picks)
    private val makeTasteDesigns = MakeTasteDesigns(
        FakeTemplateRepository(presets = variedPresets),
        ReadTastes(tasteRepository, FakeTasteSettingsRepository(sliders = Feel(energy = 0f))),
    )

    @Test
    fun `the designs follow the picks and the sliders`() = runTest {
        val designs = makeTasteDesigns(picks)

        assertEquals(List(5) { listOf("retro", "cool") }, designs.map { it.tags.drop(1) })
        assertEquals(List(5) { TokenValue.Option("smooth") }, designs.map { it.tokens["pressEase"] })
    }

    @Test
    fun `the designs have the picked style and tone also when the weights can't be read`() = runTest {
        tasteRepository.failsReads = true

        assertEquals(List(5) { listOf("retro", "cool") }, makeTasteDesigns(picks).map { it.tags.drop(1) })
    }
}
