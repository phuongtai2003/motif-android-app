package dev.taiphuong.motif.core.testing

import dev.taiphuong.motif.domain.design.TemplateManifest
import dev.taiphuong.motif.domain.design.TemplateRepository
import dev.taiphuong.motif.domain.design.musicCard03

class FakeTemplateRepository(
    private val templates: List<TemplateManifest> = listOf(musicCard03),
) : TemplateRepository {
    override suspend fun templates(): List<TemplateManifest> = templates

    override suspend fun template(id: String): TemplateManifest? = templates.find { it.id == id }
}
