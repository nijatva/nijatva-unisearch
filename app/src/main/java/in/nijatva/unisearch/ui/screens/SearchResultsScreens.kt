package `in`.nijatva.unisearch.ui.screens

import android.Manifest
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.ContactPhone
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.FileCopy
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.KeyboardCommandKey
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.ShortText
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import `in`.nijatva.unisearch.data.UnisearchPreferencesRepository
import `in`.nijatva.unisearch.helper.AppChooser
import `in`.nijatva.unisearch.ui.components.AppBadge
import `in`.nijatva.unisearch.ui.components.CardItemDivider
import `in`.nijatva.unisearch.ui.components.EngineMonogramBadge
import `in`.nijatva.unisearch.ui.components.SettingsGroupCard
import `in`.nijatva.unisearch.ui.components.SettingsNavRow
import `in`.nijatva.unisearch.ui.components.SettingsSectionHeader
import `in`.nijatva.unisearch.ui.components.SettingsSliderRow
import `in`.nijatva.unisearch.ui.components.SettingsSwitchRow
import `in`.nijatva.unisearch.ui.components.SettingsTopBar
import `in`.nijatva.unisearch.ui.components.TrailingType
import `in`.nijatva.unisearch.ui.theme.AmoledBlack
import `in`.nijatva.unisearch.ui.theme.IconTintLavender
import `in`.nijatva.unisearch.ui.theme.SheetContainerDark
import `in`.nijatva.unisearch.ui.theme.TextPrimaryLight
import `in`.nijatva.unisearch.ui.theme.TextSecondaryMuted
import `in`.nijatva.unisearch.ui.theme.CardSlateDark
import `in`.nijatva.unisearch.ui.theme.ElevatedDark
import `in`.nijatva.unisearch.viewmodel.UnisearchViewModel
import kotlin.math.roundToInt

@Composable
fun SearchResultsScreen(
    viewModel: UnisearchViewModel,
    onBack: () -> Unit,
    onNavigateToApps: () -> Unit,
    onNavigateToWebSearch: () -> Unit,
    onNavigateToContacts: () -> Unit,
    onNavigateToFiles: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    val calendarPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.setPreference(UnisearchPreferencesRepository.Keys.CALENDAR_EVENTS, granted)
    }

    Scaffold(
        containerColor = AmoledBlack,
        topBar = {
            SettingsTopBar(title = "Search Results", onBack = onBack)
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            SettingsGroupCard {
                SettingsNavRow(
                    icon = Icons.Outlined.Apps,
                    title = "Apps",
                    subtitle = "Manage apps & customisations",
                    onClick = onNavigateToApps
                )
                CardItemDivider()
                SettingsNavRow(
                    icon = Icons.Outlined.KeyboardCommandKey,
                    title = "Shortcuts",
                    subtitle = "Manage shortcuts, suggestions",
                    onClick = {
                        Toast.makeText(context, "App shortcuts indexing active", Toast.LENGTH_SHORT).show()
                    }
                )
                CardItemDivider()
                SettingsNavRow(
                    icon = Icons.Outlined.Public,
                    title = "Web suggestions",
                    subtitle = "Manage web history and suggestions",
                    onClick = onNavigateToWebSearch
                )
                CardItemDivider()
                SettingsNavRow(
                    icon = Icons.Outlined.ContactPhone,
                    title = "Contacts",
                    subtitle = "Customise default apps",
                    onClick = onNavigateToContacts
                )
                CardItemDivider()
                SettingsNavRow(
                    icon = Icons.Outlined.FileCopy,
                    title = "Files",
                    subtitle = "Customise default apps",
                    onClick = onNavigateToFiles
                )
                CardItemDivider()
                SettingsSwitchRow(
                    icon = Icons.Outlined.CalendarToday,
                    title = "Calendar Events",
                    subtitle = "Requires calendar permission",
                    checked = state.calendarEventsEnabled,
                    onCheckedChange = { enable ->
                        if (enable) {
                            calendarPermLauncher.launch(Manifest.permission.READ_CALENDAR)
                        } else {
                            viewModel.setPreference(UnisearchPreferencesRepository.Keys.CALENDAR_EVENTS, false)
                        }
                    }
                )
                CardItemDivider()
                SettingsSwitchRow(
                    icon = Icons.Outlined.Calculate,
                    title = "Calculator",
                    subtitle = "Inline search calculations",
                    checked = state.calculatorEnabled,
                    onCheckedChange = {
                        viewModel.setPreference(UnisearchPreferencesRepository.Keys.CALCULATOR, it)
                    }
                )
            }
        }
    }
}

@Composable
fun AppsSettingsScreen(
    viewModel: UnisearchViewModel,
    onBack: () -> Unit,
    onNavigateToExcludedApps: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var showIconPackSheet by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = AmoledBlack,
        topBar = {
            SettingsTopBar(title = "Apps", onBack = onBack)
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
        ) {
            item { SettingsSectionHeader("Include in search result") }
            item {
                SettingsGroupCard {
                    SettingsSwitchRow(
                        icon = Icons.Outlined.Category,
                        title = "Apps",
                        subtitle = "Searches in ${state.installedApps.size} installed apps",
                        checked = state.includeAppsInSearch,
                        onCheckedChange = {
                            viewModel.setPreference(UnisearchPreferencesRepository.Keys.INCLUDE_APPS, it)
                        }
                    )
                    CardItemDivider()
                    SettingsSwitchRow(
                        icon = Icons.Outlined.Apps,
                        title = "App suggestions",
                        subtitle = "Show or hide suggested apps in search",
                        checked = state.appSuggestionsEnabled,
                        onCheckedChange = {
                            viewModel.setPreference(UnisearchPreferencesRepository.Keys.APP_SUGGESTIONS, it)
                        }
                    )
                }
            }

            item { SettingsSectionHeader("Results preferences") }
            item {
                SettingsGroupCard {
                    SettingsSwitchRow(
                        icon = Icons.Outlined.ShortText,
                        title = "App labels",
                        subtitle = "Show or hide app names in search",
                        checked = state.showAppLabels,
                        onCheckedChange = {
                            viewModel.setPreference(UnisearchPreferencesRepository.Keys.APP_LABELS, it)
                        }
                    )
                    CardItemDivider()
                    SettingsNavRow(
                        icon = Icons.Outlined.Category,
                        title = "Icon pack",
                        subtitle = state.iconPack,
                        trailingType = TrailingType.EXPAND_UP,
                        onClick = { showIconPackSheet = true }
                    )
                    CardItemDivider()
                    SettingsSliderRow(
                        title = "App icon size",
                        value = state.appIconSize,
                        valueRange = 60f..140f,
                        displayValue = state.appIconSize.roundToInt().toString(),
                        onValueChange = {
                            viewModel.setPreference(UnisearchPreferencesRepository.Keys.APP_ICON_SIZE, it)
                        }
                    )
                    CardItemDivider()
                    SettingsSwitchRow(
                        icon = Icons.Outlined.ViewAgenda,
                        title = "Show more suggestions",
                        subtitle = "Display a second row of suggestions",
                        checked = state.showMoreSuggestions,
                        onCheckedChange = {
                            viewModel.setPreference(UnisearchPreferencesRepository.Keys.MORE_SUGGESTIONS, it)
                        }
                    )
                    CardItemDivider()
                    SettingsSwitchRow(
                        icon = Icons.Outlined.Translate,
                        title = "Fuzzy search",
                        subtitle = "Find apps despite typos",
                        checked = state.fuzzySearchEnabled,
                        onCheckedChange = {
                            viewModel.setPreference(UnisearchPreferencesRepository.Keys.FUZZY_SEARCH, it)
                        }
                    )
                    CardItemDivider()
                    SettingsSwitchRow(
                        title = "Quick app launch",
                        subtitle = "Launches first app in search on submit",
                        checked = state.quickAppLaunch,
                        onCheckedChange = {
                            viewModel.setPreference(UnisearchPreferencesRepository.Keys.QUICK_APP_LAUNCH, it)
                        }
                    )
                }
            }

            item { SettingsSectionHeader("Manage results") }
            item {
                SettingsGroupCard {
                    SettingsNavRow(
                        icon = Icons.Outlined.Block,
                        title = "Excluded apps",
                        subtitle = "Apps hidden from search",
                        onClick = onNavigateToExcludedApps
                    )
                    CardItemDivider()
                    SettingsSwitchRow(
                        icon = Icons.Outlined.Refresh,
                        title = "Auto refresh",
                        subtitle = "Sync app list automatically",
                        checked = state.autoRefreshApps,
                        onCheckedChange = {
                            viewModel.setPreference(UnisearchPreferencesRepository.Keys.AUTO_REFRESH_APPS, it)
                        }
                    )
                    CardItemDivider()
                    SettingsNavRow(
                        icon = Icons.Outlined.Refresh,
                        title = "Refresh Apps",
                        subtitle = "Refresh saved app list manually now",
                        trailingType = TrailingType.NONE,
                        onClick = {
                            viewModel.refreshInstalledApps()
                            Toast.makeText(context, "App list refreshed", Toast.LENGTH_SHORT).show()
                        }
                    )
                    CardItemDivider()
                    SettingsSwitchRow(
                        title = "App search animations",
                        subtitle = "Smooth motion effects for search results",
                        checked = state.appSearchAnimations,
                        onCheckedChange = {
                            viewModel.setPreference(UnisearchPreferencesRepository.Keys.APP_ANIMATIONS, it)
                        }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }

    if (showIconPackSheet) {
        IconPackPickerSheet(
            current = state.iconPack,
            onSelect = {
                viewModel.setPreference(UnisearchPreferencesRepository.Keys.ICON_PACK, it)
                showIconPackSheet = false
            },
            onDismiss = { showIconPackSheet = false }
        )
    }
}

@Composable
fun ExcludedAppsScreen(
    viewModel: UnisearchViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var searchOpen by remember { mutableStateOf(false) }
    var filterText by remember { mutableStateOf("") }

    val filteredApps = remember(state.installedApps, filterText) {
        if (filterText.isBlank()) state.installedApps
        else state.installedApps.filter { it.label.contains(filterText, ignoreCase = true) }
    }

    Scaffold(
        containerColor = AmoledBlack,
        topBar = {
            SettingsTopBar(
                title = "Excluded apps",
                onBack = onBack,
                trailingAction = {
                    IconButton(onClick = { searchOpen = !searchOpen }) {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = "Search apps",
                            tint = TextPrimaryLight
                        )
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
        ) {
            if (searchOpen) {
                item {
                    OutlinedTextField(
                        value = filterText,
                        onValueChange = { filterText = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        placeholder = { Text("Filter apps…", color = TextSecondaryMuted) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp)
                    )
                }
            }

            item {
                SettingsGroupCard {
                    filteredApps.forEachIndexed { index, app ->
                        if (index > 0) CardItemDivider()
                        val isHidden = state.excludedPackages.contains(app.packageName)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            EngineMonogramBadge(
                                letter = app.label.take(1).uppercase(),
                                bgColor = if (app.label.startsWith("Arattai")) Color(0xFFFFC107) else ElevatedDark,
                                fgColor = if (app.label.startsWith("Arattai")) Color.Black else Color.White,
                                sizeDp = 38
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = app.label,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimaryLight
                                )
                                Text(
                                    text = "Opened ${app.openCount} times",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondaryMuted
                                )
                            }
                            IconButton(onClick = { viewModel.toggleExcludedApp(app.packageName) }) {
                                Icon(
                                    imageVector = if (isHidden) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                    contentDescription = "Toggle visibility",
                                    tint = if (isHidden) TextSecondaryMuted else IconTintLavender
                                )
                            }
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@Composable
fun WebSearchScreen(
    viewModel: UnisearchViewModel,
    onBack: () -> Unit,
    onNavigateToHistory: () -> Unit = {},
) {
    val state by viewModel.uiState.collectAsState()
    var showClearDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = AmoledBlack,
        topBar = {
            SettingsTopBar(title = "Web Search", onBack = onBack)
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
        ) {
            item { SettingsSectionHeader("Include in search result") }
            item {
                SettingsGroupCard {
                    SettingsSwitchRow(
                        icon = Icons.Outlined.TrendingUp,
                        title = "Web suggestions",
                        subtitle = "Search suggestions from primary search engine",
                        checked = state.webSuggestionsEnabled,
                        onCheckedChange = {
                            viewModel.setPreference(UnisearchPreferencesRepository.Keys.WEB_SUGGESTIONS, it)
                        }
                    )
                    CardItemDivider()
                    SettingsSwitchRow(
                        title = "Include previous searches",
                        subtitle = "Show recent searches",
                        checked = state.includePreviousSearches,
                        onCheckedChange = {
                            viewModel.setPreference(UnisearchPreferencesRepository.Keys.PREVIOUS_SEARCHES, it)
                        }
                    )
                }
            }

            item { SettingsSectionHeader("Results preferences") }
            item {
                SettingsGroupCard {
                    SettingsSliderRow(
                        title = "Suggestions count",
                        value = state.webSuggestionsCount,
                        valueRange = 1f..10f,
                        displayValue = state.webSuggestionsCount.roundToInt().toString(),
                        onValueChange = {
                            viewModel.setPreference(UnisearchPreferencesRepository.Keys.SUGGESTIONS_COUNT, it)
                        }
                    )
                }
            }

            item { SettingsSectionHeader("Manage results") }
            item {
                SettingsGroupCard {
                    SettingsSwitchRow(
                        icon = Icons.Outlined.EditNote,
                        title = "Record history",
                        subtitle = "Save your recent search queries",
                        checked = state.recordSearchHistory,
                        onCheckedChange = {
                            viewModel.setPreference(UnisearchPreferencesRepository.Keys.RECORD_HISTORY, it)
                        }
                    )
                    CardItemDivider()
                    SettingsNavRow(
                        icon = Icons.Outlined.History,
                        title = "Search history",
                        subtitle = "View or clear search history (${state.recentQueries.size} saved)",
                        onClick = onNavigateToHistory
                    )
                }
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = SheetContainerDark,
            title = { Text("Search History", color = TextPrimaryLight) },
            text = {
                Text(
                    text = if (state.recentQueries.isEmpty()) "No recent search queries recorded."
                    else state.recentQueries.joinToString("\n• ", prefix = "• "),
                    color = TextSecondaryMuted
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.clearSearchHistory()
                    showClearDialog = false
                }) {
                    Text("Clear All", color = TextPrimaryLight)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Close", color = TextSecondaryMuted)
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactSearchScreen(
    viewModel: UnisearchViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var pickerTarget by remember { mutableStateOf<String?>(null) }

    val contactPerm = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        viewModel.setPreference(UnisearchPreferencesRepository.Keys.CONTACTS_SEARCH, granted)
    }
    val callPerm = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        viewModel.setPreference(UnisearchPreferencesRepository.Keys.DIRECT_CALL, granted)
    }

    Scaffold(
        containerColor = AmoledBlack,
        topBar = {
            SettingsTopBar(title = "Contact Search", onBack = onBack)
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
        ) {
            item { SettingsSectionHeader("Include in search result") }
            item {
                SettingsGroupCard {
                    SettingsSwitchRow(
                        icon = Icons.Outlined.ContactPhone,
                        title = "Contacts",
                        subtitle = "Requires contact permission",
                        checked = state.contactsSearchEnabled,
                        onCheckedChange = { enable ->
                            if (enable) contactPerm.launch(Manifest.permission.READ_CONTACTS)
                            else viewModel.setPreference(UnisearchPreferencesRepository.Keys.CONTACTS_SEARCH, false)
                        }
                    )
                }
            }

            item { SettingsSectionHeader("Results preferences") }
            item {
                SettingsGroupCard {
                    SettingsSliderRow(
                        title = "Max contacts in search",
                        value = state.maxContactsInSearch,
                        valueRange = 1f..15f,
                        displayValue = state.maxContactsInSearch.roundToInt().toString(),
                        onValueChange = {
                            viewModel.setPreference(UnisearchPreferencesRepository.Keys.MAX_CONTACTS, it)
                        }
                    )
                }
            }

            item { SettingsSectionHeader("Manage results") }
            item {
                SettingsGroupCard {
                    SettingsNavRow(
                        leadingBadge = {
                            AppBadge(
                                packageName = state.defaultPhoneApp,
                                fallbackLetter = "P",
                                fallbackColor = Color(0xFF1E3A5F),
                                sizeDp = 34
                            )
                        },
                        title = "Phone app",
                        subtitle = if (state.defaultPhoneApp.isBlank()) "Device default"
                            else AppChooser.labelFor(context, state.defaultPhoneApp) ?: state.defaultPhoneApp,
                        trailingType = TrailingType.EXPAND_UP,
                        onClick = { pickerTarget = "Phone app" }
                    )
                    CardItemDivider()
                    SettingsSwitchRow(
                        icon = Icons.Outlined.Phone,
                        title = "Direct call",
                        subtitle = if (state.directCallEnabled) "Call directly from search" else "Phone permission denied!",
                        checked = state.directCallEnabled,
                        onCheckedChange = { enable ->
                            if (enable) callPerm.launch(Manifest.permission.CALL_PHONE)
                            else viewModel.setPreference(UnisearchPreferencesRepository.Keys.DIRECT_CALL, false)
                        }
                    )
                    CardItemDivider()
                    SettingsNavRow(
                        leadingBadge = {
                            AppBadge(
                                packageName = state.defaultMessageApp,
                                fallbackLetter = "M",
                                fallbackColor = Color(0xFF1B5E20),
                                sizeDp = 34
                            )
                        },
                        title = "Message app",
                        subtitle = if (state.defaultMessageApp.isBlank()) "Device default"
                            else AppChooser.labelFor(context, state.defaultMessageApp) ?: state.defaultMessageApp,
                        trailingType = TrailingType.EXPAND_UP,
                        onClick = { pickerTarget = "Message app" }
                    )
                    CardItemDivider()
                    SettingsNavRow(
                        leadingBadge = { EngineMonogramBadge("Z", Color(0xFF1565C0), sizeDp = 34) },
                        title = "Email app",
                        subtitle = state.defaultEmailApp,
                        trailingType = TrailingType.EXPAND_UP,
                        onClick = { pickerTarget = "Email app" }
                    )
                    CardItemDivider()
                    SettingsNavRow(
                        title = "More apps",
                        subtitle = "Manage or add more contact apps",
                        onClick = {
                            Toast.makeText(context, "Nijatva Sampark integration ready", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        }
    }

    if (pickerTarget != null) {
        val options = remember(pickerTarget) {
            AppChooser.appsFor(context, AppChooser.contactIntent(pickerTarget!!))
        }
        ModalBottomSheet(
            onDismissRequest = { pickerTarget = null },
            containerColor = SheetContainerDark
        ) {
            Column(modifier = Modifier.padding(bottom = 24.dp)) {
                Text(
                    text = "Select $pickerTarget",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimaryLight,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                )
                if (options.isEmpty()) {
                    Text(
                        text = "No app on this device handles that action",
                        fontSize = 13.5.sp,
                        color = TextSecondaryMuted,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                    )
                }
                options.forEach { choice ->
                    SettingsNavRow(
                        leadingBadge = {
                            AppBadge(
                                packageName = choice.packageName,
                                fallbackLetter = choice.label.take(1).uppercase(),
                                fallbackColor = CardSlateDark,
                                sizeDp = 30
                            )
                        },
                        title = choice.label,
                        trailingType = TrailingType.NONE,
                        onClick = {
                            viewModel.updateFileDefaultApp(pickerTarget!!, choice.packageName)
                            pickerTarget = null
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FileSearchScreen(
    viewModel: UnisearchViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var pickerTarget by remember { mutableStateOf<String?>(null) }

    val fileHandlers = listOf(
        Triple("Image app", state.imageApp, Color(0xFF1976D2)),
        Triple("Video app", state.videoApp, Color(0xFF6A1B9A)),
        Triple("Audio app", state.audioApp, Color(0xFFC62828)),
        Triple("Text app", state.textApp, Color(0xFF2E7D32)),
        Triple("Pdf app", state.pdfApp, CardSlateDark),
        Triple("Zip app", state.zipApp, CardSlateDark),
        Triple("Ppt app", state.pptApp, CardSlateDark),
        Triple("Excel/csv app", state.excelApp, CardSlateDark),
        Triple("Word app", state.wordApp, CardSlateDark),
        Triple("Explorer app", state.explorerApp, CardSlateDark)
    )

    // The stored value is a package name; show the app's current name, not the old label.
    fun labelOf(stored: String): String =
        if (stored.isBlank()) "Device default"
        else AppChooser.labelFor(context, stored) ?: stored

    Scaffold(
        containerColor = AmoledBlack,
        topBar = {
            SettingsTopBar(title = "File Search", onBack = onBack)
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
        ) {
            item { SettingsSectionHeader("Include in search result") }
            item {
                SettingsGroupCard {
                    SettingsSwitchRow(
                        icon = Icons.Outlined.FileCopy,
                        title = "Files & folders",
                        subtitle = "Requires storage permission",
                        checked = state.fileSearchEnabled,
                        onCheckedChange = {
                            viewModel.setPreference(UnisearchPreferencesRepository.Keys.FILE_SEARCH, it)
                        }
                    )
                }
            }

            item { SettingsSectionHeader("Results preferences") }
            item {
                SettingsGroupCard {
                    SettingsSliderRow(
                        title = "Max files in search",
                        value = state.maxFilesInSearch,
                        valueRange = 1f..20f,
                        displayValue = state.maxFilesInSearch.roundToInt().toString(),
                        onValueChange = {
                            viewModel.setPreference(UnisearchPreferencesRepository.Keys.MAX_FILES, it)
                        }
                    )
                    CardItemDivider()
                    SettingsSwitchRow(
                        icon = Icons.Outlined.PhotoLibrary,
                        title = "Media Thumbnails",
                        subtitle = "Shows photo & video thumbnails",
                        checked = state.mediaThumbnailsEnabled,
                        onCheckedChange = {
                            viewModel.setPreference(UnisearchPreferencesRepository.Keys.MEDIA_THUMBNAILS, it)
                        }
                    )
                    CardItemDivider()
                    SettingsSwitchRow(
                        icon = Icons.Outlined.FolderOpen,
                        title = "Include hidden files",
                        subtitle = "Include hidden files/folders in search",
                        checked = state.includeHiddenFiles,
                        onCheckedChange = {
                            viewModel.setPreference(UnisearchPreferencesRepository.Keys.HIDDEN_FILES, it)
                        }
                    )
                }
            }

            item { SettingsSectionHeader("Manage results") }
            item {
                SettingsGroupCard {
                    fileHandlers.forEachIndexed { idx, (label, selectedApp, badgeBg) ->
                        if (idx > 0) CardItemDivider()
                        SettingsNavRow(
                            leadingBadge = {
                                AppBadge(
                                    packageName = selectedApp,
                                    fallbackLetter = labelOf(selectedApp).take(1).uppercase(),
                                    fallbackColor = badgeBg,
                                    sizeDp = 34
                                )
                            },
                            title = label,
                            subtitle = labelOf(selectedApp),
                            trailingType = TrailingType.EXPAND_UP,
                            onClick = { pickerTarget = label }
                        )
                    }
                    CardItemDivider()
                    SettingsNavRow(
                        title = "More apps",
                        subtitle = "Manage or add more file apps",
                        onClick = {
                            Toast.makeText(context, "All file handlers mapped to Nijatva suite", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }

    if (pickerTarget != null) {
        val candidates = remember(pickerTarget) {
            AppChooser.appsFor(context, AppChooser.fileIntent(pickerTarget!!))
        }
        ModalBottomSheet(
            onDismissRequest = { pickerTarget = null },
            containerColor = SheetContainerDark
        ) {
            Column(modifier = Modifier.padding(bottom = 24.dp)) {
                Text(
                    text = "Select $pickerTarget",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimaryLight,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                )
                if (candidates.isEmpty()) {
                    Text(
                        text = "No app on this device handles that file type",
                        fontSize = 13.5.sp,
                        color = TextSecondaryMuted,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                    )
                }
                candidates.forEach { choice ->
                    SettingsNavRow(
                        leadingBadge = {
                            AppBadge(
                                packageName = choice.packageName,
                                fallbackLetter = choice.label.take(1).uppercase(),
                                fallbackColor = CardSlateDark,
                                sizeDp = 30
                            )
                        },
                        title = choice.label,
                        trailingType = TrailingType.NONE,
                        onClick = {
                            viewModel.updateFileDefaultApp(pickerTarget!!, choice.packageName)
                            pickerTarget = null
                        }
                    )
                }
            }
        }
    }
}
