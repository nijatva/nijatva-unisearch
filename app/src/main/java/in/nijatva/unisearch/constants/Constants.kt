package `in`.nijatva.unisearch.constants

/**
 * Every literal the app compares against, in one file.
 *
 * The reference app does this and it is right: a package name written twice is a bug waiting
 * for the second edit.
 */
object Constants {

    const val APP_PACKAGE = "in.nijatva.unisearch"

    // Preferences
    const val PREF_APPS = "apps"
    const val PREF_SHORTCUTS = "shortcuts"
    const val PREF_CONTACTS = "contacts"
    const val PREF_FILES = "files"
    const val PREF_CALENDAR = "calendar"
    const val PREF_CALCULATOR = "calculator"
    const val PREF_FUZZY = "fuzzy"
    const val PREF_LABELS = "labels"
    const val PREF_ICON_SIZE = "iconSize"
    const val PREF_MAX_SHORTCUTS = "maxShortcuts"
    const val PREF_BG_ALPHA = "bgAlpha"
    const val PREF_BLUR = "blur"
    const val PREF_WALLPAPER = "wallpaperBg"
    const val PREF_BOTTOM_BAR = "bottomBar"
    const val PREF_BOTTOM_RESULTS = "bottomResults"
    const val PREF_IDLE_GRID = "idleGrid"
    const val PREF_WEB = "web"
    const val PREF_HISTORY = "history"
    const val PREF_WEB_ENGINE = "webEngine"
    const val PREF_WEB_URL = "webEngineUrl"
    const val PREF_HIDDEN_QUICK = "hiddenQuick"
    const val PREF_QUICK_ORDER = "quickOrder"
    const val PREF_ONBOARDED = "onboarded"
    const val PREF_THEME = "themeMode"
    const val PREF_SEASONAL = "seasonal"
    const val PREF_ICON_PACK = "iconPack"
    const val PREF_COMPACT = "compactList"
    const val PREF_QUICK_SEARCH = "quickSearch"
    const val PREF_EXCLUDED = "excluded"
    const val PREF_SUGGESTIONS = "suggestionsCount"

    // Intents and system screens
    const val ACTION_QUICK_SETTINGS = "android.settings.QUICK_SETTINGS"
    const val SCHEME_HTTPS = "https://example.com"

    // Databases
    const val DB_SEARCH = "search.db"
    const val DB_APP = "app.db"
    const val DB_VERSION = 1

    // Search limits
    const val MAX_APPS = 20
    const val MAX_SHORTCUTS = 4
    const val MAX_CONTACTS = 5
    const val MAX_FILES = 5
    const val MAX_CALENDAR = 3
    const val MAX_SETTINGS = 4
}
