package `in`.nijatva.unisearch.helper.sync

import android.content.Context
import android.content.pm.LauncherApps
import android.content.pm.ShortcutInfo
import android.os.Process

/** One shortcut of one app. */
data class ShortcutItem(
    val packageName: String,
    val id: String,
    val label: String,
    val ownerLabel: String,
)

/**
 * App shortcuts: the actions inside an app.
 *
 * Same LauncherApps API as the apps, so no permission and no guessing — if an app publishes
 * "New note", this finds it.
 */
class ShortcutsTask(private val context: Context) {

    private val launcherApps: LauncherApps? =
        context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as? LauncherApps

    fun forApp(packageName: String): List<ShortcutItem> {
        val manager = launcherApps ?: return emptyList()
        val query = LauncherApps.ShortcutQuery()
            .setPackage(packageName)
            .setQueryFlags(
                LauncherApps.ShortcutQuery.FLAG_MATCH_DYNAMIC or
                    LauncherApps.ShortcutQuery.FLAG_MATCH_MANIFEST or
                    LauncherApps.ShortcutQuery.FLAG_MATCH_PINNED,
            )
        val shortcuts: List<ShortcutInfo> = try {
            manager.getShortcuts(query, Process.myUserHandle()) ?: emptyList()
        } catch (blocked: Exception) {
            return emptyList()
        }
        val owner = try {
            context.packageManager.getApplicationLabel(
                context.packageManager.getApplicationInfo(packageName, 0),
            ).toString()
        } catch (missing: Exception) {
            packageName
        }
        return shortcuts.mapNotNull { shortcut ->
            val label = shortcut.shortLabel?.toString()
                ?: shortcut.longLabel?.toString()
                ?: return@mapNotNull null
            ShortcutItem(packageName, shortcut.id, label, owner)
        }
    }

    fun launch(item: ShortcutItem): Boolean {
        val manager = launcherApps ?: return false
        return try {
            manager.startShortcut(item.packageName, item.id, null, null, Process.myUserHandle())
            true
        } catch (missing: Exception) {
            false
        }
    }
}
