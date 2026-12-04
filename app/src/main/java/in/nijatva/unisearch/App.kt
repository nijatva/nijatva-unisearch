package `in`.nijatva.unisearch

import android.app.Application
import `in`.nijatva.unisearch.database.app.AppRepository
import `in`.nijatva.unisearch.database.search.SearchRepository
import `in`.nijatva.unisearch.manager.PermissionManager
import `in`.nijatva.unisearch.manager.PreferenceManager

/**
 * The container.
 *
 * Six objects, built once. No DI framework: a search app that needs a graph library to find
 * its own preferences has already lost.
 */
class App : Application() {

    lateinit var prefs: PreferenceManager
        private set
    lateinit var permissions: PermissionManager
        private set
    lateinit var appRepository: AppRepository
        private set
    lateinit var searchRepository: SearchRepository
        private set

    override fun onCreate() {
        super.onCreate()
        prefs = PreferenceManager(this)
        permissions = PermissionManager(this)
        appRepository = AppRepository(this)
        searchRepository = SearchRepository(this)
    }

    companion object {
        fun from(context: android.content.Context): App =
            context.applicationContext as App
    }
}
