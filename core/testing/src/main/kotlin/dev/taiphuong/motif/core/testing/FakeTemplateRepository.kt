package dev.taiphuong.motif.core.testing

import dev.taiphuong.motif.domain.design.TemplateManifest
import dev.taiphuong.motif.domain.design.TemplateRepository
import dev.taiphuong.motif.domain.design.TokenWording

class FakeTemplateRepository(
    private val templates: List<TemplateManifest> = listOf(musicCard03),
    private val tokenWording: Map<String, TokenWording> = sampleTokenWording,
) : TemplateRepository {
    override suspend fun templates(): List<TemplateManifest> = templates

    override suspend fun template(id: String): TemplateManifest? = templates.find { it.id == id }

    override suspend fun tokenWording(): Map<String, TokenWording> = tokenWording
}
