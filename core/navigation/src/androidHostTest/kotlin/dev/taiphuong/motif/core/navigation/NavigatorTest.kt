package dev.taiphuong.motif.core.navigation

import androidx.compose.runtime.mutableStateOf
import androidx.navigation3.runtime.NavKey
import kotlin.test.assertEquals
import kotlin.test.assertNull
import org.junit.Test

class NavigatorTest {
    private val homeStack = mutableListOf<NavKey>(HomeKey)
    private val libraryStack = mutableListOf<NavKey>(LibraryKey)
    private val navigator = Navigator(
        backStacks = mapOf(HomeKey to homeStack, LibraryKey to libraryStack),
        selected = mutableStateOf(HomeKey),
    )

    @Test
    fun `opening the same screen twice in a row opens it once`() {
        navigator.navigate(ItemKey(1))
        navigator.navigate(ItemKey(1))

        assertEquals(listOf(HomeKey, ItemKey(1)), homeStack)
    }

    @Test
    fun `opening two different screens in a row opens both`() {
        navigator.navigate(ItemKey(1))
        navigator.navigate(ItemKey(2))

        assertEquals(listOf(HomeKey, ItemKey(1), ItemKey(2)), homeStack)
        assertEquals(ItemKey(2), navigator.currentKey)
    }

    @Test
    fun `a screen opens again after going back from it`() {
        navigator.navigate(ItemKey(1))
        navigator.goBack()
        navigator.navigate(ItemKey(1))

        assertEquals(listOf(HomeKey, ItemKey(1)), homeStack)
    }

    @Test
    fun `a replaced start screen cannot be reached by going back`() {
        navigator.replaceCurrent(ItemKey(1))
        navigator.goBack()

        assertEquals(listOf<NavKey>(ItemKey(1)), homeStack)
    }

    @Test
    fun `replacing the current screen keeps the one below it`() {
        navigator.navigate(ItemKey(1))

        navigator.replaceCurrent(ItemKey(2))

        assertEquals(listOf(HomeKey, ItemKey(2)), homeStack)
    }

    @Test
    fun `a screen opens on the stack of the selected destination only`() {
        navigator.selectDestination(LibraryKey)

        navigator.navigate(ItemKey(1))

        assertEquals(listOf<NavKey>(HomeKey), homeStack)
        assertEquals(listOf(LibraryKey, ItemKey(1)), libraryStack)
    }

    @Test
    fun `a destination that is selected again shows the screen that the user left`() {
        navigator.navigate(ItemKey(1))
        navigator.selectDestination(LibraryKey)

        navigator.selectDestination(HomeKey)

        assertEquals(listOf(HomeKey, ItemKey(1)), homeStack)
        assertEquals(ItemKey(1), navigator.currentKey)
    }

    @Test
    fun `going back from the second screen of a destination shows its first one`() {
        navigator.selectDestination(LibraryKey)
        navigator.navigate(ItemKey(1))

        navigator.goBack()

        assertEquals(LibraryKey, navigator.currentKey)
    }

    @Test
    fun `going back from the first screen of another destination shows home`() {
        navigator.selectDestination(LibraryKey)

        navigator.goBack()

        assertEquals(HomeKey, navigator.destination)
        assertEquals(listOf<NavKey>(LibraryKey), libraryStack)
    }

    @Test
    fun `going back from the first screen of home changes nothing`() {
        navigator.goBack()

        assertEquals(HomeKey, navigator.destination)
        assertEquals(listOf<NavKey>(HomeKey), homeStack)
    }

    @Test
    fun `selecting the selected destination shows its first screen`() {
        navigator.navigate(ItemKey(1))
        navigator.navigate(ItemKey(2))

        navigator.selectDestination(HomeKey)

        assertEquals(listOf<NavKey>(HomeKey), homeStack)
    }

    @Test
    fun `the destinations in use are home and then the selected one`() {
        assertEquals(listOf<NavKey>(HomeKey), navigator.destinationsInUse)

        navigator.selectDestination(LibraryKey)

        assertEquals(listOf<NavKey>(HomeKey, LibraryKey), navigator.destinationsInUse)
    }

    @Test
    fun `a detail that is shown lies on the list`() {
        navigator.showDetail(ItemKey(1))

        assertEquals(listOf(HomeKey, ItemKey(1)), homeStack)
    }

    @Test
    fun `another detail takes the place of the one on top`() {
        navigator.showDetail(ItemKey(1))

        navigator.showDetail(ItemKey(2))

        assertEquals(listOf(HomeKey, ItemKey(2)), homeStack)
    }

    @Test
    fun `showing the same detail again changes nothing`() {
        navigator.showDetail(ItemKey(1))

        navigator.showDetail(ItemKey(1))

        assertEquals(listOf(HomeKey, ItemKey(1)), homeStack)
    }

    @Test
    fun `another detail below other screens comes to the top and closes them`() {
        navigator.showDetail(ItemKey(1))
        navigator.navigate(CustomizeKey)

        navigator.showDetail(ItemKey(2))

        assertEquals(listOf(HomeKey, ItemKey(2)), homeStack)
    }

    @Test
    fun `a changed key takes the place of the old one and leaves what is above it`() {
        navigator.showDetail(ItemKey(1))
        navigator.navigate(CustomizeKey)

        navigator.changeKey(ItemKey(1), ItemKey(2))

        assertEquals(listOf(HomeKey, ItemKey(2), CustomizeKey), homeStack)
    }

    @Test
    fun `a changed key takes the place of the old one on the stack of another tab`() {
        navigator.showDetail(ItemKey(1))
        navigator.selectDestination(LibraryKey)
        navigator.showDetail(ItemKey(3))

        navigator.changeKey(ItemKey(1), ItemKey(2))

        assertEquals(listOf(HomeKey, ItemKey(2)), homeStack)
        assertEquals(listOf(LibraryKey, ItemKey(3)), libraryStack)
    }

    @Test
    fun `a changed key whose old one is on no stack changes nothing`() {
        navigator.showDetail(ItemKey(3))

        navigator.changeKey(ItemKey(1), ItemKey(2))

        assertEquals(listOf(HomeKey, ItemKey(3)), homeStack)
    }

    @Test
    fun `the last key above a list is the open one, and after Back the closed one`() {
        assertNull(navigator.lastKeyAbove(HomeKey))
        navigator.showDetail(ItemKey(1))
        navigator.changeKey(ItemKey(1), ItemKey(2))
        assertEquals(ItemKey(2), navigator.lastKeyAbove(HomeKey))
        navigator.navigate(CustomizeKey)

        navigator.goBack()
        assertEquals(ItemKey(2), navigator.lastKeyAbove(HomeKey))
        navigator.goBack()

        assertEquals(ItemKey(2), navigator.lastKeyAbove(HomeKey))
    }

    @Test
    fun `the closed key is forgotten after another tab`() {
        closeADetail()

        navigator.selectDestination(LibraryKey)
        navigator.selectDestination(HomeKey)

        assertNull(navigator.lastKeyAbove(HomeKey))
    }

    @Test
    fun `the closed key is forgotten when Settings opens, and Settings takes its place after Back`() {
        closeADetail()

        navigator.navigate(SettingsKey)
        navigator.goBack()

        assertEquals(SettingsKey, navigator.lastKeyAbove(HomeKey))
    }

    @Test
    fun `the key that was closed in another destination does not follow Back to home`() {
        navigator.selectDestination(LibraryKey)
        closeADetail()

        navigator.goBack()

        assertEquals(HomeKey, navigator.destination)
        assertNull(navigator.lastKeyAbove(HomeKey))
    }

    @Test
    fun `the closed key is forgotten when another first screen takes the place of the list`() {
        navigator.selectDestination(LibraryKey)
        closeADetail()

        navigator.showAsFirstScreen(SettingsKey)

        assertNull(navigator.lastKeyAbove(SettingsKey))
    }

    @Test
    fun `the key above a list is the screen that lies directly on it`() {
        navigator.navigate(ItemKey(1))
        navigator.navigate(ItemKey(2))

        assertEquals(ItemKey(1), navigator.keyAbove(HomeKey))
    }

    @Test
    fun `the key above a list is found while the other destination is selected`() {
        navigator.navigate(ItemKey(1))

        navigator.selectDestination(LibraryKey)

        assertEquals(ItemKey(1), navigator.keyAbove(HomeKey))
        assertNull(navigator.keyAbove(LibraryKey))
    }

    @Test
    fun `there is no key above the top screen or above a key that is on no stack`() {
        navigator.navigate(ItemKey(1))

        assertNull(navigator.keyAbove(ItemKey(1)))
        assertNull(navigator.keyAbove(ItemKey(2)))
    }

    @Test
    fun `a key that is shown as the first screen becomes the only one of the selected destination`() {
        navigator.navigate(ItemKey(1))
        navigator.selectDestination(LibraryKey)
        navigator.navigate(ItemKey(2))
        navigator.navigate(ItemKey(3))

        navigator.showAsFirstScreen(ItemKey(4))

        assertEquals(listOf<NavKey>(ItemKey(4)), libraryStack)
        assertEquals(listOf(HomeKey, ItemKey(1)), homeStack)
    }

    @Test
    fun `going back from a screen also leaves every screen above it`() {
        navigator.navigate(ItemKey(1))
        navigator.navigate(ItemKey(2))
        navigator.navigate(ItemKey(3))

        navigator.goBackFrom(ItemKey(2))

        assertEquals(listOf(HomeKey, ItemKey(1)), homeStack)
    }

    @Test
    fun `going back from the first screen of a stack or from a screen that is not on it changes nothing`() {
        navigator.navigate(ItemKey(1))

        navigator.goBackFrom(HomeKey)
        navigator.goBackFrom(ItemKey(2))

        assertEquals(listOf(HomeKey, ItemKey(1)), homeStack)
    }

    private fun closeADetail() {
        navigator.showDetail(ItemKey(1))
        navigator.goBack()
    }

    private data object HomeKey : NavKey

    private data object LibraryKey : NavKey

    private data object SettingsKey : NavKey

    private data object CustomizeKey : NavKey

    private data class ItemKey(val id: Int) : NavKey
}
