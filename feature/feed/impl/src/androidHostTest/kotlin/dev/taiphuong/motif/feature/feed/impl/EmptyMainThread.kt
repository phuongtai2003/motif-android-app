package dev.taiphuong.motif.feature.feed.impl

import android.os.Looper
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import org.robolectric.Shadows.shadowOf

internal const val AROUND_COMPOSE_RULE = -2

class EmptyMainThread : TestWatcher() {
    override fun finished(description: Description) = shadowOf(Looper.getMainLooper()).idle()
}
