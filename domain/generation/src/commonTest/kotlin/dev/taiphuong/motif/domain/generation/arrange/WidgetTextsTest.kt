package dev.taiphuong.motif.domain.generation.arrange

import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.design.widget.readWidget
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class WidgetTextsTest {
    @Test
    fun `a caption up to 24 characters stays and 25 is unusable`() {
        assertNotNull(widget(WidgetKind.CLOCK, "art: 🦉\nlabel: ${"a".repeat(24)}").withCheckedTexts())
        assertNull(widget(WidgetKind.CLOCK, "art: 🦉\nlabel: ${"a".repeat(25)}").withCheckedTexts())
    }

    @Test
    fun `a caption with a digit weekday month number word noon or midnight is unusable`() {
        val bad = listOf(
            "At 5 pm",
            "Monday vibe",
            "Hello May",
            "One slow morning",
            "Always five",
            "Twelve tones",
            "High noon",
            "Midnight sky",
        )
        val good = listOf(
            "Soft moment",
            "Morning sun",
            "Lonely garden",
            "Maybe later",
            "Afternoon sky",
            "Deep shadows",
        )

        bad.forEach { label ->
            assertNull(widget(WidgetKind.CLOCK, "art: 🦉\nlabel: $label").withCheckedTexts(), label)
        }
        good.forEach { label ->
            assertNotNull(widget(WidgetKind.CLOCK, "art: 🦉\nlabel: $label").withCheckedTexts(), label)
        }
    }

    @Test
    fun `a countdown may repeat a number of the request such as GTA 6 but not another number`() {
        val gta = widget(WidgetKind.COUNTDOWN, "art: 🎮\nlabel: days to GTA 6")
        val extraNumber = widget(WidgetKind.COUNTDOWN, "art: 🎮\nlabel: 12 days to GTA 6")

        assertNotNull(gta.withCheckedTexts("countdown widget for GTA 6"))
        assertNull(gta.withCheckedTexts("countdown widget for my game"))
        assertNull(extraNumber.withCheckedTexts("countdown widget for GTA 6"))
        assertNull(widget(WidgetKind.CLOCK, "art: 🎮\nlabel: GTA 6").withCheckedTexts("clock widget for GTA 6"))
    }

    @Test
    fun `quote lines drop digits lines over 60 characters dash signatures and two capitalized words after the first`() {
        val lines = listOf(
            "a".repeat(60),
            "a".repeat(61),
            "Wait 5 minutes and breathe.",
            "Be kind always. — Seneca",
            "Dream big - Maya",
            "As Albert Einstein once said.",
            "A well-known path leads home.",
            "Breathe deep. Walk slow.",
            "Salt air cleanses every weary thought.",
            "Peace settles where the vastness begins.",
            "Waves speak secrets only the water hears.",
            "Current guides the journey to the edge.",
            "Beneath the surface a silent world waits.",
            "The horizon pulls the restless soul home.",
        )
        val reply = "art: 🌊\nlabel: Daily Tide\n" + lines.joinToString("\n") { "title: $it" }

        val checked = assertNotNull(widget(WidgetKind.QUOTE, reply).withCheckedTexts())
        val kept = checked.rows.flatMap { it.blocks }.single { it.kind == BlockKind.HEADING }.lines.map { it.first() }

        assertEquals(7, kept.size)
        assertEquals(
            listOf(
                "a".repeat(60),
                "A well-known path leads home.",
                "Breathe deep. Walk slow.",
                "Salt air cleanses every weary thought.",
                "Peace settles where the vastness begins.",
                "Waves speak secrets only the water hears.",
                "Current guides the journey to the edge.",
            ),
            kept,
        )
    }

    @Test
    fun `a quote with three usable lines stays and two is unusable`() {
        val three = "art: 🌊\nlabel: Daily Tide\ntitle: One calm wave.\ntitle: Soft salt air.\ntitle: Rest in blue."
        val two = "art: 🌊\nlabel: Daily Tide\ntitle: One calm wave.\ntitle: Soft salt air.\ntitle: Wait 5 minutes."

        assertNotNull(widget(WidgetKind.QUOTE, three).withCheckedTexts())
        assertNull(widget(WidgetKind.QUOTE, two).withCheckedTexts())
    }

    private fun widget(kind: WidgetKind, lines: String) = checkNotNull(readWidget(lines, kind))
}
