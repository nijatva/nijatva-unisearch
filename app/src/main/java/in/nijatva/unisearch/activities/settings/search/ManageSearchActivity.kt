package `in`.nijatva.unisearch.activities.settings.search

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.widget.ScrollView
import `in`.nijatva.unisearch.App
import `in`.nijatva.unisearch.R
import `in`.nijatva.unisearch.activities.settings.bottomsheet.SearchSheetDialog
import `in`.nijatva.unisearch.utils.Dialogs
import `in`.nijatva.unisearch.views.SettingsView

/** Search Engine: who answers a web search, and which apps sit in the strip. */
class ManageSearchActivity : Activity() {

    private lateinit var app: App

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        app = App.from(this)
        setContentView(build())
    }

    private fun build(): ScrollView {
        val view = SettingsView(this)

        view.header(getString(R.string.group_primary))
        view.card {
            view.navRow(
                this, getString(R.string.engine_pick), engineLabel(),
                icon = R.drawable.ic_g, chevron = "\u2303",
            ) { SearchSheetDialog(this@ManageSearchActivity) { recreate() }.show() }
            view.divider(this)
            view.navRow(
                this, getString(R.string.engine_link),
                if (app.prefs.webEngineUrl.isBlank()) {
                    getString(R.string.engine_link_note)
                } else {
                    app.prefs.webEngineUrl
                },
                icon = R.drawable.ic_engine, chevron = "\u2303",
            ) {
                Dialogs.input(
                    this@ManageSearchActivity,
                    getString(R.string.engine_link),
                    "https://duckduckgo.com/?q=%s",
                    app.prefs.webEngineUrl,
                ) { value ->
                    app.prefs.webEngineUrl = value
                    recreate()
                }
            }
        }

        view.header(getString(R.string.group_more_apps))
        view.card {
            view.switchRow(
                this, getString(R.string.quick_search), getString(R.string.quick_search_note),
                app.prefs.quickSearch,
            ) { app.prefs.quickSearch = it }
            view.divider(this)
            view.switchRow(
                this, getString(R.string.compact_list), getString(R.string.compact_list_note),
                app.prefs.compactList,
            ) { app.prefs.compactList = it }
        }

        return ScrollView(this).apply {
            setBackgroundColor(Color.BLACK)
            addView(view)
        }
    }

    private fun engineLabel(): String {
        val engine = app.prefs.webEngine
        if (engine.isBlank()) return getString(R.string.engine_google_default)
        return runCatching {
            packageManager.getApplicationLabel(packageManager.getApplicationInfo(engine, 0)).toString()
        }.getOrDefault(engine)
    }
}
