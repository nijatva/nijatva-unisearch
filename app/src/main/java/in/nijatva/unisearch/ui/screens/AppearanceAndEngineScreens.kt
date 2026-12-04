package `in`.nijatva.unisearch.ui.screens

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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Brush
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.DragIndicator
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.PlaylistAdd
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.ui.platform.LocalContext
import `in`.nijatva.unisearch.helper.IconPackHelper
import android.content.Intent
import android.net.Uri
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import `in`.nijatva.unisearch.data.UnisearchPreferencesRepository
import `in`.nijatva.unisearch.ui.components.CardItemDivider
import `in`.nijatva.unisearch.ui.components.EngineIcon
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
import `in`.nijatva.unisearch.viewmodel.UnisearchViewModel
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppearanceScreen(
    viewModel: UnisearchViewModel,
    onBack: () -> Unit,
    onNavigateToSearchEngine: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val packLabel = remember(state.iconPack) {
        if (state.iconPack.isBlank()) {
            "System"
        } else {
            runCatching {
                IconPackHelper.availablePacks(context)
                    .firstOrNull { it.first == state.iconPack }?.second
            }.getOrNull() ?: "System"
        }
    }
    var showSeasonalSheet by remember { mutableStateOf(false) }
    var showIconPackSheet by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = AmoledBlack,
        topBar = {
            SettingsTopBar(title = "Appearance", onBack = onBack)
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
        ) {
            item { SettingsSectionHeader("App Theme") }
            item {
                SettingsGroupCard {
                    SettingsNavRow(
                        icon = Icons.Outlined.Brush,
                        title = "Theme",
                        subtitle = state.appThemeMode,
                        trailingType = TrailingType.NONE,
                        onClick = {
                            val next = when (state.appThemeMode) {
                                "System Default" -> "AMOLED Dark"
                                "AMOLED Dark" -> "Light"
                                else -> "System Default"
                            }
                            viewModel.setPreference(UnisearchPreferencesRepository.Keys.APP_THEME, next)
                        }
                    )
                    CardItemDivider()
                    SettingsNavRow(
                        icon = Icons.Outlined.AutoAwesome,
                        title = "Seasonal theme",
                        subtitle = state.seasonalTheme,
                        trailingType = TrailingType.EXPAND_UP,
                        onClick = { showSeasonalSheet = true }
                    )
                    CardItemDivider()
                    SettingsNavRow(
                        icon = Icons.Outlined.Category,
                        title = "Icon pack",
                        subtitle = packLabel,
                        trailingType = TrailingType.EXPAND_UP,
                        onClick = { showIconPackSheet = true }
                    )
                }
            }

            item { SettingsSectionHeader("Search Background") }
            item {
                SettingsGroupCard {
                    SettingsSliderRow(
                        title = "Background blur",
                        value = state.backgroundBlur,
                        valueRange = 0f..100f,
                        displayValue = state.backgroundBlur.roundToInt().toString(),
                        onValueChange = {
                            viewModel.setPreference(UnisearchPreferencesRepository.Keys.BG_BLUR, it)
                        }
                    )
                    CardItemDivider()
                    SettingsSliderRow(
                        title = "Background transparency",
                        value = state.backgroundTransparency,
                        valueRange = 0f..100f,
                        displayValue = state.backgroundTransparency.roundToInt().toString(),
                        onValueChange = {
                            viewModel.setPreference(UnisearchPreferencesRepository.Keys.BG_TRANSPARENCY, it)
                        }
                    )
                    CardItemDivider()
                    SettingsSwitchRow(
                        title = "Wallpaper background",
                        subtitle = "Display your wallpaper behind the app",
                        checked = state.wallpaperBackground,
                        onCheckedChange = {
                            viewModel.setPreference(UnisearchPreferencesRepository.Keys.WALLPAPER_BG, it)
                        }
                    )
                }
            }

            item { SettingsSectionHeader("Searchbar & Results") }
            item {
                SettingsGroupCard {
                    SettingsSwitchRow(
                        title = "Bottom searchbar",
                        subtitle = "Shows search bar on bottom",
                        checked = state.bottomSearchbar,
                        onCheckedChange = {
                            viewModel.setPreference(UnisearchPreferencesRepository.Keys.BOTTOM_SEARCHBAR, it)
                        }
                    )
                    CardItemDivider()
                    SettingsSwitchRow(
                        title = "Bottom search results",
                        subtitle = "Shows result starting from bottom",
                        checked = state.bottomSearchResults,
                        onCheckedChange = {
                            viewModel.setPreference(UnisearchPreferencesRepository.Keys.BOTTOM_RESULTS, it)
                        }
                    )
                }
            }

            item { SettingsSectionHeader("Quick search engines") }
            item {
                SettingsGroupCard {
                    SettingsSwitchRow(
                        icon = Icons.Outlined.MoreHoriz,
                        title = "Show Compact List",
                        subtitle = "Visible in horizontal list above keyboard",
                        checked = state.showCompactList,
                        onCheckedChange = {
                            viewModel.setPreference(UnisearchPreferencesRepository.Keys.COMPACT_LIST, it)
                        }
                    )
                    CardItemDivider()
                    SettingsNavRow(
                        icon = Icons.Outlined.Public,
                        title = "Search Engine",
                        subtitle = "Search engine, url, quick search",
                        onClick = onNavigateToSearchEngine
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }

    if (showSeasonalSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSeasonalSheet = false },
            containerColor = SheetContainerDark
        ) {
            Column(modifier = Modifier.padding(bottom = 28.dp)) {
                Text(
                    text = "Choose Seasonal Theme",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimaryLight,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                )
                SettingsNavRow(
                    icon = Icons.Outlined.AutoAwesome,
                    title = "Auto (Based on Dates)",
                    trailingType = TrailingType.NONE,
                    onClick = {
                        viewModel.setPreference(UnisearchPreferencesRepository.Keys.SEASONAL_THEME, "Auto (Based on Dates)")
                        showSeasonalSheet = false
                    }
                )
                SettingsNavRow(
                    icon = Icons.Outlined.VisibilityOff,
                    title = "None (Disable Theming)",
                    trailingType = TrailingType.NONE,
                    onClick = {
                        viewModel.setPreference(UnisearchPreferencesRepository.Keys.SEASONAL_THEME, "None (Disable Theming)")
                        showSeasonalSheet = false
                    }
                )
                SettingsNavRow(
                    leadingBadge = {
                        EngineMonogramBadge("🎄", Color(0xFF1F2B24), sizeDp = 32)
                    },
                    title = "Christmas",
                    subtitle = "Search for christmas, santa, snow, winter, xmas",
                    trailingType = TrailingType.NONE,
                    onClick = {
                        viewModel.setPreference(UnisearchPreferencesRepository.Keys.SEASONAL_THEME, "Christmas")
                        showSeasonalSheet = false
                    }
                )
                SettingsNavRow(
                    leadingBadge = {
                        EngineMonogramBadge("★", Color(0xFF332910), Color(0xFFFFD54F), sizeDp = 32)
                    },
                    title = "New Year",
                    subtitle = "Search for new year, happy new year, 2026, countdown, fireworks",
                    trailingType = TrailingType.NONE,
                    onClick = {
                        viewModel.setPreference(UnisearchPreferencesRepository.Keys.SEASONAL_THEME, "New Year")
                        showSeasonalSheet = false
                    }
                )
            }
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IconPackPickerSheet(
    current: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    // Every installed pack, read from the device rather than invented here.
    val packs = remember { IconPackHelper.availablePacks(context) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = SheetContainerDark
    ) {
        Column(modifier = Modifier.padding(bottom = 28.dp)) {
            Text(
                text = "Select Icon pack",
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                color = TextPrimaryLight,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
            )
            SettingsNavRow(
                icon = Icons.Outlined.Category,
                title = "System",
                subtitle = if (current.isBlank()) "In use" else null,
                trailingType = TrailingType.NONE,
                onClick = { onSelect("") }
            )
            packs.forEach { (packageName, label) ->
                SettingsNavRow(
                    icon = Icons.Outlined.Palette,
                    title = label,
                    subtitle = if (current == packageName) "In use" else null,
                    trailingType = TrailingType.NONE,
                    onClick = { onSelect(packageName) }
                )
            }
            if (packs.isEmpty()) {
                SettingsNavRow(
                    icon = Icons.Outlined.Download,
                    title = "No icon packs installed",
                    subtitle = "Install a pack from the Play Store, then reopen this sheet",
                    trailingType = TrailingType.NONE,
                    onClick = {
                        runCatching {
                            context.startActivity(
                                Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse("https://play.google.com/store/search?q=icon%20pack&c=apps")
                                )
                            )
                        }
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchEngineScreen(
    viewModel: UnisearchViewModel,
    onBack: () -> Unit,
    onNavigateToQuickSearchApps: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var showEnginePicker by remember { mutableStateOf(false) }
    var showCustomUrlDialog by remember { mutableStateOf(false) }
    var tempUrl by remember(state.customSearchUrl) { mutableStateOf(state.customSearchUrl) }

    val selectedEngine = state.quickSearchApps.find { it.id == state.primarySearchEngineId }
        ?: state.quickSearchApps.first()

    Scaffold(
        containerColor = AmoledBlack,
        topBar = {
            SettingsTopBar(title = "Search Engine", onBack = onBack)
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
        ) {
            item { SettingsSectionHeader("Primary search app") }
            item {
                SettingsGroupCard {
                    SettingsNavRow(
                        leadingBadge = {
                            EngineIcon(engine = selectedEngine, sizeDp = 36)
                        },
                        title = "Open search with",
                        subtitle = "${selectedEngine.name} (Default)",
                        trailingType = TrailingType.EXPAND_UP,
                        onClick = { showEnginePicker = true }
                    )
                    CardItemDivider()
                    SettingsNavRow(
                        icon = Icons.Outlined.Public,
                        title = "Search Engine",
                        subtitle = "Set custom search engine link",
                        trailingType = TrailingType.NONE,
                        onClick = { showCustomUrlDialog = true }
                    )
                    CardItemDivider()
                    SettingsSwitchRow(
                        icon = Icons.Outlined.Search,
                        title = "Primary search icon",
                        subtitle = "Use primary engine icon in app for any search",
                        checked = state.usePrimaryEmblemInApp,
                        onCheckedChange = {
                            viewModel.setPreference(UnisearchPreferencesRepository.Keys.USE_PRIMARY_EMBLEM, it)
                        }
                    )
                }
            }

            item { SettingsSectionHeader("More search apps") }
            item {
                SettingsGroupCard {
                    SettingsSwitchRow(
                        icon = Icons.Outlined.PlaylistAdd,
                        title = "Quick Search",
                        subtitle = "Show or hide quick search apps",
                        checked = state.quickSearchEnabled,
                        onCheckedChange = {
                            viewModel.setPreference(UnisearchPreferencesRepository.Keys.QUICK_SEARCH, it)
                        }
                    )
                    CardItemDivider()
                    SettingsSwitchRow(
                        icon = Icons.Outlined.MoreHoriz,
                        title = "Show Compact List",
                        subtitle = "Visible in horizontal list above keyboard",
                        checked = state.showCompactList,
                        onCheckedChange = {
                            viewModel.setPreference(UnisearchPreferencesRepository.Keys.COMPACT_LIST, it)
                        }
                    )
                    CardItemDivider()
                    SettingsNavRow(
                        icon = Icons.Outlined.SwapVert,
                        title = "Manage search apps",
                        subtitle = "Hide or reorder search apps",
                        onClick = onNavigateToQuickSearchApps
                    )
                }
            }
        }
    }

    if (showEnginePicker) {
        ModalBottomSheet(
            onDismissRequest = { showEnginePicker = false },
            containerColor = SheetContainerDark
        ) {
            LazyColumn(
                modifier = Modifier.padding(bottom = 24.dp)
            ) {
                item {
                    Text(
                        text = "Open search with",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextPrimaryLight,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                    )
                }
                itemsIndexed(state.quickSearchApps) { _, engine ->
                    SettingsNavRow(
                        leadingBadge = {
                            EngineIcon(engine = engine, sizeDp = 36)
                        },
                        title = engine.name,
                        subtitle = engine.subtitle,
                        trailingType = TrailingType.NONE,
                        onClick = {
                            viewModel.setPreference(UnisearchPreferencesRepository.Keys.PRIMARY_ENGINE, engine.id)
                            showEnginePicker = false
                        }
                    )
                }
            }
        }
    }

    if (showCustomUrlDialog) {
        AlertDialog(
            onDismissRequest = { showCustomUrlDialog = false },
            containerColor = SheetContainerDark,
            title = { Text("Custom Search Engine URL", color = TextPrimaryLight) },
            text = {
                OutlinedTextField(
                    value = tempUrl,
                    onValueChange = { tempUrl = it },
                    singleLine = true,
                    label = { Text("Use %s for query") }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.setPreference(UnisearchPreferencesRepository.Keys.CUSTOM_SEARCH_URL, tempUrl)
                    showCustomUrlDialog = false
                }) {
                    Text("Save", color = TextPrimaryLight)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomUrlDialog = false }) {
                    Text("Cancel", color = TextSecondaryMuted)
                }
            }
        )
    }
}

@Composable
fun QuickSearchAppsScreen(
    viewModel: UnisearchViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        containerColor = AmoledBlack,
        topBar = {
            SettingsTopBar(title = "Quick search apps", onBack = onBack)
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
        ) {
            item {
                SettingsGroupCard {
                    state.quickSearchApps.forEachIndexed { index, app ->
                        if (index > 0) CardItemDivider()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            EngineIcon(engine = app, sizeDp = 36)
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(
                                text = app.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimaryLight,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { viewModel.toggleQuickSearchAppVisibility(app.id) }) {
                                Icon(
                                    imageVector = if (app.isVisibleInQuickSearch) {
                                        Icons.Outlined.Visibility
                                    } else {
                                        Icons.Outlined.VisibilityOff
                                    },
                                    contentDescription = "Toggle visibility",
                                    tint = if (app.isVisibleInQuickSearch) IconTintLavender else TextSecondaryMuted
                                )
                            }
                            IconButton(onClick = { viewModel.moveQuickSearchAppUp(index) }) {
                                Icon(
                                    imageVector = Icons.Outlined.DragIndicator,
                                    contentDescription = "Move up",
                                    tint = TextSecondaryMuted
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
