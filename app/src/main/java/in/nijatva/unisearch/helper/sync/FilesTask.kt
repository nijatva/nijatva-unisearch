package `in`.nijatva.unisearch.helper.sync

import android.content.Context
import android.net.Uri
import android.provider.MediaStore

/** A file the search can offer, with the URI that opens it. */
data class FileItem(val name: String, val uri: Uri, val mime: String)

/** MediaStore lookups, gated on the media permission. */
class FilesTask(private val context: Context) {

    fun allowed(): Boolean =
        context.checkSelfPermission(android.Manifest.permission.READ_MEDIA_IMAGES) ==
            android.content.pm.PackageManager.PERMISSION_GRANTED

    fun search(query: String, limit: Int): List<FileItem> {
        if (!allowed()) return emptyList()
        val needle = query.trim().lowercase()
        if (needle.length < 2) return emptyList()

        val out = ArrayList<FileItem>()
        collect(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, needle, limit, out)
        if (out.size < limit) collect(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, needle, limit, out)
        if (out.size < limit) collect(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, needle, limit, out)
        return out
    }

    private fun collect(collection: Uri, needle: String, limit: Int, into: MutableList<FileItem>) {
        val projection = arrayOf(
            MediaStore.MediaColumns.DISPLAY_NAME,
            MediaStore.MediaColumns.MIME_TYPE,
            MediaStore.MediaColumns._ID,
        )
        try {
            context.contentResolver.query(
                collection, projection,
                "${MediaStore.MediaColumns.DISPLAY_NAME} LIKE ?",
                arrayOf("%$needle%"),
                "${MediaStore.MediaColumns.DATE_ADDED} DESC",
            )?.use { cursor ->
                while (cursor.moveToNext() && into.size < limit) {
                    val name = cursor.getString(0) ?: continue
                    val mime = cursor.getString(1) ?: "application/octet-stream"
                    val id = cursor.getLong(2)
                    into.add(FileItem(name, android.content.ContentUris.withAppendedId(collection, id), mime))
                }
            }
        } catch (blocked: Exception) {
            // Nothing to add.
        }
    }
}
