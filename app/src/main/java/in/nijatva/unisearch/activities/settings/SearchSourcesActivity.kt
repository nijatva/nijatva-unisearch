package `in`.nijatva.unisearch.activities.settings

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.widget.ScrollView
import `in`.nijatva.unisearch.App
import `in`.nijatva.unisearch.R
import `in`.nijatva.unisearch.manager.PermissionManager
import `in`.nijatva.unisearch.views.SettingsView

/**
 * Search Results: which sources the search reads.
 *
 * The three permission rows ask when switched on and switch themselves back off when the
 * answer is no — a switch that lies is worse than a switch that is missing.
 */
class SearchSourcesActivity : Activity() {

    private lateinit var app: App

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        app = App.from(this)
        setContentView(build())
    }

    private fun build(): ScrollView {
        val view = SettingsView(this)

        view.card {
            view.switchRow(
                this, getString(R.string.source_apps), getString(R.string.apps_count, app.appRepository.count()),
                app.prefs.apps,
            ) { app.prefs.apps = it }
            view.divider(this)
            view.switchRow(
                this, getString(R.string.source_shortcuts), getString(R.string.page_shortcuts_note),
                app.prefs.shortcuts,
            ) { app.prefs.shortcuts = it }
            view.divider(this)
            view.switchRow(
                this, getString(R.string.source_calculator), getString(R.string.calculator_note),
                app.prefs.calculator,
            ) { app.prefs.calculator = it }
            view.divider(this)
            view.switchRow(
                this, getString(R.string.source_contacts), getString(R.string.contacts_needs),
                app.prefs.contacts,
            ) { on ->
                if (on && !app.permissions.hasContacts()) {
                    app.permissions.requestContacts(this@SearchSourcesActivity)
                } else {
                    app.prefs.contacts = on
                }
            }
            view.divider(this)
            view.switchRow(
                this, getString(R.string.source_files), getString(R.string.files_needs),
                app.prefs.files,
            ) { on ->
                if (on && !app.permissions.hasMedia()) {
                    app.permissions.requestMedia(this@SearchSourcesActivity)
                } else {
                    app.prefs.files = on
                }
            }
            view.divider(this)
            view.switchRow(
                this, getString(R.string.source_calendar), getString(R.string.calendar_needs),
                app.prefs.calendar,
            ) { on ->
                if (on && !app.permissions.hasCalendar()) {
                    app.permissions.requestCalendar(this@SearchSourcesActivity)
                } else {
                    app.prefs.calendar = on
                }
            }
        }

        return ScrollView(this).apply {
            setBackgroundColor(Color.BLACK)
            addView(view)
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray,
    ) {
        val granted = grantResults.isNotEmpty() &&
            grantResults.all { it == android.content.pm.PackageManager.PERMISSION_GRANTED }
        when (requestCode) {
            PermissionManager.REQUEST_CONTACTS -> app.prefs.contacts = granted
            PermissionManager.REQUEST_MEDIA -> app.prefs.files = granted
            PermissionManager.REQUEST_CALENDAR -> app.prefs.calendar = granted
        }
        recreate()
    }
}
