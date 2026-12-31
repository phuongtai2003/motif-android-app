package dev.taiphuong.motif.core.navigation

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.navigation3.runtime.NavKey

class Navigator(private val backStacks: Map<NavKey, MutableList<NavKey>>, selected: MutableState<NavKey>) {
    private val home = backStacks.keys.first()

    var destination: NavKey by selected
        private set

    private var lastClosed: NavKey? by mutableStateOf(null)

    val currentKey: NavKey
        get() = currentBackStack.last()

    val destinationsInUse: List<NavKey>
        get() = listOf(home, destination).distinct()

    private val currentBackStack: MutableList<NavKey>
        get() = backStacks.getValue(destination)

    fun navigate(key: NavKey) {
        lastClosed = null
        if (currentKey != key) currentBackStack.add(key)
    }

    fun goBack() {
        if (currentBackStack.size > 1) {
            lastClosed = currentBackStack.removeAt(currentBackStack.lastIndex)
        } else {
            lastClosed = null
            destination = home
        }
    }

    fun replaceCurrent(key: NavKey) {
        currentBackStack[currentBackStack.lastIndex] = key
    }

    fun showDetail(key: NavKey) {
        val index = indexOfSameKind(key)
        if (index == -1) return navigate(key)
        lastClosed = null
        keepFirstScreens(index + 1)
        replaceCurrent(key)
    }

    fun changeKey(from: NavKey, to: NavKey) {
        val backStack = backStacks.values.firstOrNull { from in it } ?: return
        backStack[backStack.indexOf(from)] = to
    }

    fun showAsFirstScreen(key: NavKey) {
        lastClosed = null
        currentBackStack[0] = key
        goToFirstScreen()
    }

    fun goBackFrom(key: NavKey) {
        val index = currentBackStack.indexOf(key)
        if (index > 0) keepFirstScreens(index)
    }

    fun keyAbove(key: NavKey): NavKey? {
        val backStack = backStacks.values.firstOrNull { key in it } ?: return null
        return backStack.getOrNull(backStack.indexOf(key) + 1)
    }

    fun lastKeyAbove(key: NavKey): NavKey? = keyAbove(key) ?: lastClosed

    fun selectDestination(destination: NavKey) {
        lastClosed = null
        if (destination == this.destination) goToFirstScreen() else this.destination = destination
    }

    private fun indexOfSameKind(key: NavKey): Int = currentBackStack.indexOfFirst { it::class == key::class }

    private fun goToFirstScreen() = keepFirstScreens(1)

    private fun keepFirstScreens(count: Int) = currentBackStack.subList(count, currentBackStack.size).clear()
}
