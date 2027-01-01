package dev.taiphuong.motif.data.generation

import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import org.robolectric.Shadows.shadowOf

internal fun addLauncherActivity(context: Context) {
    shadowOf(context.packageManager).addActivityIfNotPresent(context.activityBehindTheEntries())
    addLauncherEntry(context, "FirstIcon")
}

internal fun switchLauncherEntry(context: Context) {
    addLauncherEntry(context, "SecondIcon")
    context.packageManager.setComponentEnabledSetting(
        ComponentName(context, "${context.packageName}.FirstIcon"),
        PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
        PackageManager.DONT_KILL_APP,
    )
}

internal fun assertOpensAppLikeItsIcon(context: Context, contentIntent: PendingIntent?) {
    val iconIntent = assertNotNull(context.packageManager.getLaunchIntentForPackage(context.packageName))
    val expected = iconIntent.setComponent(context.activityBehindTheEntries())
    val opened = shadowOf(assertNotNull(contentIntent))
    assertTrue(opened.isActivity)
    assertEquals(expected.component, opened.savedIntent.component)
    assertTrue(opened.savedIntent.filterEquals(expected))
    assertEquals(expected.flags, opened.savedIntent.flags)
}

private fun Context.activityBehindTheEntries() = ComponentName(this, "$packageName.LauncherActivity")

private fun addLauncherEntry(context: Context, name: String) {
    val entry = ActivityInfo().also {
        it.packageName = context.packageName
        it.name = "${context.packageName}.$name"
        it.targetActivity = "${context.packageName}.LauncherActivity"
        it.applicationInfo = context.applicationInfo
        it.exported = true
    }
    val launcherFilter = IntentFilter(Intent.ACTION_MAIN).apply { addCategory(Intent.CATEGORY_LAUNCHER) }
    shadowOf(context.packageManager).apply {
        addOrUpdateActivity(entry)
        addIntentFilterForActivity(ComponentName(context, entry.name), launcherFilter)
    }
}
