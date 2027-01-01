package dev.taiphuong.motif

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import dev.taiphuong.motif.core.model.AppIcon
import kotlin.test.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

private val entryNames = mapOf(
    AppIcon.LIME_SODA to "dev.taiphuong.motif.MainActivity",
    AppIcon.BUBBLEGUM to "dev.taiphuong.motif.BubblegumIcon",
    AppIcon.TANGERINE to "dev.taiphuong.motif.TangerineIcon",
    AppIcon.BLUEBERRY to "dev.taiphuong.motif.BlueberryIcon",
)
private val pictures = mapOf(
    AppIcon.LIME_SODA to R.mipmap.ic_launcher,
    AppIcon.BUBBLEGUM to R.mipmap.ic_launcher_bubblegum,
    AppIcon.TANGERINE to R.mipmap.ic_launcher_tangerine,
    AppIcon.BLUEBERRY to R.mipmap.ic_launcher_blueberry,
)

@RunWith(RobolectricTestRunner::class)
class AppIconEntriesTest {
    private val context: Context = RuntimeEnvironment.getApplication()

    @Test
    fun `the app as installed is once in the app list under its old name`() {
        assertEquals(listOf("dev.taiphuong.motif.MainActivity"), context.appList().map { it.name })
    }

    @Test
    fun `each icon after each other one is the only entry with its own picture that opens Motif`() {
        AppIcon.entries.forEach { before ->
            AppIcon.entries.forEach { icon ->
                context.showAppIcon(before)
                context.showAppIcon(icon)

                val entry = context.appList().single()
                assertEquals(entryNames[icon], entry.name, "$before, then $icon")
                assertEquals(pictures[icon], entry.iconResource, "$before, then $icon")
                assertEquals("dev.taiphuong.motif.MotifActivity", entry.targetActivity, "$before, then $icon")
            }
        }
    }

    @Test
    fun `Lime Soda on a new install switches nothing`() {
        context.showAppIcon(AppIcon.LIME_SODA)

        val states = entryNames.values.map { context.packageManager.getComponentEnabledSetting(component(it)) }
        assertEquals(List(4) { PackageManager.COMPONENT_ENABLED_STATE_DEFAULT }, states)
    }

    @Test
    fun `of two entries that are on only the picked one is left`() {
        context.packageManager.setComponentEnabledSetting(
            component("dev.taiphuong.motif.BlueberryIcon"),
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
            PackageManager.DONT_KILL_APP,
        )

        context.showAppIcon(AppIcon.LIME_SODA)

        assertEquals(listOf("dev.taiphuong.motif.MainActivity"), context.appList().map { it.name })
    }

    private fun component(name: String) = ComponentName(context, name)
}

internal fun Context.appList(): List<ActivityInfo> {
    val launcherEntries = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setPackage(packageName)
    return packageManager.queryIntentActivities(launcherEntries, 0).map { it.activityInfo }
}
