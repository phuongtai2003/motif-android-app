package dev.taiphuong.motif.core.testing.fake

import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.core.testing.fixture.samplePresets
import dev.taiphuong.motif.core.testing.fixture.sampleThemeTexts
import dev.taiphuong.motif.core.testing.fixture.sampleTokenWording
import dev.taiphuong.motif.domain.design.model.Presets
import dev.taiphuong.motif.domain.design.model.ReadyMade
import dev.taiphuong.motif.domain.design.model.TemplateManifest
import dev.taiphuong.motif.domain.design.model.ThemeTexts
import dev.taiphuong.motif.domain.design.model.TokenWording
import dev.taiphuong.motif.domain.design.repository.TemplateRepository

class FakeTemplateRepository(
    private val templates: List<TemplateManifest> = listOf(musicCard03),
    private val tokenWording: Map<String, TokenWording> = sampleTokenWording,
    private val presets: Presets = samplePresets,
    private val themeTexts: ThemeTexts = sampleThemeTexts,
    private val readyMade: List<ReadyMade> = emptyList(),
) : TemplateRepository {
    override suspend fun templates(): List<TemplateManifest> = templates

    override suspend fun template(id: String): TemplateManifest? = templates.find { it.id == id }

    override suspend fun tokenWording(): Map<String, TokenWording> = tokenWording

    override suspend fun presets(): Presets = presets

    override suspend fun themeTexts(): ThemeTexts = themeTexts

    override suspend fun readyMade(): List<ReadyMade> = readyMade
}
