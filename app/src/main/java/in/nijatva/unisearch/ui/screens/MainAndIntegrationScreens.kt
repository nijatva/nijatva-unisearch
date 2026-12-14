package `in`.nijatva.unisearch.ui.screens

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddHome
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.MicNone
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.PictureInPictureAlt
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.RocketLaunch
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material.icons.outlined.ToggleOff
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import `in`.nijatva.unisearch.data.InstalledAppUiModel
import `in`.nijatva.unisearch.data.SearchMatchItem
import android.content.Context
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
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
import `in`.nijatva.unisearch.engine.DeviceSearchEngine
import `in`.nijatva.unisearch.helper.AppIconLoader
import `in`.nijatva.unisearch.ui.theme.AmoledBlack
import `in`.nijatva.unisearch.ui.theme.CardSlateDark
import `in`.nijatva.unisearch.ui.theme.IconTintLavender
import `in`.nijatva.unisearch.ui.theme.SheetContainerDark
import `in`.nijatva.unisearch.ui.theme.TextPrimaryLight
import `in`.nijatva.unisearch.ui.theme.TextSecondaryMuted
import `in`.nijatva.unisearch.ui.theme.AccentBlueThumb
import `in`.nijatva.unisearch.ui.theme.CardDividerDark
import `in`.nijatva.unisearch.ui.theme.ElevatedDark
import `in`.nijatva.unisearch.ui.theme.RowHoverDark
import `in`.nijatva.unisearch.ui.theme.SliderInactiveTrack
import `in`.nijatva.unisearch.ui.theme.SwitchUncheckedBorder
import `in`.nijatva.unisearch.ui.theme.SwitchUncheckedTrack
import `in`.nijatva.unisearch.viewmodel.UnisearchViewModel
import `in`.nijatva.unisearch.widget.UnisearchWidgetProvider

@Composable
fun UniversalSearchHomeScreen(
    viewModel: UnisearchViewModel,
    onOpenSettings: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val focusRequester = remember { FocusRequester() }
    var query by remember { mutableStateOf("") }
    var hasFocus by remember { mutableStateOf(false) }
    val results = remember(query, state) { viewModel.evaluateQuery(query) }

    val engines = remember(state.quickSearchApps) {
        state.quickSearchApps.filter { it.isVisibleInQuickSearch }
    }
    val primary = remember(state.quickSearchApps, state.primarySearchEngineId) {
        state.quickSearchApps.firstOrNull { it.id == state.primarySearchEngineId }
            ?: state.quickSearchApps.firstOrNull()
    }

    LaunchedEffect(Unit) {
        // The whole point of the screen is typing, so the field takes focus on open.
        runCatching { focusRequester.requestFocus() }
    }

    Scaffold(containerColor = AmoledBlack) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Wordmark: the app's name, and only here on the home screen.
            Text(
                text = "Nijatva Search",
                color = TextPrimaryLight,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.3.sp,
                modifier = Modifier.padding(start = 20.dp, top = 14.dp)
            )

            // ---------------------------------------------------------- search bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 8.dp, top = 10.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                EngineMonogramBadge(
                    letter = primary?.badgeText ?: "G",
                    bgColor = Color(primary?.badgeBgHex ?: 0xFFFFFFFF),
                    fgColor = Color(primary?.badgeFgHex ?: 0xFF1A73E8),
                    sizeDp = 30
                )
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 14.dp)
                        .focusRequester(focusRequester)
                        .onFocusChanged { hasFocus = it.isFocused },
                    singleLine = true,
                    textStyle = TextStyle(color = TextPrimaryLight, fontSize = 19.sp),
                    cursorBrush = SolidColor(IconTintLavender),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            viewModel.addSearchQuery(query)
                            val first = results.firstOrNull()
                            if (first != null && first.category == "Web") {
                                runCatching {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse(first.actionPayload))
                                    )
                                }
                            }
                        }
                    ),
                    decorationBox = { inner ->
                        Box {
                            if (query.isEmpty()) {
                                Text(
                                    text = "Search…",
                                    color = TextSecondaryMuted,
                                    fontSize = 19.sp
                                )
                            }
                            inner()
                        }
                    }
                )
                IconButton(onClick = onOpenSettings) {
                    Icon(
                        imageVector = Icons.Outlined.Tune,
                        contentDescription = "App Settings",
                        tint = TextPrimaryLight
                    )
                }
            }

            // ---------------------------------------------------------- content
            if (query.isBlank()) {
                AppGrid(
                    apps = state.installedApps,
                    showLabels = state.showAppLabels,
                    iconPack = state.iconPack,
                    modifier = Modifier.weight(1f),
                    onOpen = { packageName ->
                        val launch = context.packageManager.getLaunchIntentForPackage(packageName)
                        if (launch != null) {
                            runCatching { context.startActivity(launch) }
                        }
                    }
                )
            } else {
                ResultsList(
                    results = results,
                    query = query,
                    iconPackKey = state.iconPack,
                    clipboard = clipboard,
                    context = context,
                    viewModel = viewModel,
                    onPickRecent = { query = it },
                    modifier = Modifier.weight(1f)
                )
            }

            // ---------------------------------------------------------- show keyboard
            if (!hasFocus) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(24.dp))
                            .background(ElevatedDark)
                            .clickable {
                                focusRequester.requestFocus()
                                keyboard?.show()
                            }
                            .padding(horizontal = 18.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Keyboard,
                            contentDescription = null,
                            tint = TextPrimaryLight,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Show Keyboard",
                            color = TextPrimaryLight,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // ---------------------------------------------------------- bottom strip
            if (state.quickSearchEnabled && state.showCompactList && engines.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CardSlateDark)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(ElevatedDark)
                            .clickable {
                                focusRequester.requestFocus()
                                keyboard?.show()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = "Search",
                            tint = TextPrimaryLight,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    engines.forEach { engine ->
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    val text = query.trim()
                                    if (text.isBlank()) {
                                        focusRequester.requestFocus()
                                        keyboard?.show()
                                    } else if (engine.searchUrlTemplate.isBlank()) {
                                        // An app-only engine (a browser, for instance) gets the app
                                        // opened rather than a URL it does not have.
                                        val launch = engine.packageName
                                            ?.let { context.packageManager.getLaunchIntentForPackage(it) }
                                        if (launch != null) {
                                            runCatching { context.startActivity(launch) }
                                        }
                                    } else {
                                        val url = engine.searchUrlTemplate
                                            .replace("%s", Uri.encode(text))
                                        runCatching {
                                            context.startActivity(
                                                Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                            )
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            EngineIcon(engine = engine, sizeDp = 34)
                        }
                    }
                }
            }
        }
    }
}

/** The idle screen: every app, five to a row, icon over a one-line label. */
@Composable
private fun AppGrid(
    apps: List<InstalledAppUiModel>,
    showLabels: Boolean,
    iconPack: String,
    modifier: Modifier = Modifier,
    onOpen: (String) -> Unit
) {
    val context = LocalContext.current
    LazyVerticalGrid(
        columns = GridCells.Fixed(5),
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        items(apps, key = { it.packageName }) { app ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onOpen(app.packageName) }
                    .padding(vertical = 4.dp)
            ) {
                val icon = remember(app.packageName, iconPack) {
                    AppIconLoader.load(context, app.packageName)
                }
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(CardSlateDark),
                    contentAlignment = Alignment.Center
                ) {
                    if (icon != null) {
                        Image(
                            bitmap = icon,
                            contentDescription = app.label,
                            modifier = Modifier.size(44.dp)
                        )
                    } else {
                        Text(
                            text = app.label.take(1).uppercase(),
                            color = TextPrimaryLight,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                if (showLabels) {
                    Text(
                        text = app.label,
                        color = TextPrimaryLight,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 6.dp, start = 2.dp, end = 2.dp)
                    )
                }
            }
        }
    }
}

/** Results, one card, every category in the order the view model produced them. */
@Composable
private fun ResultsList(
    results: List<SearchMatchItem>,
    query: String,
    iconPackKey: String,
    clipboard: androidx.compose.ui.platform.ClipboardManager,
    context: android.content.Context,
    viewModel: UnisearchViewModel,
    onPickRecent: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (results.isEmpty()) {
        Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            Text(
                text = "Nothing matches “$query”",
                color = TextSecondaryMuted,
                fontSize = 13.5.sp,
                modifier = Modifier.padding(top = 24.dp)
            )
        }
        return
    }

    LazyColumn(modifier = modifier.fillMaxWidth()) {
        item {
            SettingsGroupCard {
                results.forEachIndexed { index, item ->
                    if (index > 0) CardItemDivider()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                when (item.category) {
                                    "Calculator" -> {
                                        clipboard.setText(AnnotatedString(item.actionPayload))
                                        Toast.makeText(
                                            context, "Copied ${item.actionPayload}", Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                    "Apps" -> {
                                        val launch = context.packageManager
                                            .getLaunchIntentForPackage(item.actionPayload)
                                        if (launch != null) {
                                            runCatching { context.startActivity(launch) }
                                        }
                                    }
                                    "Web" -> {
                                        viewModel.addSearchQuery(query)
                                        runCatching {
                                            context.startActivity(
                                                Intent(Intent.ACTION_VIEW, Uri.parse(item.actionPayload))
                                            )
                                        }
                                    }
                                    "Contacts", "Files", "Calendar", "Shortcuts" -> {
                                        viewModel.addSearchQuery(query)
                                        DeviceSearchEngine.open(context, item)
                                    }
                                    "Recent" -> onPickRecent(item.actionPayload)
                                }
                            }
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val appIcon = remember(item.id, iconPackKey) {
                            if (item.category == "Apps" || item.category == "Shortcuts") {
                                AppIconLoader.load(context, item.actionPayload.substringBefore("||"))
                            } else {
                                null
                            }
                        }
                        if (appIcon != null) {
                            Image(
                                bitmap = appIcon,
                                contentDescription = null,
                                modifier = Modifier
                                    .padding(end = 12.dp)
                                    .size(34.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.title,
                                color = TextPrimaryLight,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = item.subtitle,
                                color = TextSecondaryMuted,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = item.category,
                            color = IconTintLavender,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

@Composable
fun AppSettingsScreen(
    viewModel: UnisearchViewModel,
    onBack: () -> Unit,
    onNavigateToAppearance: () -> Unit,
    onNavigateToSearchResults: () -> Unit,
    onNavigateToSearchEngine: () -> Unit,
    onNavigateToWidgetOptions: () -> Unit,
    onNavigateToLaunchIntegration: () -> Unit,
    onNavigateToFeedback: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    Scaffold(
        containerColor = AmoledBlack,
        topBar = {
            SettingsTopBar(title = "App Settings", onBack = onBack)
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                SettingsGroupCard {
                    SettingsSwitchRow(
                        icon = Icons.Outlined.PictureInPictureAlt,
                        title = "Search Overlay",
                        subtitle = "Opens search window over apps",
                        checked = state.searchOverlayEnabled,
                        onCheckedChange = { enabled ->
                            viewModel.setPreference(UnisearchPreferencesRepository.Keys.SEARCH_OVERLAY, enabled)
                            if (enabled && !Settings.canDrawOverlays(context)) {
                                runCatching {
                                    context.startActivity(
                                        Intent(
                                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                            Uri.parse("package:${context.packageName}")
                                        )
                                    )
                                }
                            }
                        }
                    )
                    CardItemDivider()
                    SettingsNavRow(
                        title = "Digital assistant",
                        subtitle = "Set as digital assistant to open search overlay from anywhere",
                        customTrailing = {
                            Icon(
                                imageVector = Icons.Outlined.Settings,
                                contentDescription = "Assistant settings",
                                tint = TextSecondaryMuted,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        onClick = {
                            runCatching {
                                context.startActivity(Intent(Settings.ACTION_VOICE_INPUT_SETTINGS))
                            }.onFailure {
                                Toast.makeText(context, "Open Default Digital Assistant in System Settings", Toast.LENGTH_SHORT).show()
                            }
                        }
                    )
                }
            }

            item {
                SettingsGroupCard {
                    SettingsNavRow(
                        icon = Icons.Outlined.LightMode,
                        title = "Appearance",
                        subtitle = "Theme, search bar, background",
                        onClick = onNavigateToAppearance
                    )
                    CardItemDivider()
                    SettingsNavRow(
                        icon = Icons.Outlined.Search,
                        title = "Search Results",
                        subtitle = "Apps, Contacts, Web, Files",
                        onClick = onNavigateToSearchResults
                    )
                    CardItemDivider()
                    SettingsNavRow(
                        icon = Icons.Outlined.Public,
                        title = "Search Engine",
                        subtitle = "Search engine, url, quick search",
                        onClick = onNavigateToSearchEngine
                    )
                    CardItemDivider()
                    SettingsNavRow(
                        icon = Icons.Outlined.ToggleOff,
                        title = "Widget Options",
                        subtitle = "Place widget on home screen",
                        onClick = onNavigateToWidgetOptions
                    )
                    CardItemDivider()
                    SettingsNavRow(
                        icon = Icons.Outlined.RocketLaunch,
                        title = "Launch & Integration",
                        subtitle = "Widget, tile, digital assistant",
                        onClick = onNavigateToLaunchIntegration
                    )
                    CardItemDivider()
                    SettingsNavRow(
                        icon = Icons.Outlined.ChatBubbleOutline,
                        title = "Feedback & Development",
                        subtitle = "Rate, share, report a bug",
                        onClick = onNavigateToFeedback
                    )
                }
            }

            item {
                SettingsGroupCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "Nijatva Unisearch",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextPrimaryLight
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "v2.4",
                                fontSize = 13.sp,
                                color = TextSecondaryMuted
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Made by Vasudev Dangaya",
                            fontSize = 13.sp,
                            color = TextSecondaryMuted
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://nijatva.github.io/")))
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = AmoledBlack,
                                    contentColor = TextPrimaryLight
                                ),
                                border = BorderStroke(1.dp, CardDividerDark)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Public,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Website", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            }

                            OutlinedButton(
                                onClick = {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/vasudev-work")))
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = AmoledBlack,
                                    contentColor = TextPrimaryLight
                                ),
                                border = BorderStroke(1.dp, CardDividerDark)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Code,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("GitHub", fontSize = 14.sp, fontWeight = FontWeight.Medium)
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
fun LaunchIntegrationScreen(
    onBack: () -> Unit,
    onNavigateToWidgetOptions: () -> Unit
) {
    val context = LocalContext.current

    Scaffold(
        containerColor = AmoledBlack,
        topBar = {
            SettingsTopBar(title = "Launch & Integration", onBack = onBack)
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
                    icon = Icons.Outlined.ToggleOff,
                    title = "Search Widget",
                    subtitle = "Place widget on home screen",
                    trailingType = TrailingType.DOUBLE_ARROW,
                    onClick = onNavigateToWidgetOptions
                )
                CardItemDivider()
                SettingsNavRow(
                    icon = Icons.Outlined.GridView,
                    title = "Search Tile",
                    subtitle = "Add tile to the notification panel",
                    trailingType = TrailingType.EXTERNAL_ARROW,
                    onClick = {
                        Toast.makeText(
                            context,
                            "Edit Quick Settings panel to drag Nijatva Unisearch tile",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                )
                CardItemDivider()
                SettingsNavRow(
                    icon = Icons.Outlined.AddHome,
                    title = "Search Shortcut",
                    subtitle = "Add shortcut to launch search",
                    trailingType = TrailingType.EXTERNAL_ARROW,
                    onClick = {
                        Toast.makeText(context, "Pinned search shortcut requested", Toast.LENGTH_SHORT).show()
                    }
                )
                CardItemDivider()
                SettingsNavRow(
                    icon = Icons.Outlined.SmartToy,
                    title = "Digital assistant",
                    subtitle = "Set as digital assistant to open search overlay from anywhere",
                    customTrailing = {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = null,
                            tint = TextSecondaryMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    onClick = {
                        runCatching {
                            context.startActivity(Intent(Settings.ACTION_VOICE_INPUT_SETTINGS))
                        }
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WidgetOptionsScreen(
    viewModel: UnisearchViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var showShortcutSheet by remember { mutableStateOf(false) }

    val themeOptions = listOf("System", "Light", "Dark", "Device", "Custom")
    val previewBarBg = when (state.widgetTheme) {
        "Light" -> TextPrimaryLight.copy(alpha = (100f - state.widgetTransparency * 0.5f) / 100f)
        "Dark" -> SwitchUncheckedTrack.copy(alpha = (100f - state.widgetTransparency * 0.4f) / 100f)
        "Custom" -> ElevatedDark.copy(alpha = (100f - state.widgetTransparency * 0.4f) / 100f)
        else -> ElevatedDark.copy(alpha = (100f - state.widgetTransparency * 0.35f) / 100f)
    }
    val previewIconTint = if (state.widgetTheme == "Light") RowHoverDark else TextPrimaryLight

    Scaffold(
        containerColor = AmoledBlack,
        topBar = {
            SettingsTopBar(title = "Widget Options", onBack = onBack)
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        val awm = AppWidgetManager.getInstance(context)
                        val provider = ComponentName(context, UnisearchWidgetProvider::class.java)
                        if (awm.isRequestPinAppWidgetSupported) {
                            awm.requestPinAppWidget(provider, null, null)
                        } else {
                            Toast.makeText(context, "Add Nijatva Unisearch from Launcher Widgets", Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                shape = RoundedCornerShape(16.dp),
                containerColor = Color(0xFF2B2746),
                contentColor = TextPrimaryLight,
                icon = {
                    Icon(Icons.Outlined.AddHome, contentDescription = null, modifier = Modifier.size(20.dp))
                },
                text = {
                    Text("Add Widget", fontWeight = FontWeight.Medium)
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
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(104.dp),
                    shape = RoundedCornerShape(24.dp),
                    color = Color(0xFF1A2029)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .clip(CircleShape)
                                    .background(previewBarBg)
                                    .padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "N",
                                    color = previewIconTint,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                )
                                Spacer(modifier = Modifier.weight(1f))
                                if (state.widgetVoiceEnabled) {
                                    Icon(
                                        imageVector = Icons.Outlined.MicNone,
                                        contentDescription = null,
                                        tint = previewIconTint,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                if (state.widgetLensEnabled) {
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Icon(
                                        imageVector = Icons.Outlined.CameraAlt,
                                        contentDescription = null,
                                        tint = previewIconTint,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                if (state.widgetGeminiEnabled) {
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Icon(
                                        imageVector = Icons.Outlined.AutoAwesome,
                                        contentDescription = null,
                                        tint = previewIconTint,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            if (state.widgetNewDesign) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .size(50.dp)
                                        .clip(CircleShape)
                                        .background(previewBarBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.MusicNote,
                                        contentDescription = null,
                                        tint = previewIconTint,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item { SettingsSectionHeader("Theme") }

            item {
                SettingsGroupCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 18.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        themeOptions.forEach { option ->
                            val isSelected = state.widgetTheme == option
                            val tileBg = when (option) {
                                "Light" -> Color.White
                                "Dark" -> CardSlateDark
                                "Custom" -> Color.White
                                else -> SliderInactiveTrack
                            }
                            val tileFg = when (option) {
                                "Light" -> Color(0xFF1A73E8)
                                "Custom" -> SwitchUncheckedBorder
                                else -> TextPrimaryLight
                            }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.clickable {
                                    viewModel.setPreference(UnisearchPreferencesRepository.Keys.WIDGET_THEME, option)
                                }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(tileBg)
                                        .then(
                                            if (isSelected) {
                                                Modifier.border(2.dp, TextPrimaryLight, RoundedCornerShape(16.dp))
                                            } else {
                                                Modifier.border(1.dp, ElevatedDark, RoundedCornerShape(16.dp))
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (option == "Device") "✓" else "N",
                                        color = tileFg,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 19.sp
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = option,
                                    fontSize = 12.sp,
                                    color = if (isSelected) TextPrimaryLight else TextSecondaryMuted
                                )
                            }
                        }
                    }

                    CardItemDivider()

                    SettingsSliderRow(
                        title = "Transparency",
                        value = state.widgetTransparency,
                        valueRange = 0f..100f,
                        onValueChange = {
                            viewModel.setPreference(UnisearchPreferencesRepository.Keys.WIDGET_TRANSPARENCY, it)
                        }
                    )

                    CardItemDivider()

                    SettingsSwitchRow(
                        icon = Icons.Outlined.ToggleOff,
                        title = "New Design",
                        subtitle = "Android 16 search bar design",
                        checked = state.widgetNewDesign,
                        onCheckedChange = {
                            viewModel.setPreference(UnisearchPreferencesRepository.Keys.WIDGET_NEW_DESIGN, it)
                        }
                    )
                }
            }

            item { SettingsSectionHeader("Shortcuts") }

            item {
                SettingsGroupCard {
                    SettingsSwitchRow(
                        icon = Icons.Outlined.MicNone,
                        title = "Voice Search",
                        subtitle = "Show Voice icon in search bar",
                        checked = state.widgetVoiceEnabled,
                        onCheckedChange = {
                            viewModel.setPreference(UnisearchPreferencesRepository.Keys.WIDGET_VOICE, it)
                        }
                    )
                    CardItemDivider()
                    SettingsSwitchRow(
                        icon = Icons.Outlined.CameraAlt,
                        title = "Visual Lens",
                        subtitle = "Show Lens icon in search bar",
                        checked = state.widgetLensEnabled,
                        onCheckedChange = {
                            viewModel.setPreference(UnisearchPreferencesRepository.Keys.WIDGET_LENS, it)
                        }
                    )
                    CardItemDivider()
                    SettingsSwitchRow(
                        icon = Icons.Outlined.AutoAwesome,
                        title = "AI Assistant",
                        subtitle = "Show AI icon in search bar",
                        checked = state.widgetGeminiEnabled,
                        onCheckedChange = {
                            viewModel.setPreference(UnisearchPreferencesRepository.Keys.WIDGET_GEMINI, it)
                        }
                    )
                    CardItemDivider()
                    SettingsNavRow(
                        icon = Icons.Outlined.MusicNote,
                        title = "Shortcut (New Design)",
                        subtitle = state.widgetNewDesignShortcut,
                        trailingType = TrailingType.EXPAND_UP,
                        onClick = { showShortcutSheet = true }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(84.dp)) }
        }
    }

    if (showShortcutSheet) {
        ModalBottomSheet(
            onDismissRequest = { showShortcutSheet = false },
            containerColor = SheetContainerDark
        ) {
            Column(modifier = Modifier.padding(bottom = 28.dp)) {
                Text(
                    text = "Widget Right Pill Shortcut",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimaryLight,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                )
                listOf("Music Search", "QR Scanner", "Calculator", "Translate", "None").forEach { item ->
                    SettingsNavRow(
                        title = item,
                        trailingType = TrailingType.NONE,
                        onClick = {
                            viewModel.setPreference(UnisearchPreferencesRepository.Keys.WIDGET_SHORTCUT, item)
                            showShortcutSheet = false
                        }
                    )
                }
            }
        }
    }
}
