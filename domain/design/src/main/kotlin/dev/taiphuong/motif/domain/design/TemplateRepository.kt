package dev.taiphuong.motif.domain.design

interface TemplateRepository {
    suspend fun templates(): List<TemplateManifest>

    suspend fun template(id: String): TemplateManifest?
}
