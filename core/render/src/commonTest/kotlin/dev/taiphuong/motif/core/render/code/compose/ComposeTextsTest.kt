package dev.taiphuong.motif.core.render.code.compose

import kotlin.test.Test
import kotlin.test.assertEquals

private const val DOLLAR = "$"

class ComposeTextsTest {
    @Test
    fun `quotes and dollars and backslashes are escaped`() {
        assertEquals(""""say \"hi\""""", kotlinText("say \"hi\""))
        assertEquals("\"\\$DOLLAR{x} costs \\${DOLLAR}5\"", kotlinText("$DOLLAR{x} costs ${DOLLAR}5"))
        assertEquals(""""C:\\temp\\"""", kotlinText("C:\\temp\\"))
    }

    @Test
    fun `line breaks and tabs are escaped and an emoji stays`() {
        assertEquals(""""a\nb\r\tc"""", kotlinText("a\nb\r\tc"))
        assertEquals("\"👩‍🚀 🚀\"", kotlinText("👩‍🚀 🚀"))
    }

    @Test
    fun `the name of a design becomes the name of a function`() {
        assertEquals("WhatNow", nameOf("What now?"))
        assertEquals("CaféNoir", nameOf("café – noir"))
        assertEquals("Level42", nameOf("Level 42"))
    }

    @Test
    fun `a name without a letter at its start is MotifDesign`() {
        listOf("7 Days", "", "🚀", "?!").forEach { assertEquals("MotifDesign", nameOf(it), it) }
    }

    @Test
    fun `letters that Kotlin does not allow in a name are left out`() {
        assertEquals("Hello", nameOf("𝓗 hello"))
    }

    @Test
    fun `a name that the code uses gets another ending`() {
        assertEquals("TextDesign", nameOf("Text"))
    }

    private fun nameOf(title: String): String = functionNameOf(title, takenNames = setOf("Text", "Column"))

    @Test
    fun `a call that is too long has one argument in each line`() {
        val first = "a, b) ".repeat(12).trim()
        val second = "\\\"c\\\" ".repeat(10).trim()
        val line = "    Lines(\"$first\", \"$second\", size = 4.dp)"

        assertEquals(
            listOf("    Lines(", "        \"$first\",", "        \"$second\",", "        size = 4.dp,", "    )"),
            callInShortLines(line),
        )
        assertEquals(listOf("    Lines(\"a\", \"b\")"), callInShortLines("    Lines(\"a\", \"b\")"))
    }
}
