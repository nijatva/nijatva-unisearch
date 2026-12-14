package `in`.nijatva.unisearch.helper

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import `in`.nijatva.unisearch.data.SearchEngineOption

/**
 * Finds the browsers and search apps installed on this device.
 *
 * The built-in engine list is a starting point; anything the user installs later (Firefox,
 * a new browser, a search app) shows up here on the next app refresh, without anyone having
 * to edit the list. Detected entries carry no URL of their own — tapping one opens the app.
 */
object EngineScanner {

    fun detect(context: Context): List<SearchEngineOption> {
        val pm = context.packageManager
        val found = LinkedHashMap<String, String>()

        val probes = listOf(
            Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com")),
            Intent(Intent.ACTION_WEB_SEARCH),
            Intent(Intent.ACTION_SEARCH),
        )

        for (probe in probes) {
            val resolved = try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.queryIntentActivities(probe, PackageManager.ResolveInfoFlags.of(0))
                } else {
                    @Suppress("DEPRECATION")
                    pm.queryIntentActivities(probe, 0)
                }
            } catch (blocked: Exception) {
                emptyList()
            }

            for (info in resolved) {
                val packageName = info.activityInfo?.packageName ?: continue
                if (packageName == context.packageName) continue
                if (found.containsKey(packageName)) continue
                val label = runCatching { info.loadLabel(pm).toString() }.getOrDefault(packageName)
                found[packageName] = label
            }
        }

        return found.entries
            .take(20)
            .map { (packageName, label) ->
                SearchEngineOption(
                    id = "app_$packageName",
                    name = label,
                    subtitle = "Installed app",
                    searchUrlTemplate = "",
                    badgeText = label.take(1).uppercase().ifBlank { "?" },
                    badgeBgHex = colorFor(packageName),
                    isVisibleInQuickSearch = true,
                    packageName = packageName,
                )
            }
            .sortedBy { it.name.lowercase() }
    }

    /** A stable colour per package, so a badge does not change colour between runs. */
    private fun colorFor(packageName: String): Long {
        val palette = longArrayOf(
            0xFF1A73E8, 0xFF0F9D58, 0xFFDB4437, 0xFF7B1FA2,
            0xFF00897B, 0xFFE65100, 0xFF3949AB, 0xFF00838F,
        )
        val index = (packageName.hashCode().toLong() and 0x7FFFFFFF) % palette.size
        return palette[index.toInt()]
    }
}
