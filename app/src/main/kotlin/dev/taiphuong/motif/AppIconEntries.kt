package dev.taiphuong.motif

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import dev.taiphuong.motif.core.model.AppIcon

internal fun Context.showAppIcon(icon: AppIcon) {
    val launcherEntries = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setPackage(packageName)
    val shownEntries = packageManager.queryIntentActivities(launcherEntries, 0).map { it.activityInfo.name }
    if (shownEntries == listOf(icon.entryName)) return
    switchEntry(icon, PackageManager.COMPONENT_ENABLED_STATE_ENABLED)
    AppIcon.entries.filter { it != icon }.forEach { switchEntry(it, PackageManager.COMPONENT_ENABLED_STATE_DISABLED) }
}

private fun Context.switchEntry(icon: AppIcon, state: Int) = packageManager.setComponentEnabledSetting(
    ComponentName(this, icon.entryName),
    state,
    PackageManager.DONT_KILL_APP,
)

private val AppIcon.entryName: String
    get() = when (this) {
        AppIcon.LIME_SODA -> "dev.taiphuong.motif.MainActivity"
        AppIcon.BUBBLEGUM -> "dev.taiphuong.motif.BubblegumIcon"
        AppIcon.TANGERINE -> "dev.taiphuong.motif.TangerineIcon"
        AppIcon.BLUEBERRY -> "dev.taiphuong.motif.BlueberryIcon"
    }
