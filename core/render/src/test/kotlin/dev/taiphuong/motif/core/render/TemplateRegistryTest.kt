package dev.taiphuong.motif.core.render

import dev.taiphuong.motif.domain.design.musicCard03
import kotlin.test.assertContains
import org.junit.Test

class TemplateRegistryTest {
    private val manifests = listOf(musicCard03)

    @Test
    fun `every manifest has a template`() {
        manifests.forEach { manifest -> assertContains(templateRegistry.keys, manifest.id) }
    }
}
