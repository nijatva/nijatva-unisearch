package `in`.nijatva.unisearch.helper.sync

import android.content.Context
import android.provider.CalendarContract

/** An upcoming event. */
data class CalendarItem(val title: String, val begin: Long)

/** The next few events whose title matches, gated on the calendar permission. */
class CalendarTask(private val context: Context) {

    fun allowed(): Boolean =
        context.checkSelfPermission(android.Manifest.permission.READ_CALENDAR) ==
            android.content.pm.PackageManager.PERMISSION_GRANTED

    fun search(query: String, limit: Int): List<CalendarItem> {
        if (!allowed()) return emptyList()
        val needle = query.trim().lowercase()
        if (needle.length < 2) return emptyList()

        val out = ArrayList<CalendarItem>()
        val projection = arrayOf(CalendarContract.Events.TITLE, CalendarContract.Events.DTSTART)
        try {
            context.contentResolver.query(
                CalendarContract.Events.CONTENT_URI, projection,
                "${CalendarContract.Events.DTSTART} >= ?",
                arrayOf(System.currentTimeMillis().toString()),
                "${CalendarContract.Events.DTSTART} ASC",
            )?.use { cursor ->
                while (cursor.moveToNext() && out.size < limit) {
                    val title = cursor.getString(0) ?: continue
                    if (!title.lowercase().contains(needle)) continue
                    out.add(CalendarItem(title, cursor.getLong(1)))
                }
            }
        } catch (blocked: Exception) {
            return emptyList()
        }
        return out
    }
}
