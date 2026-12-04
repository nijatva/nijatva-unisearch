package `in`.nijatva.unisearch.database.app

import android.content.ContentValues
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase

/**
 * The queries for the app index.
 *
 * Written against SQLiteDatabase rather than Room: the shapes are the same, and this keeps
 * the build free of an annotation processor.
 */
class AppDao(private val db: SQLiteDatabase) {

    fun replaceAll(apps: List<App>) {
        db.beginTransaction()
        try {
            db.delete(TABLE, null, null)
            for (app in apps) db.insert(TABLE, null, values(app))
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun all(): List<App> {
        val out = ArrayList<App>()
        db.query(TABLE, null, null, null, null, null, "label COLLATE NOCASE ASC")?.use { cursor ->
            while (cursor.moveToNext()) out.add(read(cursor))
        }
        return out
    }

    fun search(query: String): List<App> {
        val out = ArrayList<App>()
        db.query(
            TABLE, null, "label LIKE ?", arrayOf("%$query%"),
            null, null, "launch_count DESC, label COLLATE NOCASE ASC",
        )?.use { cursor ->
            while (cursor.moveToNext()) out.add(read(cursor))
        }
        return out
    }

    /** Opening an app raises its rank, which is what makes the list learn. */
    fun bumpLaunch(component: String) {
        db.execSQL(
            "UPDATE $TABLE SET launch_count = launch_count + 1 WHERE component = ?",
            arrayOf(component),
        )
    }

    fun count(): Int {
        db.rawQuery("SELECT COUNT(*) FROM $TABLE", null).use { cursor ->
            return if (cursor.moveToFirst()) cursor.getInt(0) else 0
        }
    }

    private fun values(app: App) = ContentValues().apply {
        put("component", app.component)
        put("label", app.label)
        put("package_name", app.packageName)
        put("user_handle", app.userHandle)
        put("launch_count", app.launchCount)
    }

    private fun read(cursor: Cursor) = App(
        component = cursor.getString(cursor.getColumnIndexOrThrow("component")),
        label = cursor.getString(cursor.getColumnIndexOrThrow("label")),
        packageName = cursor.getString(cursor.getColumnIndexOrThrow("package_name")),
        userHandle = cursor.getInt(cursor.getColumnIndexOrThrow("user_handle")),
        launchCount = cursor.getInt(cursor.getColumnIndexOrThrow("launch_count")),
    )

    companion object {
        const val TABLE = "app"
        const val CREATE = """
            CREATE TABLE IF NOT EXISTS app (
                component TEXT PRIMARY KEY,
                label TEXT NOT NULL,
                package_name TEXT NOT NULL,
                user_handle INTEGER NOT NULL DEFAULT 0,
                launch_count INTEGER NOT NULL DEFAULT 0
            )
        """
    }
}
