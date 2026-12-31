package dev.taiphuong.motif.data.generation

import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import org.robolectric.Shadows.shadowOf

internal fun addLauncherActivity(context: Context) {
    val activity = ComponentName(context, "${context.packageName}.LauncherActivity")
    val launcherFilter = IntentFilter(Intent.ACTION_MAIN).apply { addCategory(Intent.CATEGORY_LAUNCHER) }
    shadowOf(context.packageManager).apply {
        addActivityIfNotPresent(activity)
        addIntentFilterForActivity(activity, launcherFilter)
    }
}

internal fun assertOpensAppLikeItsIcon(context: Context, contentIntent: PendingIntent?) {
    val launchIntent = assertNotNull(context.packageManager.getLaunchIntentForPackage(context.packageName))
    val opened = shadowOf(assertNotNull(contentIntent))
    assertTrue(opened.isActivity)
    assertTrue(opened.savedIntent.filterEquals(launchIntent))
    assertEquals(launchIntent.flags, opened.savedIntent.flags)
}
