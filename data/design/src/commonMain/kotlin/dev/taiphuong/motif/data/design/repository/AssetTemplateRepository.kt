package dev.taiphuong.motif.data.design.repository

import dev.taiphuong.motif.data.design.PRESETS_JSON
import dev.taiphuong.motif.data.design.TEMPLATE_JSON_BY_FILE
import dev.taiphuong.motif.data.design.TOKENS_JSON
import dev.taiphuong.motif.data.design.mapper.parsePresets
import dev.taiphuong.motif.data.design.mapper.parseTemplateManifest
import dev.taiphuong.motif.data.design.mapper.parseTokenWording
import dev.taiphuong.motif.domain.design.model.Presets
import dev.taiphuong.motif.domain.design.model.TemplateManifest
import dev.taiphuong.motif.domain.design.model.TokenWording
import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal class AssetTemplateRepository : TemplateRepository {
    private val manifests by lazy { TEMPLATE_JSON_BY_FILE.values.map(::parseTemplateManifest) }
    private val wording by lazy { parseTokenWording(TOKENS_JSON) }
    private val presets by lazy { parsePresets(PRESETS_JSON) }

    override suspend fun templates(): List<TemplateManifest> = withContext(Dispatchers.Default) { manifests }

    override suspend fun template(id: String): TemplateManifest? = templates().find { it.id == id }

    override suspend fun tokenWording(): Map<String, TokenWording> = withContext(Dispatchers.Default) { wording }

    override suspend fun presets(): Presets = withContext(Dispatchers.Default) { presets }
}
