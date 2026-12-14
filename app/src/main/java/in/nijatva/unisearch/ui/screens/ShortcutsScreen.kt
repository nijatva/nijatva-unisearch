package `in`.nijatva.unisearch.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.KeyboardCommandKey
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import `in`.nijatva.unisearch.data.ShortcutAppUiModel
import `in`.nijatva.unisearch.data.UnisearchPreferencesRepository
import `in`.nijatva.unisearch.helper.AppIconLoader
import `in`.nijatva.unisearch.ui.components.CardItemDivider
import `in`.nijatva.unisearch.ui.components.SettingsGroupCard
import `in`.nijatva.unisearch.ui.components.SettingsNavRow
import `in`.nijatva.unisearch.ui.components.SettingsSectionHeader
import `in`.nijatva.unisearch.ui.components.SettingsSliderRow
import `in`.nijatva.unisearch.ui.components.SettingsSwitchRow
import `in`.nijatva.unisearch.ui.components.SettingsTopBar
import `in`.nijatva.unisearch.ui.components.TrailingType
import `in`.nijatva.unisearch.ui.theme.AmoledBlack
import `in`.nijatva.unisearch.ui.theme.CardSlateDark
import `in`.nijatva.unisearch.ui.theme.IconTintLavender
import `in`.nijatva.unisearch.ui.theme.TextPrimaryLight
import `in`.nijatva.unisearch.ui.theme.TextSecondaryMuted
import `in`.nijatva.unisearch.viewmodel.UnisearchViewModel
import kotlin.math.roundToInt

/**
 * Shortcuts: whether app shortcuts take part in search, how many suggestions come back,
 * and the way into the per-app list.
 */
@Composable
fun ShortcutsScreen(
    viewModel: UnisearchViewModel,
    onBack: () -> Unit,
    onNavigateToAppShortcuts: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val appCount = state.shortcutApps.size
    val countLine = if (appCount > 0) {
        "Manage shortcuts for $appCount apps"
    } else {
        "Manage shortcuts for installed apps"
    }

    Scaffold(
        containerColor = AmoledBlack,
        topBar = { SettingsTopBar(title = "Shortcuts", onBack = onBack) }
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
                        icon = Icons.Outlined.KeyboardCommandKey,
                        title = "Shortcuts",
                        subtitle = countLine,
                        checked = state.shortcutsEnabled,
                        onCheckedChange = {
                            viewModel.setPreference(UnisearchPreferencesRepository.Keys.SHORTCUTS, it)
                        }
                    )
                    CardItemDivider()
                    SettingsSwitchRow(
                        title = "Include recent shortcuts",
                        subtitle = "Show recently used shortcuts as suggestions",
                        checked = state.includeRecentShortcuts,
                        onCheckedChange = {
                            viewModel.setPreference(UnisearchPreferencesRepository.Keys.RECENT_SHORTCUTS, it)
                        }
                    )
                }
            }

            item { SettingsSectionHeader("Results preferences") }
            item {
                SettingsGroupCard {
                    SettingsSliderRow(
                        title = "Max shortcuts suggestions",
                        value = state.maxShortcutsSuggestions,
                        valueRange = 1f..10f,
                        displayValue = state.maxShortcutsSuggestions.roundToInt().toString(),
                        onValueChange = {
                            viewModel.setPreference(UnisearchPreferencesRepository.Keys.MAX_SHORTCUTS, it)
                        }
                    )
                }
            }

            item { SettingsSectionHeader("Manage results") }
            item {
                SettingsGroupCard {
                    SettingsNavRow(
                        icon = Icons.Outlined.KeyboardCommandKey,
                        title = "App Shortcuts",
                        subtitle = countLine,
                        onClick = onNavigateToAppShortcuts
                    )
                    CardItemDivider()
                    SettingsNavRow(
                        icon = Icons.Outlined.Refresh,
                        title = "Refresh Shortcuts",
                        subtitle = if (state.shortcutsRefreshing) {
                            "Refreshing…"
                        } else {
                            "Refresh saved shortcuts list manually now"
                        },
                        trailingType = TrailingType.NONE,
                        onClick = { viewModel.refreshShortcuts() }
                    )
                }
            }
        }
    }
}

/** Every app that publishes at least one shortcut, with a search field over the list. */
@Composable
fun AppShortcutsScreen(
    viewModel: UnisearchViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var searching by remember { mutableStateOf(false) }
    var filter by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        if (state.shortcutApps.isEmpty()) viewModel.refreshShortcuts()
    }

    val apps = remember(state.shortcutApps, filter) {
        if (filter.isBlank()) {
            state.shortcutApps
        } else {
            state.shortcutApps.filter { it.label.contains(filter, ignoreCase = true) }
        }
    }

    Scaffold(
        containerColor = AmoledBlack,
        topBar = {
            SettingsTopBar(
                title = "App Shortcuts",
                onBack = onBack,
                trailingAction = {
                    IconButton(onClick = {
                        searching = !searching
                        if (!searching) filter = ""
                    }) {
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (searching) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .background(CardSlateDark, RoundedCornerShape(20.dp))
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    if (filter.isEmpty()) {
                        Text(
                            text = "Search apps…",
                            color = TextSecondaryMuted,
                            fontSize = 15.sp
                        )
                    }
                    BasicTextField(
                        value = filter,
                        onValueChange = { filter = it },
                        singleLine = true,
                        textStyle = TextStyle(color = TextPrimaryLight, fontSize = 15.sp),
                        cursorBrush = SolidColor(IconTintLavender),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            if (apps.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (state.shortcutsRefreshing) {
                            "Reading shortcuts…"
                        } else {
                            "No app shortcuts found yet. Use Refresh Shortcuts on the Shortcuts screen."
                        },
                        color = TextSecondaryMuted,
                        fontSize = 14.sp
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(apps, key = { it.packageName }) { app ->
                        ShortcutAppRow(app = app, iconPack = state.iconPack)
                    }
                }
            }
        }
    }
}

@Composable
private fun ShortcutAppRow(app: ShortcutAppUiModel, iconPack: String) {
    val context = LocalContext.current
    val icon = remember(app.packageName, iconPack) {
        AppIconLoader.load(context, app.packageName)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(CardSlateDark, RoundedCornerShape(20.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(44.dp),
            contentAlignment = Alignment.Center
        ) {
            if (icon != null) {
                Image(
                    bitmap = icon,
                    contentDescription = app.label,
                    modifier = Modifier.size(40.dp)
                )
            } else {
                Text(
                    text = app.label.take(1).uppercase(),
                    color = TextPrimaryLight,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = app.label,
                color = TextPrimaryLight,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${app.shortcutCount} shortcuts",
                color = TextSecondaryMuted,
                fontSize = 13.sp
            )
        }
    }
}
