package `in`.nijatva.unisearch.database.search

import android.content.ContentValues
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase

/** The search history: newest first, capped, and clearable. */
class SearchDao(private val db: SQLiteDatabase) {

    fun remember(query: String, limit: Int = 20) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return
        db.delete(TABLE, "query = ?", arrayOf(trimmed))
        db.insert(TABLE, null, ContentValues().apply {
            put("query", trimmed)
            put("created_at", System.currentTimeMillis())
        })
        // Keep the table from growing without a bound.
        db.execSQL(
            "DELETE FROM $TABLE WHERE id NOT IN (SELECT id FROM $TABLE ORDER BY created_at DESC LIMIT ?)",
            arrayOf(limit),
        )
    }

    fun recent(limit: Int = 8): List<Search> {
        val out = ArrayList<Search>()
        db.query(TABLE, null, null, null, null, null, "created_at DESC", limit.toString())
            ?.use { cursor ->
                while (cursor.moveToNext()) out.add(read(cursor))
            }
        return out
    }

    fun clear() {
        db.delete(TABLE, null, null)
    }

    fun count(): Int {
        db.rawQuery("SELECT COUNT(*) FROM $TABLE", null).use { cursor ->
            return if (cursor.moveToFirst()) cursor.getInt(0) else 0
        }
    }

    private fun read(cursor: Cursor) = Search(
        id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
        query = cursor.getString(cursor.getColumnIndexOrThrow("query")),
        createdAt = cursor.getLong(cursor.getColumnIndexOrThrow("created_at")),
    )

    companion object {
        const val TABLE = "search"
        const val CREATE = """
            CREATE TABLE IF NOT EXISTS search (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                query TEXT NOT NULL,
                created_at INTEGER NOT NULL
            )
        """
    }
}
