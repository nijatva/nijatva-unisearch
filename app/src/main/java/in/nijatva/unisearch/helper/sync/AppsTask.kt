package `in`.nijatva.unisearch.helper.sync

import android.content.Context
import android.content.pm.LauncherApps
import android.os.Process
import `in`.nijatva.unisearch.database.app.App

/**
 * Reads every launchable app, per profile.
 *
 * LauncherApps is the one API that lists them all without QUERY_ALL_PACKAGES, and it reports
 * work-profile apps as their own entries — which is why the user handle is part of the key.
 */
class AppsTask(private val context: Context) {

    private val launcherApps: LauncherApps? =
        context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as? LauncherApps

    fun scan(): List<App> {
        val manager = launcherApps ?: return emptyList()
        val out = ArrayList<App>()
        for (profile in manager.profiles) {
            val activities = try {
                manager.getActivityList(null, profile)
            } catch (blocked: SecurityException) {
                continue
            }
            for (activity in activities) {
                if (!activity.applicationInfo.enabled) continue
                val label = activity.label?.toString()
                    ?: activity.applicationInfo.loadLabel(context.packageManager).toString()
                out.add(
                    App(
                        component = android.content.ComponentName(
                            activity.applicationInfo.packageName,
                            activity.name,
                        ).flattenToString(),
                        label = label,
                        packageName = activity.applicationInfo.packageName,
                        userHandle = profile.hashCode(),
                    ),
                )
            }
        }
        return out.distinctBy { it.component }
    }

    /** Starts an app. False when the launcher API refuses. */
    fun launch(app: App): Boolean {
        val manager = launcherApps ?: return false
        val component = app.componentName()
        return try {
            manager.startMainActivity(component, Process.myUserHandle(), null, null)
            true
        } catch (missing: Exception) {
            false
        }
    }
}
