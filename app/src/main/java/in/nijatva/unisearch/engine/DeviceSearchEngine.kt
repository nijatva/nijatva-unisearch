package `in`.nijatva.unisearch.engine

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Process
import android.provider.CalendarContract
import android.provider.ContactsContract
import android.provider.MediaStore
import `in`.nijatva.unisearch.data.SearchMatchItem

/**
 * Everything on the device that is not an app: contacts, files, calendar events, shortcuts.
 *
 * Each search returns rows the home screen can show and open, and each one checks its own
 * permission first — a missing permission returns an empty list rather than throwing, so a
 * switch left on after a permission was revoked cannot crash the search.
 */
object DeviceSearchEngine {

    private const val CATEGORY_CONTACTS = "Contacts"
    private const val CATEGORY_FILES = "Files"
    private const val CATEGORY_CALENDAR = "Calendar"
    private const val CATEGORY_SHORTCUTS = "Shortcuts"

    // ------------------------------------------------------------------ contacts

    fun searchContacts(context: Context, query: String, limit: Int): List<SearchMatchItem> {
        if (!has(context, android.Manifest.permission.READ_CONTACTS)) return emptyList()
        val needle = query.trim()
        if (needle.length < 2) return emptyList()

        val rows = ArrayList<SearchMatchItem>()
        val projection = arrayOf(
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
            ContactsContract.CommonDataKinds.Phone.NUMBER,
        )
        try {
            context.contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                projection,
                "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} LIKE ?",
                arrayOf("%$needle%"),
                "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} ASC",
            )?.use { cursor ->
                while (cursor.moveToNext() && rows.size < limit) {
                    val name = cursor.getString(0) ?: continue
                    val number = cursor.getString(1).orEmpty()
                    rows.add(
                        SearchMatchItem(
                            id = "contact_${name}_$number",
                            title = name,
                            subtitle = number.ifBlank { "Contact" },
                            category = CATEGORY_CONTACTS,
                            actionPayload = number,
                        ),
                    )
                }
            }
        } catch (blocked: SecurityException) {
            return emptyList()
        }
        return rows
    }

    // ------------------------------------------------------------------ files

    fun searchFiles(context: Context, query: String, limit: Int): List<SearchMatchItem> {
        if (!has(context, android.Manifest.permission.READ_MEDIA_IMAGES) &&
            !has(context, android.Manifest.permission.READ_MEDIA_AUDIO)
        ) {
            return emptyList()
        }
        val needle = query.trim()
        if (needle.length < 2) return emptyList()

        val rows = ArrayList<SearchMatchItem>()
        collectFiles(context, MediaStore.Images.Media.EXTERNAL_CONTENT_URI, needle, limit, rows)
        if (rows.size < limit) {
            collectFiles(context, MediaStore.Video.Media.EXTERNAL_CONTENT_URI, needle, limit, rows)
        }
        if (rows.size < limit) {
            collectFiles(context, MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, needle, limit, rows)
        }
        return rows
    }

    private fun collectFiles(
        context: Context,
        collection: Uri,
        needle: String,
        limit: Int,
        into: MutableList<SearchMatchItem>,
    ) {
        val projection = arrayOf(
            MediaStore.MediaColumns.DISPLAY_NAME,
            MediaStore.MediaColumns.MIME_TYPE,
            MediaStore.MediaColumns._ID,
        )
        try {
            context.contentResolver.query(
                collection,
                projection,
                "${MediaStore.MediaColumns.DISPLAY_NAME} LIKE ?",
                arrayOf("%$needle%"),
                "${MediaStore.MediaColumns.DATE_ADDED} DESC",
            )?.use { cursor ->
                while (cursor.moveToNext() && into.size < limit) {
                    val name = cursor.getString(0) ?: continue
                    val mime = cursor.getString(1) ?: "application/octet-stream"
                    val id = cursor.getLong(2)
                    val uri = android.content.ContentUris.withAppendedId(collection, id)
                    into.add(
                        SearchMatchItem(
                            id = "file_$uri",
                            title = name,
                            subtitle = mime,
                            category = CATEGORY_FILES,
                            // The MIME is carried in the payload so the tap can set the type.
                            actionPayload = "$mime||$uri",
                        ),
                    )
                }
            }
        } catch (blocked: SecurityException) {
            // Nothing to add.
        }
    }

    // ------------------------------------------------------------------ calendar

    fun searchCalendar(context: Context, query: String, limit: Int): List<SearchMatchItem> {
        if (!has(context, android.Manifest.permission.READ_CALENDAR)) return emptyList()
        val needle = query.trim().lowercase()
        if (needle.length < 2) return emptyList()

        val rows = ArrayList<SearchMatchItem>()
        val projection = arrayOf(CalendarContract.Events.TITLE, CalendarContract.Events.DTSTART)
        try {
            context.contentResolver.query(
                CalendarContract.Events.CONTENT_URI,
                projection,
                "${CalendarContract.Events.DTSTART} >= ?",
                arrayOf(System.currentTimeMillis().toString()),
                "${CalendarContract.Events.DTSTART} ASC",
            )?.use { cursor ->
                while (cursor.moveToNext() && rows.size < limit) {
                    val title = cursor.getString(0) ?: continue
                    if (!title.lowercase().contains(needle)) continue
                    val start = cursor.getLong(1)
                    rows.add(
                        SearchMatchItem(
                            id = "cal_${title}_$start",
                            title = title,
                            subtitle = android.text.format.DateFormat
                                .format("EEE, d MMM • h:mm a", start).toString(),
                            category = CATEGORY_CALENDAR,
                            actionPayload = start.toString(),
                        ),
                    )
                }
            }
        } catch (blocked: SecurityException) {
            return emptyList()
        }
        return rows
    }

    // ------------------------------------------------------------------ shortcuts

    /**
     * How many shortcuts each of these apps publishes. Per package, because a shortcut
     * query without a package is only allowed for the default launcher.
     */
    fun shortcutCounts(context: Context, packages: List<String>): List<Pair<String, Int>> {
        val launcherApps = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as? LauncherApps
            ?: return emptyList()

        val counts = ArrayList<Pair<String, Int>>()
        for (packageName in packages) {
            val shortcutQuery = LauncherApps.ShortcutQuery()
                .setPackage(packageName)
                .setQueryFlags(
                    LauncherApps.ShortcutQuery.FLAG_MATCH_DYNAMIC or
                        LauncherApps.ShortcutQuery.FLAG_MATCH_MANIFEST or
                        LauncherApps.ShortcutQuery.FLAG_MATCH_PINNED,
                )
            val shortcuts = try {
                launcherApps.getShortcuts(shortcutQuery, Process.myUserHandle())
            } catch (blocked: Exception) {
                null
            } ?: continue
            if (shortcuts.isNotEmpty()) counts.add(packageName to shortcuts.size)
        }
        return counts
    }

    /**
     * Shortcuts of the apps that already matched, so a query for "note" finds "New note"
     * inside the notes app without asking every installed app for its shortcuts.
     */
    fun searchShortcuts(
        context: Context,
        query: String,
        candidatePackages: List<String>,
        limit: Int,
    ): List<SearchMatchItem> {
        val needle = query.trim().lowercase()
        if (needle.length < 2) return emptyList()

        val launcherApps = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as? LauncherApps
            ?: return emptyList()

        val rows = ArrayList<SearchMatchItem>()
        for (packageName in candidatePackages.take(20)) {
            if (rows.size >= limit) break
            val shortcutQuery = LauncherApps.ShortcutQuery()
                .setPackage(packageName)
                .setQueryFlags(
                    LauncherApps.ShortcutQuery.FLAG_MATCH_DYNAMIC or
                        LauncherApps.ShortcutQuery.FLAG_MATCH_MANIFEST or
                        LauncherApps.ShortcutQuery.FLAG_MATCH_PINNED,
                )
            val shortcuts = try {
                launcherApps.getShortcuts(shortcutQuery, Process.myUserHandle())
            } catch (blocked: Exception) {
                null
            } ?: continue

            val owner = runCatching {
                context.packageManager.getApplicationLabel(
                    context.packageManager.getApplicationInfo(packageName, 0),
                ).toString()
            }.getOrDefault(packageName)

            for (shortcut in shortcuts) {
                if (rows.size >= limit) break
                val label = shortcut.shortLabel?.toString()
                    ?: shortcut.longLabel?.toString()
                    ?: continue
                if (!label.lowercase().contains(needle)) continue
                rows.add(
                    SearchMatchItem(
                        id = "shortcut_${packageName}_${shortcut.id}",
                        title = label,
                        subtitle = owner,
                        category = CATEGORY_SHORTCUTS,
                        actionPayload = "$packageName||${shortcut.id}",
                    ),
                )
            }
        }
        return rows
    }

    // ------------------------------------------------------------------ opening

    /** Starts whatever a row points at. False when the device has nothing for it. */
    fun open(context: Context, item: SearchMatchItem): Boolean {
        val intent: Intent = when (item.category) {
            CATEGORY_CONTACTS -> {
                if (item.actionPayload.isBlank()) null
                else Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + Uri.encode(item.actionPayload)))
            }
            CATEGORY_FILES -> {
                val parts = item.actionPayload.split("||", limit = 2)
                if (parts.size == 2) {
                    Intent(Intent.ACTION_VIEW)
                        .setDataAndType(Uri.parse(parts[1]), parts[0])
                        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                } else {
                    null
                }
            }
            CATEGORY_CALENDAR -> {
                val time = item.actionPayload.toLongOrNull()
                if (time == null) null
                else Intent(
                    Intent.ACTION_VIEW,
                    CalendarContract.CONTENT_URI.buildUpon()
                        .appendPath("time").appendPath(time.toString()).build(),
                )
            }
            CATEGORY_SHORTCUTS -> {
                val parts = item.actionPayload.split("||", limit = 2)
                if (parts.size != 2) {
                    null
                } else {
                    val launcherApps =
                        context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as? LauncherApps
                    runCatching {
                        launcherApps?.startShortcut(
                            parts[0], parts[1], null, null, Process.myUserHandle(),
                        )
                    }
                    null // started directly; nothing left to launch
                }
            }
            else -> null
        } ?: return item.category == CATEGORY_SHORTCUTS

        return runCatching {
            context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }.isSuccess
    }

    private fun has(context: Context, permission: String): Boolean =
        context.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED
}
