package dev.taiphuong.motif.feature.onboarding.impl.component

import dev.taiphuong.motif.domain.taste.model.TagKind
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject

private const val ASSETS = "../../../data/design/assets"

class TasteNamesTest {
    @Test
    fun `each theme, style and tone of the asset files has a name to show`() {
        assertEquals(namesIn("theme-texts.json", "themes"), TagKind.THEME.displayNames.keys)
        assertEquals(namesIn("presets.json", "styles"), TagKind.STYLE.displayNames.keys)
        assertEquals(namesIn("presets.json", "tones"), TagKind.TONE.displayNames.keys)
    }

    @Test
    fun `each theme has an icon`() {
        assertEquals(TagKind.THEME.displayNames.keys, themeIcons.keys)
    }

    private fun namesIn(file: String, part: String): Set<String> =
        Json.parseToJsonElement(File("$ASSETS/$file").readText()).jsonObject.getValue(part).jsonObject.keys
}
