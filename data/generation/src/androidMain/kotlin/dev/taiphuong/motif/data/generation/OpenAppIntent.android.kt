package dev.taiphuong.motif.data.generation

import android.app.PendingIntent
import android.content.Context

private const val OPEN_APP_REQUEST = 0

internal fun openAppIntent(context: Context): PendingIntent? =
    context.packageManager.getLaunchIntentForPackage(context.packageName)?.let { launchIntent ->
        PendingIntent.getActivity(context, OPEN_APP_REQUEST, launchIntent, PendingIntent.FLAG_IMMUTABLE)
    }
