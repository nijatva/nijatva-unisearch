package `in`.nijatva.unisearch.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "nijatva_unisearch_prefs")

class UnisearchPreferencesRepository(private val context: Context) {

    object Keys {
        val SETUP_DONE = booleanPreferencesKey("setup_done")
        val SEARCH_OVERLAY = booleanPreferencesKey("search_overlay")
        val APP_THEME = stringPreferencesKey("app_theme")
        val SEASONAL_THEME = stringPreferencesKey("seasonal_theme")
        val ICON_PACK = stringPreferencesKey("icon_pack")
        val BG_BLUR = floatPreferencesKey("bg_blur")
        val BG_TRANSPARENCY = floatPreferencesKey("bg_transparency")
        val WALLPAPER_BG = booleanPreferencesKey("wallpaper_bg")
        val BOTTOM_SEARCHBAR = booleanPreferencesKey("bottom_searchbar")
        val BOTTOM_RESULTS = booleanPreferencesKey("bottom_results")
        val PRIMARY_ENGINE = stringPreferencesKey("primary_engine")
        val CUSTOM_SEARCH_URL = stringPreferencesKey("custom_search_url")
        val USE_PRIMARY_EMBLEM = booleanPreferencesKey("use_primary_emblem")
        val QUICK_SEARCH = booleanPreferencesKey("quick_search")
        val COMPACT_LIST = booleanPreferencesKey("compact_list")
        val WIDGET_THEME = stringPreferencesKey("widget_theme")
        val WIDGET_TRANSPARENCY = floatPreferencesKey("widget_transparency")
        val WIDGET_NEW_DESIGN = booleanPreferencesKey("widget_new_design")
        val WIDGET_VOICE = booleanPreferencesKey("widget_voice")
        val WIDGET_LENS = booleanPreferencesKey("widget_lens")
        val WIDGET_GEMINI = booleanPreferencesKey("widget_gemini")
        val WIDGET_SHORTCUT = stringPreferencesKey("widget_shortcut")
        val CALENDAR_EVENTS = booleanPreferencesKey("calendar_events")
        val CALCULATOR = booleanPreferencesKey("calculator")
        val INCLUDE_APPS = booleanPreferencesKey("include_apps")
        val APP_SUGGESTIONS = booleanPreferencesKey("app_suggestions")
        val APP_LABELS = booleanPreferencesKey("app_labels")
        val APP_ICON_SIZE = floatPreferencesKey("app_icon_size")
        val MORE_SUGGESTIONS = booleanPreferencesKey("more_suggestions")
        val FUZZY_SEARCH = booleanPreferencesKey("fuzzy_search")
        val QUICK_APP_LAUNCH = booleanPreferencesKey("quick_app_launch")
        val AUTO_REFRESH_APPS = booleanPreferencesKey("auto_refresh_apps")
        val APP_ANIMATIONS = booleanPreferencesKey("app_animations")
        val EXCLUDED_PACKAGES = stringSetPreferencesKey("excluded_packages")
        val WEB_SUGGESTIONS = booleanPreferencesKey("web_suggestions")
        val PREVIOUS_SEARCHES = booleanPreferencesKey("previous_searches")
        val SUGGESTIONS_COUNT = floatPreferencesKey("suggestions_count")
        val RECORD_HISTORY = booleanPreferencesKey("record_history")
        val CONTACTS_SEARCH = booleanPreferencesKey("contacts_search")
        val MAX_CONTACTS = floatPreferencesKey("max_contacts")
        val DIRECT_CALL = booleanPreferencesKey("direct_call")
        val FILE_SEARCH = booleanPreferencesKey("file_search")
        val MAX_FILES = floatPreferencesKey("max_files")
        val MEDIA_THUMBNAILS = booleanPreferencesKey("media_thumbnails")
        val HIDDEN_FILES = booleanPreferencesKey("hidden_files")
        val SHORTCUTS = booleanPreferencesKey("shortcuts")
        val RECENT_SHORTCUTS = booleanPreferencesKey("recent_shortcuts")
        val MAX_SHORTCUTS = floatPreferencesKey("max_shortcuts")
    }

    val preferencesFlow: Flow<Preferences> = context.dataStore.data

    suspend fun <T> updatePref(key: Preferences.Key<T>, value: T) {
        context.dataStore.edit { prefs ->
            prefs[key] = value
        }
    }
}
