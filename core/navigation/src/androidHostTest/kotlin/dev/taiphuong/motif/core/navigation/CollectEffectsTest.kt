package dev.taiphuong.motif.core.navigation

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.lifecycle.Lifecycle
import kotlin.test.assertEquals
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class CollectEffectsTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val channel = Channel<Int>(Channel.BUFFERED)
    private val effects = channel.receiveAsFlow()
    private val received = mutableListOf<Int>()

    @Test
    fun `an effect that is sent while the screen is shown arrives at once`() {
        showScreen()

        send(1)
        send(2)

        assertEquals(listOf(1, 2), received)
    }

    @Test
    fun `effects that are sent in the background arrive once and in order when the screen is back`() {
        showScreen()
        moveTo(Lifecycle.State.CREATED)

        send(1)
        send(2)
        assertEquals(emptyList(), received)
        moveTo(Lifecycle.State.RESUMED)

        assertEquals(listOf(1, 2), received)
    }

    @Test
    fun `effects that are sent around a turn of the phone each arrive once and in order`() {
        showScreen()
        send(1)
        moveTo(Lifecycle.State.CREATED)
        send(2)

        composeRule.activityRule.scenario.recreate()
        send(3)
        moveTo(Lifecycle.State.RESUMED)
        showScreen()
        send(4)

        assertEquals(listOf(1, 2, 3, 4), received)
    }

    private fun showScreen() {
        composeRule.activityRule.scenario.onActivity { activity ->
            activity.setContent { CollectEffects(effects) { received += it } }
        }
        composeRule.waitForIdle()
    }

    private fun send(effect: Int) {
        composeRule.runOnUiThread { channel.trySend(effect) }
        composeRule.waitForIdle()
    }

    private fun moveTo(state: Lifecycle.State) {
        composeRule.activityRule.scenario.moveToState(state)
        composeRule.waitForIdle()
    }
}
