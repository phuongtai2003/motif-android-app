package dev.taiphuong.motif.domain.taste.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PicksTest {
    @Test
    fun `5 themes and 3 styles and 3 tones can be picked and one more changes nothing`() {
        mapOf(TagKind.THEME to 5, TagKind.STYLE to 3, TagKind.TONE to 3).forEach { (kind, most) ->
            val tags = List(most + 1) { Tag(kind, "tag $it") }
            val full = tags.take(most).fold(Picks()) { picks, tag ->
                assertTrue(picks.canAdd(kind))
                picks.toggled(tag)
            }

            assertFalse(full.canAdd(kind))
            assertEquals(Picks(tags.take(most)), full.toggled(tags.last()))
        }
    }

    @Test
    fun `a full kind leaves room for the others`() {
        val styles = List(3) { Tag(TagKind.STYLE, "style $it") }
        val warm = Tag(TagKind.TONE, "warm")

        val picks = Picks(styles).toggled(warm)

        assertEquals(listOf("warm"), picks.namesOf(TagKind.TONE))
        assertEquals(listOf("style 0", "style 1", "style 2"), picks.namesOf(TagKind.STYLE))
    }

    @Test
    fun `a second tap takes a pick away also when nothing more can be added`() {
        val styles = List(3) { Tag(TagKind.STYLE, "style $it") }

        assertEquals(Picks(styles.drop(1)), Picks(styles).toggled(styles.first()))
    }
}
