package `in`.nijatva.unisearch.helper

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri

/** One app that can answer an intent. */
data class AppChoice(val packageName: String, val label: String)

/**
 * The apps a device actually has for a job — the real pickers behind "Image app", "Phone
 * app" and the rest.
 *
 * Everything here is resolved from the package manager: no list is written by hand, so a
 * phone with a different set of apps shows its own set.
 */
object AppChooser {

    /** MIME type for each row on the File Search screen. */
    fun fileIntent(key: String): Intent {
        val mime = when (key) {
            "Image app" -> "image/*"
            "Video app" -> "video/*"
            "Audio app" -> "audio/*"
            "Text app" -> "text/*"
            "Pdf app" -> "application/pdf"
            "Zip app" -> "application/zip"
            "Ppt app" -> "application/vnd.ms-powerpoint"
            "Excel/csv app" -> "application/vnd.ms-excel"
            "Word app" -> "application/msword"
            else -> "*/*"
        }
        return Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(Uri.parse("content://placeholder"), mime)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    /** Intent for each row on the Contact Search screen. */
    fun contactIntent(key: String): Intent = when (key) {
        "Phone app" -> Intent(Intent.ACTION_DIAL, Uri.parse("tel:000"))
        "Message app" -> Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:000"))
        else -> Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:someone@example.com"))
    }

    fun appsFor(context: Context, intent: Intent): List<AppChoice> {
        val pm = context.packageManager
        val found = LinkedHashMap<String, String>()
        val resolved = pm.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY)
        for (info in resolved) {
            val packageName = info.activityInfo.packageName
            if (packageName == context.packageName) continue
            if (found.containsKey(packageName)) continue
            found[packageName] = info.loadLabel(pm).toString()
        }
        return found.map { AppChoice(it.key, it.value) }.sortedBy { it.label.lowercase() }
    }

    /** The label for a stored package name, or null when that app is gone. */
    fun labelFor(context: Context, packageName: String): String? = runCatching {
        val pm = context.packageManager
        pm.getApplicationLabel(pm.getApplicationInfo(packageName, 0)).toString()
    }.getOrNull()

    fun isInstalled(context: Context, packageName: String): Boolean = runCatching {
        context.packageManager.getApplicationInfo(packageName, 0)
        true
    }.getOrDefault(false)
}
