package dev.taiphuong.motif.feature.widget.impl.homescreen

import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent

private const val OPEN_APP_REQUEST = 0

internal fun openAppIntent(context: Context): PendingIntent? =
    context.packageManager.getLaunchIntentForPackage(context.packageName)?.let { iconIntent ->
        val intent = iconIntent.aimedBehindItsEntry(context)
        PendingIntent.getActivity(context, OPEN_APP_REQUEST, intent, PendingIntent.FLAG_IMMUTABLE)
    }

private fun Intent.aimedBehindItsEntry(context: Context): Intent {
    val activity = resolveActivityInfo(context.packageManager, 0)?.targetActivity ?: return this
    return setComponent(ComponentName(context.packageName, activity))
}
