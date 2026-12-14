package `in`.nijatva.unisearch.viewmodel

import android.app.Application
import `in`.nijatva.unisearch.engine.DeviceSearchEngine
import `in`.nijatva.unisearch.helper.AppIconLoader
import `in`.nijatva.unisearch.helper.EngineScanner
import `in`.nijatva.unisearch.engine.InlineInstantEngine
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.datastore.preferences.core.Preferences
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import `in`.nijatva.unisearch.data.InstalledAppUiModel
import `in`.nijatva.unisearch.data.SearchMatchItem
import `in`.nijatva.unisearch.data.ShortcutAppUiModel
import `in`.nijatva.unisearch.data.UnisearchPreferencesRepository
import `in`.nijatva.unisearch.data.UnisearchUiState
import `in`.nijatva.unisearch.data.defaultSearchEngines
import `in`.nijatva.unisearch.data.sampleIndianApps
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class UnisearchViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = UnisearchPreferencesRepository(application)

    private val _uiState = MutableStateFlow(UnisearchUiState())
    val uiState: StateFlow<UnisearchUiState> = _uiState.asStateFlow()

    init {
        observePreferences()
        refreshInstalledApps()
    }

    private fun observePreferences() {
        viewModelScope.launch {
            repo.preferencesFlow.collect { prefs ->
                // The loader caches bitmaps per pack, so it has to hear about a change or
                // every icon would keep the old artwork.
                AppIconLoader.setPack(
                    prefs[UnisearchPreferencesRepository.Keys.ICON_PACK] ?: "",
                )
                _uiState.update { current ->
                    current.copy(
                        setupDone = prefs[UnisearchPreferencesRepository.Keys.SETUP_DONE] ?: current.setupDone,
                        searchOverlayEnabled = prefs[UnisearchPreferencesRepository.Keys.SEARCH_OVERLAY] ?: current.searchOverlayEnabled,
                        appThemeMode = prefs[UnisearchPreferencesRepository.Keys.APP_THEME] ?: current.appThemeMode,
                        seasonalTheme = prefs[UnisearchPreferencesRepository.Keys.SEASONAL_THEME] ?: current.seasonalTheme,
                        iconPack = prefs[UnisearchPreferencesRepository.Keys.ICON_PACK] ?: current.iconPack,
                        backgroundBlur = prefs[UnisearchPreferencesRepository.Keys.BG_BLUR] ?: current.backgroundBlur,
                        backgroundTransparency = prefs[UnisearchPreferencesRepository.Keys.BG_TRANSPARENCY] ?: current.backgroundTransparency,
                        wallpaperBackground = prefs[UnisearchPreferencesRepository.Keys.WALLPAPER_BG] ?: current.wallpaperBackground,
                        bottomSearchbar = prefs[UnisearchPreferencesRepository.Keys.BOTTOM_SEARCHBAR] ?: current.bottomSearchbar,
                        bottomSearchResults = prefs[UnisearchPreferencesRepository.Keys.BOTTOM_RESULTS] ?: current.bottomSearchResults,
                        primarySearchEngineId = prefs[UnisearchPreferencesRepository.Keys.PRIMARY_ENGINE] ?: current.primarySearchEngineId,
                        customSearchUrl = prefs[UnisearchPreferencesRepository.Keys.CUSTOM_SEARCH_URL] ?: current.customSearchUrl,
                        usePrimaryEmblemInApp = prefs[UnisearchPreferencesRepository.Keys.USE_PRIMARY_EMBLEM] ?: current.usePrimaryEmblemInApp,
                        quickSearchEnabled = prefs[UnisearchPreferencesRepository.Keys.QUICK_SEARCH] ?: current.quickSearchEnabled,
                        showCompactList = prefs[UnisearchPreferencesRepository.Keys.COMPACT_LIST] ?: current.showCompactList,
                        widgetTheme = prefs[UnisearchPreferencesRepository.Keys.WIDGET_THEME] ?: current.widgetTheme,
                        widgetTransparency = prefs[UnisearchPreferencesRepository.Keys.WIDGET_TRANSPARENCY] ?: current.widgetTransparency,
                        widgetNewDesign = prefs[UnisearchPreferencesRepository.Keys.WIDGET_NEW_DESIGN] ?: current.widgetNewDesign,
                        widgetVoiceEnabled = prefs[UnisearchPreferencesRepository.Keys.WIDGET_VOICE] ?: current.widgetVoiceEnabled,
                        widgetLensEnabled = prefs[UnisearchPreferencesRepository.Keys.WIDGET_LENS] ?: current.widgetLensEnabled,
                        widgetGeminiEnabled = prefs[UnisearchPreferencesRepository.Keys.WIDGET_GEMINI] ?: current.widgetGeminiEnabled,
                        widgetNewDesignShortcut = prefs[UnisearchPreferencesRepository.Keys.WIDGET_SHORTCUT] ?: current.widgetNewDesignShortcut,
                        calendarEventsEnabled = prefs[UnisearchPreferencesRepository.Keys.CALENDAR_EVENTS] ?: current.calendarEventsEnabled,
                        calculatorEnabled = prefs[UnisearchPreferencesRepository.Keys.CALCULATOR] ?: current.calculatorEnabled,
                        includeAppsInSearch = prefs[UnisearchPreferencesRepository.Keys.INCLUDE_APPS] ?: current.includeAppsInSearch,
                        appSuggestionsEnabled = prefs[UnisearchPreferencesRepository.Keys.APP_SUGGESTIONS] ?: current.appSuggestionsEnabled,
                        showAppLabels = prefs[UnisearchPreferencesRepository.Keys.APP_LABELS] ?: current.showAppLabels,
                        appIconSize = prefs[UnisearchPreferencesRepository.Keys.APP_ICON_SIZE] ?: current.appIconSize,
                        showMoreSuggestions = prefs[UnisearchPreferencesRepository.Keys.MORE_SUGGESTIONS] ?: current.showMoreSuggestions,
                        fuzzySearchEnabled = prefs[UnisearchPreferencesRepository.Keys.FUZZY_SEARCH] ?: current.fuzzySearchEnabled,
                        quickAppLaunch = prefs[UnisearchPreferencesRepository.Keys.QUICK_APP_LAUNCH] ?: current.quickAppLaunch,
                        autoRefreshApps = prefs[UnisearchPreferencesRepository.Keys.AUTO_REFRESH_APPS] ?: current.autoRefreshApps,
                        appSearchAnimations = prefs[UnisearchPreferencesRepository.Keys.APP_ANIMATIONS] ?: current.appSearchAnimations,
                        excludedPackages = prefs[UnisearchPreferencesRepository.Keys.EXCLUDED_PACKAGES] ?: current.excludedPackages,
                        webSuggestionsEnabled = prefs[UnisearchPreferencesRepository.Keys.WEB_SUGGESTIONS] ?: current.webSuggestionsEnabled,
                        includePreviousSearches = prefs[UnisearchPreferencesRepository.Keys.PREVIOUS_SEARCHES] ?: current.includePreviousSearches,
                        webSuggestionsCount = prefs[UnisearchPreferencesRepository.Keys.SUGGESTIONS_COUNT] ?: current.webSuggestionsCount,
                        recordSearchHistory = prefs[UnisearchPreferencesRepository.Keys.RECORD_HISTORY] ?: current.recordSearchHistory,
                        contactsSearchEnabled = prefs[UnisearchPreferencesRepository.Keys.CONTACTS_SEARCH] ?: current.contactsSearchEnabled,
                        maxContactsInSearch = prefs[UnisearchPreferencesRepository.Keys.MAX_CONTACTS] ?: current.maxContactsInSearch,
                        directCallEnabled = prefs[UnisearchPreferencesRepository.Keys.DIRECT_CALL] ?: current.directCallEnabled,
                        fileSearchEnabled = prefs[UnisearchPreferencesRepository.Keys.FILE_SEARCH] ?: current.fileSearchEnabled,
                        maxFilesInSearch = prefs[UnisearchPreferencesRepository.Keys.MAX_FILES] ?: current.maxFilesInSearch,
                        mediaThumbnailsEnabled = prefs[UnisearchPreferencesRepository.Keys.MEDIA_THUMBNAILS] ?: current.mediaThumbnailsEnabled,
                        includeHiddenFiles = prefs[UnisearchPreferencesRepository.Keys.HIDDEN_FILES] ?: current.includeHiddenFiles,
                        shortcutsEnabled = prefs[UnisearchPreferencesRepository.Keys.SHORTCUTS] ?: current.shortcutsEnabled,
                        includeRecentShortcuts = prefs[UnisearchPreferencesRepository.Keys.RECENT_SHORTCUTS] ?: current.includeRecentShortcuts,
                        maxShortcutsSuggestions = prefs[UnisearchPreferencesRepository.Keys.MAX_SHORTCUTS] ?: current.maxShortcutsSuggestions
                    )
                }
            }
        }
    }

    fun <T> setPreference(key: Preferences.Key<T>, value: T) {
        viewModelScope.launch {
            repo.updatePref(key, value)
        }
    }

    fun refreshInstalledApps() {
        viewModelScope.launch(Dispatchers.IO) {
            val pm = getApplication<Application>().packageManager
            val intent = Intent(Intent.ACTION_MAIN, null).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
            }
            val resolved = try {
                pm.queryIntentActivities(intent, PackageManager.MATCH_ALL)
            } catch (_: Exception) {
                emptyList()
            }

            val mapped = if (resolved.isNotEmpty()) {
                resolved.map { info ->
                    val pkg = info.activityInfo.packageName
                    val label = info.loadLabel(pm).toString()
                    InstalledAppUiModel(
                        packageName = pkg,
                        label = label,
                        openCount = 0,
                        isExcluded = _uiState.value.excludedPackages.contains(pkg)
                    )
                }.distinctBy { it.packageName }.sortedBy { it.label.lowercase() }
            } else {
                sampleIndianApps()
            }

            _uiState.update { it.copy(installedApps = mapped) }

            // Anything installed since last run (a new browser, a search app) joins the
            // quick search list here, so nobody has to edit a hardcoded list.
            mergeInstalledEngines()

            // Shortcut counts are per installed app, so they are read after the list is known.
            refreshShortcuts()
        }
    }

    /** Adds every browser or search app found on the device to quick search, once each. */
    private fun mergeInstalledEngines() {
        val detected = EngineScanner.detect(getApplication())
        if (detected.isEmpty()) return
        _uiState.update { state ->
            val known = state.quickSearchApps.mapNotNull { it.packageName }.toHashSet()
            val additions = detected.filter { it.packageName !in known }
            if (additions.isEmpty()) state else state.copy(quickSearchApps = state.quickSearchApps + additions)
        }
    }

    /**
     * Reads every launcher app's shortcut count. Only counts are kept here: the shortcuts
     * themselves are fetched when a query needs them, so this stays one cheap pass.
     */
    fun refreshShortcuts() {
        _uiState.update { it.copy(shortcutsRefreshing = true) }
        viewModelScope.launch(Dispatchers.IO) {
            val context = getApplication<Application>()
            val state = _uiState.value
            val labels = state.installedApps.associate { it.packageName to it.label }
            val packages = state.installedApps
                .map { it.packageName }
                .filterNot { state.excludedPackages.contains(it) }

            val apps = DeviceSearchEngine.shortcutCounts(context, packages)
                .map { (pkg, count) ->
                    ShortcutAppUiModel(
                        packageName = pkg,
                        label = labels[pkg] ?: pkg,
                        shortcutCount = count,
                    )
                }
                .sortedBy { it.label.lowercase() }

            _uiState.update { it.copy(shortcutApps = apps, shortcutsRefreshing = false) }
        }
    }

    fun toggleExcludedApp(packageName: String) {
        val currentSet = _uiState.value.excludedPackages.toMutableSet()
        if (currentSet.contains(packageName)) {
            currentSet.remove(packageName)
        } else {
            currentSet.add(packageName)
        }
        setPreference(UnisearchPreferencesRepository.Keys.EXCLUDED_PACKAGES, currentSet)
    }

    fun toggleQuickSearchAppVisibility(engineId: String) {
        _uiState.update { state ->
            val updated = state.quickSearchApps.map {
                if (it.id == engineId) it.copy(isVisibleInQuickSearch = !it.isVisibleInQuickSearch) else it
            }
            state.copy(quickSearchApps = updated)
        }
    }

    fun moveQuickSearchAppUp(index: Int) {
        if (index <= 0) return
        _uiState.update { state ->
            val list = state.quickSearchApps.toMutableList()
            val item = list.removeAt(index)
            list.add(index - 1, item)
            state.copy(quickSearchApps = list)
        }
    }

    fun clearSearchHistory() {
        _uiState.update { it.copy(recentQueries = emptyList()) }
    }

    fun addSearchQuery(query: String) {
        if (!_uiState.value.recordSearchHistory || query.isBlank()) return
        _uiState.update { state ->
            val updated = (listOf(query.trim()) + state.recentQueries).distinct().take(15)
            state.copy(recentQueries = updated)
        }
    }

    fun updateFileDefaultApp(category: String, appName: String) {
        _uiState.update { state ->
            when (category) {
                "Image app" -> state.copy(imageApp = appName)
                "Video app" -> state.copy(videoApp = appName)
                "Audio app" -> state.copy(audioApp = appName)
                "Text app" -> state.copy(textApp = appName)
                "Pdf app" -> state.copy(pdfApp = appName)
                "Zip app" -> state.copy(zipApp = appName)
                "Ppt app" -> state.copy(pptApp = appName)
                "Excel/csv app" -> state.copy(excelApp = appName)
                "Word app" -> state.copy(wordApp = appName)
                "Explorer app" -> state.copy(explorerApp = appName)
                "Phone app" -> state.copy(defaultPhoneApp = appName)
                "Message app" -> state.copy(defaultMessageApp = appName)
                "Email app" -> state.copy(defaultEmailApp = appName)
                else -> state
            }
        }
    }

    fun evaluateQuery(rawQuery: String): List<SearchMatchItem> {
        val q = rawQuery.trim()
        val state = _uiState.value
        val results = mutableListOf<SearchMatchItem>()

        // Nothing typed: offer what was typed before, newest first.
        if (q.isEmpty()) {
            if (state.recordSearchHistory && state.includePreviousSearches) {
                state.recentQueries.take(6).forEach { recent ->
                    results.add(
                        SearchMatchItem(
                            id = "recent_$recent",
                            title = recent,
                            subtitle = "Recent search",
                            category = "Recent",
                            actionPayload = recent,
                        ),
                    )
                }
            }
            return results
        }

        if (state.calculatorEnabled) {
            // Arithmetic, unit conversion and date differences, all answered on the device.
            val inline = InlineInstantEngine.evaluate(q)
            if (inline != null) {
                results.add(
                    SearchMatchItem(
                        id = "calc_$q",
                        title = inline.result,
                        subtitle = inline.expression + " • Tap to copy",
                        category = "Calculator",
                        actionPayload = inline.result,
                    ),
                )
            }
        }

        if (state.includeAppsInSearch) {
            val matchingApps = state.installedApps
                .filter { !state.excludedPackages.contains(it.packageName) }
                .filter {
                    if (state.fuzzySearchEnabled) {
                        fuzzyMatch(q, it.label)
                    } else {
                        it.label.contains(q, ignoreCase = true)
                    }
                }
                .take(8)

            matchingApps.forEach { app ->
                results.add(
                    SearchMatchItem(
                        id = "app_${app.packageName}",
                        title = app.label,
                        subtitle = app.packageName,
                        category = "Apps",
                        actionPayload = app.packageName
                    )
                )
            }

            // Shortcuts belong to the apps that matched, so they cost one query per match
            // rather than one per installed app.
            if (state.shortcutsEnabled) {
                results.addAll(
                    DeviceSearchEngine.searchShortcuts(
                        context = getApplication<Application>(),
                        query = q,
                        candidatePackages = matchingApps.map { it.packageName },
                        limit = state.maxShortcutsSuggestions.toInt().coerceAtLeast(1),
                    ),
                )
            }
        }

        if (state.contactsSearchEnabled) {
            results.addAll(
                DeviceSearchEngine.searchContacts(
                    context = getApplication<Application>(),
                    query = q,
                    limit = state.maxContactsInSearch.toInt(),
                ),
            )
        }

        if (state.fileSearchEnabled) {
            results.addAll(
                DeviceSearchEngine.searchFiles(
                    context = getApplication<Application>(),
                    query = q,
                    limit = state.maxFilesInSearch.toInt(),
                ),
            )
        }

        if (state.calendarEventsEnabled) {
            results.addAll(
                DeviceSearchEngine.searchCalendar(
                    context = getApplication<Application>(),
                    query = q,
                    limit = 3,
                ),
            )
        }

        val activeEngine = state.quickSearchApps.find { it.id == state.primarySearchEngineId }
            ?: defaultSearchEngines().first()
        val encoded = Uri.encode(q)
        val targetUrl = activeEngine.searchUrlTemplate.replace("%s", encoded)
        results.add(
            SearchMatchItem(
                id = "web_$q",
                title = "Search \"$q\" on ${activeEngine.name}",
                subtitle = targetUrl,
                category = "Web",
                actionPayload = targetUrl
            )
        )

        return results
    }

    private fun fuzzyMatch(query: String, target: String): Boolean {
        if (target.contains(query, ignoreCase = true)) return true
        var qIdx = 0
        val qLower = query.lowercase()
        val tLower = target.lowercase()
        for (ch in tLower) {
            if (qIdx < qLower.length && ch == qLower[qIdx]) {
                qIdx++
            }
        }
        return qIdx == qLower.length
    }

    private fun tryEvaluateSimpleMath(expr: String): String? {
        val cleaned = expr.replace(" ", "")
        if (!cleaned.any { it in listOf('+', '-', '*', '/') }) return null
        return try {
            val regex = Regex("""^(-?\d+(?:\.\d+)?)([+\-*/])(-?\d+(?:\.\d+)?)$""")
            val match = regex.matchEntire(cleaned) ?: return null
            val a = match.groupValues[1].toDouble()
            val op = match.groupValues[2]
            val b = match.groupValues[3].toDouble()
            val res = when (op) {
                "+" -> a + b
                "-" -> a - b
                "*" -> a * b
                "/" -> if (b != 0.0) a / b else return null
                else -> return null
            }
            if (res % 1.0 == 0.0) res.toLong().toString() else String.format("%.4f", res).trimEnd('0').trimEnd('.')
        } catch (_: Exception) {
            null
        }
    }
}
