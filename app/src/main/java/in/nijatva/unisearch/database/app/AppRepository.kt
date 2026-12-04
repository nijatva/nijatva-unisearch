package `in`.nijatva.unisearch.database.app

import android.content.Context
import `in`.nijatva.unisearch.helper.TaskRunner
import `in`.nijatva.unisearch.helper.sync.AppsTask

/**
 * The only way the rest of the app touches the app index.
 *
 * Reads come from memory after the first load; the write happens on a background thread so
 * a scan never blocks the search field.
 */
class AppRepository(private val context: Context) {

    private val dao by lazy { AppDao(AppDatabase(context).writableDatabase) }
    private var cache: List<App> = emptyList()

    fun cached(): List<App> = cache

    fun load(force: Boolean = false, onReady: (List<App>) -> Unit = {}) {
        if (!force && cache.isNotEmpty()) {
            onReady(cache)
            return
        }
        TaskRunner.run(
            work = {
                val scanned = AppsTask(context).scan()
                dao.replaceAll(scanned)
                scanned
            },
            onDone = { apps ->
                cache = apps
                onReady(apps)
            },
        )
    }

    fun search(query: String): List<App> =
        if (query.isBlank()) cache else cache.filter { it.label.contains(query, ignoreCase = true) }

    fun bumpLaunch(component: String) {
        TaskRunner.run(work = { dao.bumpLaunch(component) })
    }

    fun count(): Int = if (cache.isNotEmpty()) cache.size else dao.count()
}
