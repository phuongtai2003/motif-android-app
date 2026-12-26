package dev.taiphuong.motif.data.design

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.taiphuong.motif.domain.design.Presets
import dev.taiphuong.motif.domain.design.TemplateManifest
import dev.taiphuong.motif.domain.design.TemplateRepository
import dev.taiphuong.motif.domain.design.TokenWording
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal class AssetTemplateRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) : TemplateRepository {
    private val manifests by lazy {
        context.assets.list("templates").orEmpty().map { parseTemplateManifest(readAsset("templates/$it")) }
    }
    private val wording by lazy { parseTokenWording(readAsset("tokens.json")) }
    private val presets by lazy { parsePresets(readAsset("presets.json")) }

    override suspend fun templates(): List<TemplateManifest> = withContext(Dispatchers.IO) { manifests }

    override suspend fun template(id: String): TemplateManifest? = templates().find { it.id == id }

    override suspend fun tokenWording(): Map<String, TokenWording> = withContext(Dispatchers.IO) { wording }

    override suspend fun presets(): Presets = withContext(Dispatchers.IO) { presets }

    private fun readAsset(path: String): String = context.assets.open(path).bufferedReader().use { it.readText() }
}
