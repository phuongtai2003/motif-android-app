package dev.taiphuong.motif.core.navigation

import androidx.navigation3.runtime.NavKey

/** Moves through the app's back stack. The first key on the stack is the start screen. */
class Navigator(private val backStack: MutableList<NavKey>) {
    fun navigate(key: NavKey) {
        if (backStack.lastOrNull() != key) backStack.add(key)
    }

    fun goBack() {
        if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
    }

    fun replaceCurrent(key: NavKey) {
        backStack[backStack.lastIndex] = key
    }
}
