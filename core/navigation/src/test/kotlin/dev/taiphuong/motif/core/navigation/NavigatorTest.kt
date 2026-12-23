package dev.taiphuong.motif.core.navigation

import androidx.navigation3.runtime.NavKey
import kotlin.test.assertEquals
import org.junit.Test

class NavigatorTest {
    private val backStack = mutableListOf<NavKey>(HomeKey)
    private val navigator = Navigator(backStack)

    @Test
    fun `opening the same screen twice in a row opens it once`() {
        navigator.navigate(ItemKey(1))
        navigator.navigate(ItemKey(1))

        assertEquals(listOf(HomeKey, ItemKey(1)), backStack)
    }

    @Test
    fun `opening two different screens in a row opens both`() {
        navigator.navigate(ItemKey(1))
        navigator.navigate(ItemKey(2))

        assertEquals(listOf(HomeKey, ItemKey(1), ItemKey(2)), backStack)
    }

    @Test
    fun `a screen opens again after going back from it`() {
        navigator.navigate(ItemKey(1))
        navigator.goBack()
        navigator.navigate(ItemKey(1))

        assertEquals(listOf(HomeKey, ItemKey(1)), backStack)
    }

    private data object HomeKey : NavKey

    private data class ItemKey(val id: Int) : NavKey
}
