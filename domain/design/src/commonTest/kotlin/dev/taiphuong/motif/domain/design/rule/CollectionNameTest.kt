package dev.taiphuong.motif.domain.design.rule

import kotlin.test.Test
import kotlin.test.assertEquals

class CollectionNameTest {
    @Test
    fun `the spaces around a name are taken away`() {
        assertEquals(
            CollectionNameCheck.Good("Music app"),
            checkCollectionName(" Music app ", otherNames = emptyList()),
        )
    }

    @Test
    fun `a name that is empty or only spaces is refused`() {
        assertEquals(CollectionNameProblem.EMPTY, problemOf(""))
        assertEquals(CollectionNameProblem.EMPTY, problemOf("   "))
    }

    @Test
    fun `a name has at most 30 characters without the spaces around it`() {
        assertEquals(null, problemOf(" ${"a".repeat(30)} "))
        assertEquals(CollectionNameProblem.TOO_LONG, problemOf("a".repeat(31)))
    }

    @Test
    fun `a name that differs from another one only in upper and lower case is refused`() {
        assertEquals(CollectionNameProblem.TAKEN, problemOf("music APP", "Travel", "Music app"))
        assertEquals(CollectionNameProblem.TAKEN, problemOf("été", "ÉTÉ"))
    }

    @Test
    fun `a name with an invisible character is refused`() {
        val refusedNames = listOf(
            "\u200B",
            "Jazz\u200B",
            "Jazz \u202Emood",
            "Jazz\tmood",
            "\uFEFFJazz",
            "Jazz\u00ADmood",
            "Jazz\u2028mood",
            "Jazz \uD83D",
            "Jazz\uDB40\uDC01mood",
            "Jazz\uDB40\uDC20",
            "\uD83C\uDFF4\uDB40\uDC67\uDB40\uDC7F",
            "Jazz\uD834\uDD73",
        )

        refusedNames.forEach { assertEquals(CollectionNameProblem.INVISIBLE_CHARACTER, problemOf(it)) }
    }

    @Test
    fun `a name with accents or emoji is good also when an emoji is glued from several`() {
        val goodNames = listOf(
            "Jazz",
            "Música 2",
            "❤\uFE0F Mood",
            "👩\u200D💻 Dev",
            "🏳\uFE0F\u200D🌈",
            "👩🏽\u200D💻",
            "\uD83D\uDE42\u200D\u2195\uFE0F",
            "\uD83D\uDE42\u200D\u2194\uFE0F",
        )

        goodNames.forEach { assertEquals(CollectionNameCheck.Good(it), checkCollectionName(it, emptyList())) }
    }

    @Test
    fun `the joiner of emoji is refused where it joins no emoji`() {
        val refusedNames = listOf("Ja\u200Dzz", "\u200D💻", "👩\u200D", "\u2605\u200D+")

        refusedNames.forEach { assertEquals(CollectionNameProblem.INVISIBLE_CHARACTER, problemOf(it)) }
    }

    private fun problemOf(typedName: String, vararg otherNames: String): CollectionNameProblem? =
        (checkCollectionName(typedName, otherNames.toList()) as? CollectionNameCheck.Refused)?.problem
}
