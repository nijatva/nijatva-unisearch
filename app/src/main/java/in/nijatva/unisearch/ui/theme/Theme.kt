package `in`.nijatva.unisearch.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import java.time.LocalDate

/**
 * The palette, resolved from the Theme and Seasonal theme settings.
 *
 * Every colour below is a getter over [Palette], so a screen that reads `TextPrimaryLight`
 * re-reads it on every composition. When the user changes the theme the state changes, the
 * getters return different colours, and Compose redraws — no restart.
 */
object Palette {

    var themeMode: String by mutableStateOf("System Default")
        private set
    var seasonal: String by mutableStateOf("Auto (Based on Dates)")
        private set
    var systemDark: Boolean by mutableStateOf(true)
        private set

    /** True when the resolved look is a dark one. */
    val isDark: Boolean
        get() = when (themeMode) {
            "Light" -> false
            "Dark", "AMOLED" -> true
            else -> systemDark
        }

    val isAmoled: Boolean
        get() = themeMode == "AMOLED" || (themeMode == "System Default" && systemDark)

    fun apply(mode: String, seasonalTheme: String, darkSystem: Boolean) {
        themeMode = mode
        seasonal = seasonalTheme
        systemDark = darkSystem
    }

    /** The season in force: the chosen one, or the date's when set to Auto. */
    val season: String
        get() = when {
            seasonal.startsWith("Christmas") -> "Christmas"
            seasonal.startsWith("New Year") -> "New Year"
            seasonal.startsWith("None") -> "None"
            else -> {
                val today = LocalDate.now()
                when {
                    today.monthValue == 12 && today.dayOfMonth >= 20 -> "Christmas"
                    today.monthValue == 1 && today.dayOfMonth <= 5 -> "New Year"
                    else -> "None"
                }
            }
        }

    val accent: Color
        get() = when (season) {
            "Christmas" -> Color(0xFFE53935)
            "New Year" -> Color(0xFFFFD54F)
            else -> Color(0xFFB7A6F6)
        }

    val accentTrack: Color
        get() = when (season) {
            "Christmas" -> Color(0xFF7F1D1D)
            "New Year" -> Color(0xFF6B4E00)
            else -> Color(0xFF5C6BC0)
        }

    val background: Color
        get() = when {
            !isDark -> Color(0xFFFFFFFF)
            isAmoled -> Color(0xFF000000)
            else -> Color(0xFF101014)
        }

    val card: Color get() = if (isDark) Color(0xFF14151F) else Color(0xFFF3F4F8)
    val elevated: Color get() = if (isDark) Color(0xFF202336) else Color(0xFFE6E8F0)
    val divider: Color get() = if (isDark) Color(0xFF232638) else Color(0xFFDDE0E8)
    val onSurface: Color get() = if (isDark) Color(0xFFE8EAED) else Color(0xFF12131A)
    val onSurfaceVariant: Color get() = if (isDark) Color(0xFF9AA0A6) else Color(0xFF5B5F6B)
}

// The names every screen already uses, now resolved from the palette.
val AmoledBlack: Color get() = Palette.background
val CardSlateDark: Color get() = Palette.card
val CardDividerDark: Color get() = Palette.divider
val SheetContainerDark: Color get() = Palette.card
val ElevatedDark: Color get() = Palette.elevated
val RowHoverDark: Color get() = if (Palette.isDark) Color(0xFF1A1C29) else Color(0xFFEDEFF5)
val TextPrimaryLight: Color get() = Palette.onSurface
val TextSecondaryMuted: Color get() = Palette.onSurfaceVariant
val SectionHeaderColor: Color get() = Palette.onSurfaceVariant
val IconTintLavender: Color get() = Palette.accent
val AccentBlueTrack: Color get() = Palette.accentTrack
val AccentBlueThumb: Color get() = if (Palette.isDark) Color(0xFFE8EAED) else Color(0xFF1B1E2E)
val SwitchUncheckedTrack: Color get() = if (Palette.isDark) Color(0xFF0B0C12) else Color(0xFFD5D8E2)
val SwitchUncheckedBorder: Color get() = if (Palette.isDark) Color(0xFF6E738B) else Color(0xFF9BA0B0)
val SliderActiveTrack: Color get() = Palette.accent
val SliderInactiveTrack: Color get() = if (Palette.isDark) Color(0xFF0B0C12) else Color(0xFFD5D8E2)
val DragHandleColor: Color get() = if (Palette.isDark) Color(0xFF6E738B) else Color(0xFF9BA0B0)

@Composable
private fun scheme() = if (Palette.isDark) {
    darkColorScheme(
        primary = Palette.accent,
        onPrimary = Color(0xFF14151F),
        primaryContainer = Palette.accentTrack,
        onPrimaryContainer = Color(0xFFE8EAED),
        secondary = Palette.accentTrack,
        background = Palette.background,
        onBackground = Palette.onSurface,
        surface = Palette.background,
        onSurface = Palette.onSurface,
        surfaceVariant = Palette.card,
        onSurfaceVariant = Palette.onSurfaceVariant,
        surfaceContainer = Palette.card,
        surfaceContainerHigh = Palette.card,
        outline = SwitchUncheckedBorder,
        outlineVariant = Palette.divider,
    )
} else {
    lightColorScheme(
        primary = Palette.accent,
        onPrimary = Color.White,
        primaryContainer = Palette.accent,
        onPrimaryContainer = Color(0xFF14151F),
        secondary = Palette.accentTrack,
        background = Palette.background,
        onBackground = Palette.onSurface,
        surface = Palette.background,
        onSurface = Palette.onSurface,
        surfaceVariant = Palette.card,
        onSurfaceVariant = Palette.onSurfaceVariant,
        surfaceContainer = Palette.card,
        surfaceContainerHigh = Palette.card,
        outline = SwitchUncheckedBorder,
        outlineVariant = Palette.divider,
    )
}

/**
 * Applies the user's Theme and Seasonal theme.
 *
 * The two settings are read here, once, and pushed into [Palette]; every screen then picks
 * the colours up through the getters above.
 */
@Composable
fun NijatvaUnisearchTheme(
    themeMode: String = "System Default",
    seasonalTheme: String = "Auto (Based on Dates)",
    content: @Composable () -> Unit,
) {
    val systemDark = isSystemInDarkTheme()

    LaunchedEffect(themeMode, seasonalTheme, systemDark) {
        Palette.apply(themeMode, seasonalTheme, systemDark)
    }

    MaterialTheme(
        colorScheme = scheme(),
        typography = UnisearchTypography,
        content = content,
    )
}
