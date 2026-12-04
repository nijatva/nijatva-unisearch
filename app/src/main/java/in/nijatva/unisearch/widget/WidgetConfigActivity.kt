package `in`.nijatva.unisearch.widget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.SystemBarStyle
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import `in`.nijatva.unisearch.data.UnisearchPreferencesRepository
import `in`.nijatva.unisearch.ui.theme.CardSlateDark
import `in`.nijatva.unisearch.ui.theme.CardDividerDark
import `in`.nijatva.unisearch.ui.theme.IconTintLavender
import `in`.nijatva.unisearch.ui.theme.NijatvaUnisearchTheme
import `in`.nijatva.unisearch.ui.theme.TextPrimaryLight
import `in`.nijatva.unisearch.ui.theme.TextSecondaryMuted
import `in`.nijatva.unisearch.viewmodel.UnisearchViewModel

/**
 * The screen Android shows while a widget is being added.
 *
 * It exists so the widget can be shaped before it lands on the home screen, and it writes
 * straight to the same preferences the app's own Widget Options page reads — one set of
 * settings, two doors into it.
 */
class WidgetConfigActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)

        val widgetId = intent?.extras?.getInt(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID,
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        setContent {
            val viewModel: UnisearchViewModel = viewModel()
            val state by viewModel.uiState.collectAsState()

            NijatvaUnisearchTheme(
                themeMode = state.appThemeMode,
                seasonalTheme = state.seasonalTheme,
            ) {
                var page by remember { mutableIntStateOf(0) }

                Scaffold(containerColor = Color(0xFF0B0C12)) { padding ->
                    Column(modifier = Modifier.fillMaxSize().padding(padding)) {
                        when (page) {
                            0 -> CustomisePage(
                                theme = state.widgetTheme,
                                transparency = state.widgetTransparency,
                                shortcut = state.widgetNewDesignShortcut,
                                onTheme = {
                                    viewModel.setPreference(
                                        UnisearchPreferencesRepository.Keys.WIDGET_THEME, it
                                    )
                                },
                                onTransparency = {
                                    viewModel.setPreference(
                                        UnisearchPreferencesRepository.Keys.WIDGET_TRANSPARENCY, it
                                    )
                                },
                                onReset = {
                                    viewModel.setPreference(
                                        UnisearchPreferencesRepository.Keys.WIDGET_THEME, "System"
                                    )
                                    viewModel.setPreference(
                                        UnisearchPreferencesRepository.Keys.WIDGET_TRANSPARENCY, 45f
                                    )
                                },
                                onBack = { finish() },
                                onChangeShortcut = { page = 1 },
                                onAdd = {
                                    UnisearchWidgetProvider.push(this@WidgetConfigActivity, widgetId)
                                    setResult(
                                        Activity.RESULT_OK,
                                        Intent().putExtra(
                                            AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId
                                        ),
                                    )
                                    finish()
                                },
                            )
                            else -> ShortcutPage(
                                selected = state.widgetNewDesignShortcut,
                                onPick = {
                                    viewModel.setPreference(
                                        UnisearchPreferencesRepository.Keys.WIDGET_SHORTCUT, it
                                    )
                                    page = 0
                                },
                                onBack = { page = 0 },
                            )
                        }
                    }
                }
            }
        }
    }
}

private val THEMES = listOf("System", "Light", "Dark", "Device", "Custom")

private val SHORTCUTS = listOf(
    "None", "AI Mode", "Live", "Translate (text)", "Song search", "Weather",
    "Translate (camera)", "Sports", "Dictionary", "Homework", "Finance", "Saved", "News",
)

@Composable
private fun CustomisePage(
    theme: String,
    transparency: Float,
    shortcut: String,
    onTheme: (String) -> Unit,
    onTransparency: (Float) -> Unit,
    onReset: () -> Unit,
    onBack: () -> Unit,
    onChangeShortcut: () -> Unit,
    onAdd: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        // top bar
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = TextPrimaryLight,
                )
            }
            Text(
                text = "Customise",
                color = TextPrimaryLight,
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = "Reset",
                color = TextPrimaryLight,
                fontSize = 15.sp,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onReset)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            )
        }

        // preview
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Text(
                text = "Preview",
                color = TextPrimaryLight,
                fontSize = 13.sp,
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF2A2E3C))
                    .padding(horizontal = 18.dp, vertical = 6.dp),
            )
        }
        Spacer(modifier = Modifier.height(18.dp))
        WidgetPreviewBar(theme = theme, transparency = transparency, shortcut = shortcut)
        Spacer(modifier = Modifier.height(20.dp))

        // theme card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(CardSlateDark)
                .padding(vertical = 16.dp),
        ) {
            Text(
                text = "Theme",
                color = TextPrimaryLight,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.fillMaxWidth(),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                THEMES.forEach { option ->
                    ThemeBadge(
                        name = option,
                        selected = theme == option,
                        onClick = { onTheme(option) },
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(CardDividerDark))
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Transparency",
                color = TextPrimaryLight,
                fontSize = 14.sp,
                modifier = Modifier.padding(horizontal = 18.dp),
            )
            Slider(
                value = transparency,
                onValueChange = onTransparency,
                valueRange = 0f..100f,
                colors = SliderDefaults.colors(
                    thumbColor = IconTintLavender,
                    activeTrackColor = IconTintLavender,
                    inactiveTrackColor = Color(0xFF0B0C12),
                ),
                modifier = Modifier.padding(horizontal = 12.dp),
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onChangeShortcut)
                .padding(horizontal = 22.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Change shortcut", color = TextPrimaryLight, fontSize = 17.sp)
                Text(shortcut, color = TextSecondaryMuted, fontSize = 13.sp)
            }
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, TextSecondaryMuted, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = null,
                    tint = TextPrimaryLight,
                    modifier = Modifier.size(22.dp),
                )
            }
        }

        Text(
            text = "Send feedback",
            color = TextPrimaryLight,
            fontSize = 17.sp,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { }
                .padding(horizontal = 22.dp, vertical = 18.dp),
        )

        Spacer(modifier = Modifier.weight(1f))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 18.dp)
                .height(52.dp)
                .clip(RoundedCornerShape(26.dp))
                .background(IconTintLavender)
                .clickable(onClick = onAdd),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "Add widget",
                color = Color(0xFF0B0C12),
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun ThemeBadge(name: String, selected: Boolean, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    when (name) {
                        "Light" -> SolidColor(Color.White)
                        "Custom" -> Brush.linearGradient(
                            listOf(Color(0xFF7C4DFF), Color(0xFFE91E63), Color(0xFFFF9800))
                        )
                        else -> SolidColor(Color(0xFF171A22))
                    }
                )
                .then(
                    if (selected) {
                        Modifier.border(2.dp, IconTintLavender, RoundedCornerShape(16.dp))
                    } else {
                        Modifier
                    }
                )
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Outlined.Check,
                    contentDescription = null,
                    tint = IconTintLavender,
                    modifier = Modifier.size(22.dp),
                )
            } else {
                Text(
                    text = "N",
                    color = if (name == "Light") Color(0xFF1A73E8) else TextPrimaryLight,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = name, color = TextSecondaryMuted, fontSize = 11.sp)
    }
}

@Composable
private fun WidgetPreviewBar(theme: String, transparency: Float, shortcut: String) {
    val base = when (theme) {
        "Light" -> Color.White
        "Device" -> Color(0xFF2A2E3C)
        else -> Color(0xFF1C1F29)
    }
    val alpha = (100f - transparency) / 100f

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(58.dp)
            .clip(RoundedCornerShape(29.dp))
            .background(base.copy(alpha = alpha.coerceIn(0.15f, 1f)))
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(if (theme == "Light") Color.White else Color(0xFF171A22)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "N",
                color = if (theme == "Light") Color(0xFF1A73E8) else TextPrimaryLight,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(modifier = Modifier.weight(1f))
        Icon(
            imageVector = Icons.Outlined.Mic,
            contentDescription = null,
            tint = TextPrimaryLight,
            modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(14.dp))
        Icon(
            imageVector = Icons.Outlined.CameraAlt,
            contentDescription = null,
            tint = TextPrimaryLight,
            modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(14.dp))
        Icon(
            imageVector = Icons.Outlined.MusicNote,
            contentDescription = null,
            tint = TextPrimaryLight,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun ShortcutPage(selected: String, onPick: (String) -> Unit, onBack: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = TextPrimaryLight,
                )
            }
            Text(
                text = "Change shortcut",
                color = TextPrimaryLight,
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium,
            )
        }

        Text(
            text = "Shortcuts",
            color = TextPrimaryLight,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(SHORTCUTS) { name ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(62.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(CardSlateDark)
                            .then(
                                if (selected == name) {
                                    Modifier.border(2.dp, IconTintLavender, RoundedCornerShape(18.dp))
                                } else {
                                    Modifier.border(1.dp, CardDividerDark, RoundedCornerShape(18.dp))
                                }
                            )
                            .clickable { onPick(name) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = name.take(2),
                            color = TextPrimaryLight,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = name,
                        color = TextSecondaryMuted,
                        fontSize = 11.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    )
                }
            }
        }
    }
}
