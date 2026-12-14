package `in`.nijatva.unisearch.data

data class SearchEngineOption(
    val id: String,
    val name: String,
    val subtitle: String? = null,
    val searchUrlTemplate: String,
    val badgeText: String,
    val badgeBgHex: Long,
    val badgeFgHex: Long = 0xFFFFFFFF,
    val isVisibleInQuickSearch: Boolean = true,
    /** The app this engine stands for, so the row can show its real icon. */
    val packageName: String? = null,
)

data class InstalledAppUiModel(
    val packageName: String,
    val label: String,
    val openCount: Int = 0,
    val isExcluded: Boolean = false
)

data class SearchMatchItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: String,
    val actionPayload: String = ""
)

/** One app that publishes launcher shortcuts, with how many it publishes. */
data class ShortcutAppUiModel(
    val packageName: String,
    val label: String,
    val shortcutCount: Int
)

data class UnisearchUiState(
    val setupDone: Boolean = false,
    val searchOverlayEnabled: Boolean = false,
    val appThemeMode: String = "System Default",
    val seasonalTheme: String = "Auto (Based on Dates)",
    val iconPack: String = "",
    val backgroundBlur: Float = 30f,
    val backgroundTransparency: Float = 45f,
    val wallpaperBackground: Boolean = true,
    val bottomSearchbar: Boolean = false,
    val bottomSearchResults: Boolean = false,
    val primarySearchEngineId: String = "qmamu",
    val customSearchUrl: String = "https://qmamu.com/search?q=%s",
    val usePrimaryEmblemInApp: Boolean = false,
    val quickSearchEnabled: Boolean = true,
    val showCompactList: Boolean = true,
    val quickSearchApps: List<SearchEngineOption> = defaultSearchEngines(),
    val widgetTheme: String = "Device",
    val widgetTransparency: Float = 45f,
    val widgetNewDesign: Boolean = true,
    val widgetVoiceEnabled: Boolean = true,
    val widgetLensEnabled: Boolean = true,
    val widgetGeminiEnabled: Boolean = false,
    val widgetNewDesignShortcut: String = "Music Search",
    val calendarEventsEnabled: Boolean = false,
    val calculatorEnabled: Boolean = true,
    val includeAppsInSearch: Boolean = true,
    val appSuggestionsEnabled: Boolean = true,
    val showAppLabels: Boolean = true,
    val appIconSize: Float = 100f,
    val showMoreSuggestions: Boolean = true,
    val fuzzySearchEnabled: Boolean = true,
    val quickAppLaunch: Boolean = true,
    val autoRefreshApps: Boolean = true,
    val appSearchAnimations: Boolean = false,
    val installedApps: List<InstalledAppUiModel> = sampleIndianApps(),
    val excludedPackages: Set<String> = emptySet(),
    val webSuggestionsEnabled: Boolean = true,
    val includePreviousSearches: Boolean = true,
    val webSuggestionsCount: Float = 4f,
    val recordSearchHistory: Boolean = true,
    val recentQueries: List<String> = listOf("Nijatva ecosystem", "Bhopal weather", "Swadeshi apps", "256 * 48"),
    val contactsSearchEnabled: Boolean = false,
    val maxContactsInSearch: Float = 5f,
    val defaultPhoneApp: String = "",
    val directCallEnabled: Boolean = false,
    val defaultMessageApp: String = "",
    val defaultEmailApp: String = "",
    val fileSearchEnabled: Boolean = false,
    val maxFilesInSearch: Float = 5f,
    val mediaThumbnailsEnabled: Boolean = true,
    val includeHiddenFiles: Boolean = false,
    val imageApp: String = "",
    val videoApp: String = "",
    val audioApp: String = "",
    val textApp: String = "",
    val pdfApp: String = "",
    val zipApp: String = "",
    val pptApp: String = "",
    val excelApp: String = "",
    val wordApp: String = "",
    val explorerApp: String = "",
    val shortcutsEnabled: Boolean = true,
    val includeRecentShortcuts: Boolean = true,
    val maxShortcutsSuggestions: Float = 4f,
    val shortcutApps: List<ShortcutAppUiModel> = emptyList(),
    val shortcutsRefreshing: Boolean = false
)

fun defaultSearchEngines(): List<SearchEngineOption> = listOf(
    SearchEngineOption("qmamu", "Qmamu", "Swadeshi Search (Default)", "https://qmamu.com/search?q=%s", "Q", 0xFF0A84FF, isVisibleInQuickSearch = true),
    SearchEngineOption("aekant", "Aekant", "Custom search engine supported", "https://qmamu.com/search?q=%s", "Æ", 0xFF1C2333, isVisibleInQuickSearch = true),
    SearchEngineOption("youtube", "YouTube", null, "https://www.youtube.com/results?search_query=%s", "▶", 0xFFFF0000, isVisibleInQuickSearch = true, packageName = "com.google.android.youtube"),
    SearchEngineOption("mappls", "Mappls", null, "https://www.mappls.com/search/%s", "M", 0xFF1B5E20, isVisibleInQuickSearch = true, packageName = "com.mmi.maps"),
    SearchEngineOption("indus", "Indus Appstore", null, "https://www.indusappstore.com/search?q=%s", "I", 0xFF3949AB, isVisibleInQuickSearch = true, packageName = "com.indus.appstore"),
    SearchEngineOption("sarvam", "Sarvam AI", null, "https://www.sarvam.ai/?q=%s", "S", 0xFF6A1B9A, isVisibleInQuickSearch = true),
    SearchEngineOption("google", "Google", null, "https://www.google.com/search?q=%s", "G", 0xFFFFFFFF, 0xFF1A73E8, isVisibleInQuickSearch = false, packageName = "com.google.android.googlequicksearchbox"),
    SearchEngineOption("playstore", "Play Store", null, "https://play.google.com/store/search?q=%s&c=apps", "P", 0xFF34A853, isVisibleInQuickSearch = true, packageName = "com.android.vending"),
    SearchEngineOption("gemini", "Gemini", null, "https://gemini.google.com/app", "✦", 0xFF1A73E8, isVisibleInQuickSearch = true, packageName = "com.google.android.apps.bard"),
    SearchEngineOption("chatgpt", "ChatGPT", null, "https://chatgpt.com/?q=%s", "◎", 0xFF10A37F, isVisibleInQuickSearch = true, packageName = "com.openai.chatgpt"),
    // No web search of its own: the query is handed to the browser app itself.
    SearchEngineOption("jiosphere", "JioSphere", null, "", "J", 0xFF0F3CC9, isVisibleInQuickSearch = true, packageName = "com.jio.web"),
    SearchEngineOption("ulaa", "Ulaa", "Custom search engine supported", "https://search.zoho.com/search?q=%s", "U", 0xFF00897B, isVisibleInQuickSearch = false, packageName = "com.zoho.ulaa"),
    SearchEngineOption("firefox", "Firefox", "Custom search engine supported", "https://duckduckgo.com/?q=%s", "F", 0xFFE65100, isVisibleInQuickSearch = false, packageName = "org.mozilla.firefox"),
    SearchEngineOption("brave", "Brave", "Custom search engine supported", "https://search.brave.com/search?q=%s", "B", 0xFFD84315, isVisibleInQuickSearch = false, packageName = "com.brave.browser"),
    SearchEngineOption("wtrlab", "WTRLab", null, "https://wtr-lab.com/en/novel-finder?search=%s", "W", 0xFF151922, isVisibleInQuickSearch = false),
    SearchEngineOption("arattai", "Arattai", null, "https://arattai.in/", "अ", 0xFFFFC107, 0xFF111111, isVisibleInQuickSearch = false, packageName = "com.arattai.app")
)

fun sampleIndianApps(): List<InstalledAppUiModel> = listOf(
    InstalledAppUiModel("com.agc.camera", "AGC Camera", 0),
    InstalledAppUiModel("in.gov.uidai.mAadhaarPlus", "Aadhaar", 0),
    InstalledAppUiModel("com.ada.app", "Ada", 0),
    InstalledAppUiModel("com.myairtelapp", "Airtel", 0),
    InstalledAppUiModel("com.airtel.alert", "Airtel Alert", 0),
    InstalledAppUiModel("com.arattai.app", "Arattai", 0),
    InstalledAppUiModel("com.arattai.work", "Arattai (Work)", 0),
    InstalledAppUiModel("com.august.app", "August", 0),
    InstalledAppUiModel("com.aurora.store", "Aurora Store", 0),
    InstalledAppUiModel("in.org.npci.upiapp", "BHIM", 0),
    InstalledAppUiModel("in.nijatva.browser", "Aekant Browser", 12),
    InstalledAppUiModel("in.nijatva.dialer", "Nijatva Dialer", 9),
    InstalledAppUiModel("in.nijatva.messages", "Nijatva Messages", 7),
    InstalledAppUiModel("in.nijatva.gallery", "Nijatva Gallery", 14),
    InstalledAppUiModel("in.nijatva.file", "Nijatva File", 6),
    InstalledAppUiModel("in.nijatva.notes", "Nijatva Notes", 11)
)
