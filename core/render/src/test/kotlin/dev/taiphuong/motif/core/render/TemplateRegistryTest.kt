package dev.taiphuong.motif.core.render

import kotlin.test.assertEquals
import org.junit.Test

class TemplateRegistryTest {
    @Test
    fun `the manifest files and the registry have the same template ids`() {
        assertEquals(templateFiles.map { it.id }.toSet(), templateRegistry.keys)
    }
}
