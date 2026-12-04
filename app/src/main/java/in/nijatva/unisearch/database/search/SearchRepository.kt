package `in`.nijatva.unisearch.database.search

import android.content.Context
import `in`.nijatva.unisearch.helper.TaskRunner
import `in`.nijatva.unisearch.manager.PreferenceManager

/** History, behind one door: remember, read, clear. */
class SearchRepository(context: Context) {

    private val dao by lazy { SearchDao(SearchDatabase(context).writableDatabase) }
    private val prefs = PreferenceManager(context)

    fun remember(query: String) {
        if (!prefs.history) return
        TaskRunner.run(work = { dao.remember(query) })
    }

    fun recent(): List<String> = dao.recent().map { it.query }

    fun clear() {
        TaskRunner.run(work = { dao.clear() })
    }

    fun count(): Int = dao.count()
}
