package dev.taiphuong.motif.domain.design.repository

import dev.taiphuong.motif.domain.design.model.Presets
import dev.taiphuong.motif.domain.design.model.ReadyMade
import dev.taiphuong.motif.domain.design.model.TemplateManifest
import dev.taiphuong.motif.domain.design.model.ThemeTexts
import dev.taiphuong.motif.domain.design.model.TokenWording

interface TemplateRepository {
    suspend fun templates(): List<TemplateManifest>

    suspend fun template(id: String): TemplateManifest?

    suspend fun tokenWording(): Map<String, TokenWording>

    suspend fun presets(): Presets

    suspend fun themeTexts(): ThemeTexts

    suspend fun readyMade(): List<ReadyMade>
}
