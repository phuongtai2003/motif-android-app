package dev.taiphuong.motif.data.design

import dev.taiphuong.motif.domain.design.TemplateManifest
import dev.taiphuong.motif.domain.design.TemplateRepository
import dev.taiphuong.motif.domain.design.musicCard03
import javax.inject.Inject

internal class InMemoryTemplateRepository @Inject constructor() : TemplateRepository {
    private val templates = listOf(musicCard03)

    override suspend fun templates(): List<TemplateManifest> = templates

    override suspend fun template(id: String): TemplateManifest? = templates.find { it.id == id }
}
