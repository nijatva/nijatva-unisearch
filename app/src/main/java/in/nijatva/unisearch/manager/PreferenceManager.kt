package `in`.nijatva.unisearch.manager

import android.content.Context
import `in`.nijatva.unisearch.constants.Constants
import `in`.nijatva.unisearch.constants.ThemeConstants

/**
 * Every stored setting, with its default written next to the getter.
 *
 * One class, no per-screen preference objects: a setting that two screens read has to have
 * one definition, or the two screens drift.
 */
class PreferenceManager(context: Context) {

    private val store = context.getSharedPreferences("unisearch", Context.MODE_PRIVATE)

    private fun flag(key: String, fallback: Boolean) = store.getBoolean(key, fallback)
    private fun put(key: String, value: Boolean) = store.edit().putBoolean(key, value).apply()

    var apps: Boolean
        get() = flag(Constants.PREF_APPS, true)
        set(value) = put(Constants.PREF_APPS, value)

    var shortcuts: Boolean
        get() = flag(Constants.PREF_SHORTCUTS, true)
        set(value) = put(Constants.PREF_SHORTCUTS, value)

    var contacts: Boolean
        get() = flag(Constants.PREF_CONTACTS, false)
        set(value) = put(Constants.PREF_CONTACTS, value)

    var files: Boolean
        get() = flag(Constants.PREF_FILES, false)
        set(value) = put(Constants.PREF_FILES, value)

    var calendar: Boolean
        get() = flag(Constants.PREF_CALENDAR, false)
        set(value) = put(Constants.PREF_CALENDAR, value)

    var calculator: Boolean
        get() = flag(Constants.PREF_CALCULATOR, true)
        set(value) = put(Constants.PREF_CALCULATOR, value)

    var fuzzy: Boolean
        get() = flag(Constants.PREF_FUZZY, true)
        set(value) = put(Constants.PREF_FUZZY, value)

    var labels: Boolean
        get() = flag(Constants.PREF_LABELS, true)
        set(value) = put(Constants.PREF_LABELS, value)

    var webSuggestions: Boolean
        get() = flag(Constants.PREF_WEB, true)
        set(value) = put(Constants.PREF_WEB, value)

    var history: Boolean
        get() = flag(Constants.PREF_HISTORY, true)
        set(value) = put(Constants.PREF_HISTORY, value)

    var wallpaper: Boolean
        get() = flag(Constants.PREF_WALLPAPER, true)
        set(value) = put(Constants.PREF_WALLPAPER, value)

    var bottomBar: Boolean
        get() = flag(Constants.PREF_BOTTOM_BAR, false)
        set(value) = put(Constants.PREF_BOTTOM_BAR, value)

    var bottomResults: Boolean
        get() = flag(Constants.PREF_BOTTOM_RESULTS, false)
        set(value) = put(Constants.PREF_BOTTOM_RESULTS, value)

    var idleGrid: Boolean
        get() = flag(Constants.PREF_IDLE_GRID, true)
        set(value) = put(Constants.PREF_IDLE_GRID, value)

    var compactList: Boolean
        get() = flag(Constants.PREF_COMPACT, true)
        set(value) = put(Constants.PREF_COMPACT, value)

    var quickSearch: Boolean
        get() = flag(Constants.PREF_QUICK_SEARCH, true)
        set(value) = put(Constants.PREF_QUICK_SEARCH, value)

    var onboarded: Boolean
        get() = flag(Constants.PREF_ONBOARDED, false)
        set(value) = put(Constants.PREF_ONBOARDED, value)

    var iconSize: Int
        get() = store.getInt(Constants.PREF_ICON_SIZE, 100)
        set(value) = store.edit().putInt(Constants.PREF_ICON_SIZE, value.coerceIn(60, 160)).apply()

    var maxShortcuts: Int
        get() = store.getInt(Constants.PREF_MAX_SHORTCUTS, Constants.MAX_SHORTCUTS)
        set(value) = store.edit().putInt(Constants.PREF_MAX_SHORTCUTS, value.coerceIn(1, 10)).apply()

    var suggestionsCount: Int
        get() = store.getInt(Constants.PREF_SUGGESTIONS, 4)
        set(value) = store.edit().putInt(Constants.PREF_SUGGESTIONS, value.coerceIn(1, 10)).apply()

    var backgroundAlpha: Int
        get() = store.getInt(Constants.PREF_BG_ALPHA, 100)
        set(value) = store.edit().putInt(Constants.PREF_BG_ALPHA, value.coerceIn(0, 100)).apply()

    var blur: Int
        get() = store.getInt(Constants.PREF_BLUR, 30)
        set(value) = store.edit().putInt(Constants.PREF_BLUR, value.coerceIn(0, 100)).apply()

    var theme: Int
        get() = store.getInt(Constants.PREF_THEME, ThemeConstants.THEME_SYSTEM)
        set(value) = store.edit().putInt(Constants.PREF_THEME, value).apply()

    var seasonal: Int
        get() = store.getInt(Constants.PREF_SEASONAL, ThemeConstants.SEASONAL_AUTO)
        set(value) = store.edit().putInt(Constants.PREF_SEASONAL, value).apply()

    var webEngine: String
        get() = store.getString(Constants.PREF_WEB_ENGINE, "") ?: ""
        set(value) = store.edit().putString(Constants.PREF_WEB_ENGINE, value).apply()

    var webEngineUrl: String
        get() = store.getString(Constants.PREF_WEB_URL, "") ?: ""
        set(value) = store.edit().putString(Constants.PREF_WEB_URL, value).apply()

    var iconPack: String
        get() = store.getString(Constants.PREF_ICON_PACK, "") ?: ""
        set(value) = store.edit().putString(Constants.PREF_ICON_PACK, value).apply()

    var hiddenQuick: Set<String>
        get() = store.getStringSet(Constants.PREF_HIDDEN_QUICK, emptySet()) ?: emptySet()
        set(value) = store.edit().putStringSet(Constants.PREF_HIDDEN_QUICK, value).apply()

    var excluded: Set<String>
        get() = store.getStringSet(Constants.PREF_EXCLUDED, emptySet()) ?: emptySet()
        set(value) = store.edit().putStringSet(Constants.PREF_EXCLUDED, value).apply()

    var quickOrder: List<String>
        get() = store.getString(Constants.PREF_QUICK_ORDER, null)
            ?.split("\u0001")?.filter { it.isNotBlank() } ?: emptyList()
        set(value) = store.edit().putString(Constants.PREF_QUICK_ORDER, value.joinToString("\u0001")).apply()
}
