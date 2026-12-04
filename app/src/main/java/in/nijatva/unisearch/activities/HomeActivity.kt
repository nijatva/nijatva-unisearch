package `in`.nijatva.unisearch.activities

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import `in`.nijatva.unisearch.App
import `in`.nijatva.unisearch.R
import `in`.nijatva.unisearch.activities.adapter.app.AppAdapter
import `in`.nijatva.unisearch.activities.adapter.search.SearchAdapter
import `in`.nijatva.unisearch.activities.adapter.search.SearchRow
import `in`.nijatva.unisearch.activities.adapter.search.SearchRowType
import `in`.nijatva.unisearch.database.app.App as AppEntry
import `in`.nijatva.unisearch.helper.TaskRunner
import `in`.nijatva.unisearch.helper.sync.AppsTask
import `in`.nijatva.unisearch.helper.sync.CalendarTask
import `in`.nijatva.unisearch.helper.sync.ContactsTask
import `in`.nijatva.unisearch.helper.sync.FilesTask
import `in`.nijatva.unisearch.helper.sync.ShortcutsTask
import `in`.nijatva.unisearch.utils.LaunchUtils
import `in`.nijatva.unisearch.utils.SearchUtils
import `in`.nijatva.unisearch.utils.inline.CalculatorUtils
import `in`.nijatva.unisearch.views.SearchBarView

/**
 * The search screen: a field, an answer, a list, and a grid when nothing is typed.
 *
 * The activity wires four objects together and does no searching itself — that lives in the
 * utils and the tasks, which is what keeps this file readable.
 */
class HomeActivity : Activity() {

    private lateinit var app: App
    private lateinit var bar: SearchBarView
    private lateinit var results: RecyclerView
    private lateinit var grid: RecyclerView
    private lateinit var searchAdapter: SearchAdapter
    private lateinit var gridAdapter: AppAdapter
    private lateinit var appsTask: AppsTask
    private lateinit var shortcutsTask: ShortcutsTask
    private lateinit var contactsTask: ContactsTask
    private lateinit var filesTask: FilesTask
    private lateinit var calendarTask: CalendarTask

    private var iconCache = HashMap<String, android.graphics.drawable.Drawable?>()
    private var query: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Anything that goes wrong while building the screen is shown on the screen. A
        // search app that dies on launch tells the user nothing; this at least says why.
        try {
            start()
        } catch (failed: Throwable) {
            setContentView(android.widget.TextView(this).apply {
                text = "UniSearch could not start:\n\n" + failed.toString()
                setTextColor(Color.WHITE)
                setBackgroundColor(Color.BLACK)
                textSize = 14f
                setPadding(48, 140, 48, 48)
            })
        }
    }

    private fun start() {
        app = App.from(this)
        appsTask = AppsTask(this)
        shortcutsTask = ShortcutsTask(this)
        contactsTask = ContactsTask(this)
        filesTask = FilesTask(this)
        calendarTask = CalendarTask(this)

        if (app.prefs.wallpaper) {
            window.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(Color.TRANSPARENT))
        }

        setContentView(build())
        wire()
        loadApps()
    }

    private fun build(): View {
        val alpha = app.prefs.backgroundAlpha * 255 / 100
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.argb(alpha, 0, 0, 0))
        }

        bar = SearchBarView(this)

        searchAdapter = SearchAdapter(
            context = this,
            showLabels = app.prefs.labels,
            iconSize = app.prefs.iconSize,
            bottomResults = app.prefs.bottomResults,
            onClick = { row -> open(row) },
        )
        results = RecyclerView(this).apply {
            layoutManager = LinearLayoutManager(this@HomeActivity)
            adapter = searchAdapter
            setBackgroundColor(Color.TRANSPARENT)
            visibility = View.GONE
        }

        gridAdapter = AppAdapter(
            context = this,
            scale = app.prefs.iconSize,
            showLabels = app.prefs.labels,
            onClick = { entry -> launch(entry) },
        )
        grid = RecyclerView(this).apply {
            layoutManager = GridLayoutManager(this@HomeActivity, 5)
            adapter = gridAdapter
            setBackgroundColor(Color.TRANSPARENT)
        }

        val area = FrameLayout(this).apply { setBackgroundColor(Color.TRANSPARENT) }
        area.addView(grid, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT,
        ))
        area.addView(results, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT,
        ))
        area.layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)

        if (app.prefs.bottomBar) {
            root.addView(area)
            root.addView(bar)
        } else {
            root.addView(bar)
            root.addView(area)
        }
        return root
    }

    private fun wire() {
        bar.onQueryChanged { value ->
            query = value
            search(value)
        }
        bar.onSubmit { searchAdapter.rows().firstOrNull { it.type == SearchRowType.APP }?.let { open(it) } }
        bar.onTune {
            startActivity(Intent(this, `in`.nijatva.unisearch.activities.SettingsActivity::class.java))
        }
        bar.setBadge(engineBadge())
        bar.focus()
    }

    private fun engineBadge(): android.graphics.drawable.Drawable? {
        val engine = app.prefs.webEngine
        if (engine.isNotBlank()) {
            runCatching { packageManager.getApplicationIcon(engine) }.getOrNull()?.let { return it }
        }
        return runCatching {
            packageManager.getApplicationIcon(
                packageManager.resolveActivity(
                    Intent(Intent.ACTION_WEB_SEARCH).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                    0,
                )?.activityInfo?.packageName ?: packageName,
            )
        }.getOrNull()
    }

    private fun loadApps() {
        app.appRepository.load(force = true) { apps ->
            gridAdapter.submit(apps) { packageName -> iconFor(packageName) }
        }
    }

    private fun iconFor(packageName: String): android.graphics.drawable.Drawable? =
        iconCache.getOrPut(packageName) {
            runCatching { packageManager.getApplicationIcon(packageName) }.getOrNull()
        }

    /** Gathers every source into one list of rows, on a background thread. */
    private fun search(raw: String) {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) {
            grid.visibility = if (app.prefs.idleGrid) View.VISIBLE else View.GONE
            results.visibility = View.GONE
            searchAdapter.submit(emptyList())
            return
        }
        grid.visibility = View.GONE

        TaskRunner.run(
            work = { build(trimmed) },
            onDone = { rows ->
                searchAdapter.submit(rows)
                results.visibility = if (rows.isEmpty()) View.GONE else View.VISIBLE
            },
        )
    }

    private fun build(query: String): List<SearchRow> {
        val needle = query.lowercase()
        val rows = ArrayList<SearchRow>()

        if (app.prefs.calculator) {
            CalculatorUtils.evaluate(query)?.let { rows.add(SearchRow(SearchRowType.ANSWER, it)) }
        }

        if (app.prefs.contacts) {
            val contacts = contactsTask.search(query, 5)
            if (contacts.isNotEmpty()) {
                rows.add(SearchRow(SearchRowType.SECTION, "Contacts"))
                for (contact in contacts) {
                    rows.add(
                        SearchRow(
                            SearchRowType.CONTACT,
                            contact.name,
                            contact.number.orEmpty(),
                        ),
                    )
                }
            }
        }

        if (app.prefs.apps) {
            val apps = app.appRepository.cached()
                .filterNot { it.packageName in app.prefs.excluded }
                .map { it to SearchUtils.score(needle, it.label, app.prefs.fuzzy, it.launchCount) }
                .filter { it.second > 0 }
                .sortedByDescending { it.second }
                .map { it.first }

            if (apps.isNotEmpty()) {
                rows.add(SearchRow(SearchRowType.SECTION, "Apps"))
                for (entry in apps.take(20)) {
                    rows.add(
                        SearchRow(
                            SearchRowType.APP,
                            entry.label,
                            if (entry.isNijatva) "Nijatva" else "",
                            iconFor(entry.packageName),
                            entry.component,
                        ),
                    )
                }
            }

            if (app.prefs.shortcuts) {
                val shortcuts = ArrayList<SearchRow>()
                for (entry in apps.take(10)) {
                    for (hit in shortcutsTask.forApp(entry.packageName)) {
                        if (!hit.label.lowercase().contains(needle)) continue
                        shortcuts.add(SearchRow(SearchRowType.SHORTCUT, hit.label, hit.ownerLabel))
                        if (shortcuts.size >= app.prefs.maxShortcuts) break
                    }
                    if (shortcuts.size >= app.prefs.maxShortcuts) break
                }
                if (shortcuts.isNotEmpty()) {
                    rows.add(SearchRow(SearchRowType.SECTION, "Shortcuts"))
                    rows.addAll(shortcuts)
                }
            }
        }

        if (app.prefs.files) {
            val files = filesTask.search(query, 5)
            if (files.isNotEmpty()) {
                rows.add(SearchRow(SearchRowType.SECTION, "Files"))
                for (file in files) rows.add(SearchRow(SearchRowType.FILE, file.name, file.mime))
            }
        }

        if (app.prefs.calendar) {
            val events = calendarTask.search(query, 3)
            if (events.isNotEmpty()) {
                rows.add(SearchRow(SearchRowType.SECTION, "Calendar"))
                for (event in events) rows.add(SearchRow(SearchRowType.CALENDAR, event.title))
            }
        }

        if (app.prefs.webSuggestions) rows.add(SearchRow(SearchRowType.WEB, "Search the web for \u201C$query\u201D", "", key = query))
        return rows
    }

    private fun open(row: SearchRow) {
        when (row.type) {
            SearchRowType.APP -> {
                app.searchRepository.remember(query)
                app.appRepository.cached().firstOrNull { it.component == row.key }?.let { launch(it) }
            }
            SearchRowType.SHORTCUT -> {
                app.searchRepository.remember(query)
                val parts = row.key
                if (parts.contains("|")) {
                    val split = parts.split("|")
                    shortcutsTask.launch(
                        `in`.nijatva.unisearch.helper.sync.ShortcutItem(split[0], split[1], row.title, row.subtitle),
                    )
                }
            }
            SearchRowType.RECENT -> {
                bar.field.setText(row.title)
                bar.field.setSelection(row.title.length)
            }
            SearchRowType.WEB -> {
                app.searchRepository.remember(query)
                LaunchUtils.web(this, row.key, app.prefs.webEngineUrl, app.prefs.webEngine)
            }
            else -> Unit
        }
    }

    private fun launch(entry: AppEntry) {
        appsTask.launch(entry)
        app.appRepository.bumpLaunch(entry.component)
    }
}
