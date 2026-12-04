package `in`.nijatva.unisearch.helper.sync

import android.content.Context
import android.provider.ContactsContract

/** A contact, as the search shows it. */
data class ContactItem(val name: String, val number: String?)

/**
 * Contacts, only when the permission is already granted.
 *
 * Every call checks first and returns nothing when it is missing; the screen shows the
 * reason rather than an empty section.
 */
class ContactsTask(private val context: Context) {

    fun allowed(): Boolean =
        context.checkSelfPermission(android.Manifest.permission.READ_CONTACTS) ==
            android.content.pm.PackageManager.PERMISSION_GRANTED

    fun search(query: String, limit: Int): List<ContactItem> {
        if (!allowed()) return emptyList()
        val needle = query.trim()
        if (needle.length < 2) return emptyList()

        val out = ArrayList<ContactItem>()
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
                while (cursor.moveToNext() && out.size < limit) {
                    out.add(
                        ContactItem(
                            name = cursor.getString(0) ?: continue,
                            number = cursor.getString(1),
                        ),
                    )
                }
            }
        } catch (blocked: Exception) {
            return emptyList()
        }
        return out
    }
}
