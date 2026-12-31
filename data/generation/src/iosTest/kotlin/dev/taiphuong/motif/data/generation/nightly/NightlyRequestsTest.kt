package dev.taiphuong.motif.data.generation.nightly

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import platform.Foundation.timeIntervalSince1970
import platform.UserNotifications.UNNotificationInterruptionLevel

class NightlyRequestsTest {
    @Test
    fun `the request for a night needs external power and no network and has its name and its time`() {
        val begin = localTime(day = 30, hour = 22)

        val request = nightlyTaskRequest(begin)

        assertEquals("dev.taiphuong.motif.nightly-designs", request.identifier)
        assertTrue(request.requiresExternalPower)
        assertFalse(request.requiresNetworkConnectivity)
        assertEquals(begin.epochSeconds.toDouble(), request.earliestBeginDate?.timeIntervalSince1970)
    }

    @Test
    fun `the notification tells the number of designs without a sound and always has the same name`() {
        val titles = mapOf(1 to "1 new design is ready", 20 to "20 new designs are ready")

        titles.forEach { (designs, title) ->
            val request = nightlyNotificationRequest(designs)

            assertEquals("new_designs", request.identifier)
            assertEquals(title, request.content.title)
            assertNull(request.content.sound)
            assertNull(request.content.badge)
            assertEquals(
                UNNotificationInterruptionLevel.UNNotificationInterruptionLevelPassive,
                request.content.interruptionLevel,
            )
        }
    }
}
