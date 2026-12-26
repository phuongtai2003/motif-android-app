package dev.taiphuong.motif.domain.design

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
    fun `a name has at most 30 characters, without the spaces around it`() {
        assertEquals(null, problemOf(" ${"a".repeat(30)} "))
        assertEquals(CollectionNameProblem.TOO_LONG, problemOf("a".repeat(31)))
    }

    @Test
    fun `a name that differs from another one only in upper and lower case is refused`() {
        assertEquals(CollectionNameProblem.TAKEN, problemOf("music APP", "Travel", "Music app"))
        assertEquals(CollectionNameProblem.TAKEN, problemOf("été", "ÉTÉ"))
    }

    private fun problemOf(typedName: String, vararg otherNames: String): CollectionNameProblem? =
        (checkCollectionName(typedName, otherNames.toList()) as? CollectionNameCheck.Refused)?.problem
}
