package dev.taiphuong.motif.core.render.code.swiftui

import kotlin.test.Test
import kotlin.test.assertEquals

private const val DOLLAR = "$"

class SwiftUiNamesTest {
    @Test
    fun `quotes and backslashes are escaped and a dollar stays`() {
        assertEquals(""""say \"hi\""""", swiftText("say \"hi\""))
        assertEquals(""""C:\\temp\\"""", swiftText("C:\\temp\\"))
        assertEquals(""""\\(x) costs %@ *5*"""", swiftText("\\(x) costs %@ *5*"))
        assertEquals("\"$DOLLAR{x}\"", swiftText("$DOLLAR{x}"))
    }

    @Test
    fun `line breaks and tabs are escaped and an emoji stays`() {
        assertEquals(""""a\nb\r\tc"""", swiftText("a\nb\r\tc"))
        assertEquals("\"👩‍🚀 🚀\"", swiftText("👩‍🚀 🚀"))
    }

    @Test
    fun `the name of a design becomes the name of a view`() {
        assertEquals("WhatNowView", viewNameOf("What now?"))
        assertEquals("CaféNoirView", viewNameOf("café – noir"))
        assertEquals("HighWaterView", viewNameOf("High Water"))
    }

    @Test
    fun `a name without a letter at its start is MotifDesignView`() {
        listOf("7 Days", "", "🚀").forEach { assertEquals("MotifDesignView", viewNameOf(it), it) }
    }

    @Test
    fun `a name that SwiftUI or UIKit has gets another ending`() {
        assertEquals("ProgressDesignView", viewNameOf("Progress"))
        assertEquals("ScrollDesignView", viewNameOf("Scroll"))
        assertEquals("TabDesignView", viewNameOf("Tab"))
        assertEquals("UIImageDesignView", viewNameOf("UI image"))
    }

    @Test
    fun `the name of the view in a new Xcode project gets another ending`() {
        assertEquals("ContentDesignView", viewNameOf("Content"))
    }
}
