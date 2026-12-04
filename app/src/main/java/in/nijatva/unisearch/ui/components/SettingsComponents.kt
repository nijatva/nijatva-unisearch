package `in`.nijatva.unisearch.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.KeyboardDoubleArrowRight
import androidx.compose.material.icons.rounded.KeyboardDoubleArrowUp
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.foundation.Image
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import `in`.nijatva.unisearch.data.SearchEngineOption
import `in`.nijatva.unisearch.helper.AppIconLoader
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import `in`.nijatva.unisearch.ui.theme.AccentBlueThumb
import `in`.nijatva.unisearch.ui.theme.AccentBlueTrack
import `in`.nijatva.unisearch.ui.theme.AmoledBlack
import `in`.nijatva.unisearch.ui.theme.CardDividerDark
import `in`.nijatva.unisearch.ui.theme.CardSlateDark
import `in`.nijatva.unisearch.ui.theme.IconTintLavender
import `in`.nijatva.unisearch.ui.theme.SectionHeaderColor
import `in`.nijatva.unisearch.ui.theme.SliderActiveTrack
import `in`.nijatva.unisearch.ui.theme.SliderInactiveTrack
import `in`.nijatva.unisearch.ui.theme.SwitchUncheckedBorder
import `in`.nijatva.unisearch.ui.theme.SwitchUncheckedTrack
import `in`.nijatva.unisearch.ui.theme.TextPrimaryLight
import `in`.nijatva.unisearch.ui.theme.TextSecondaryMuted
import `in`.nijatva.unisearch.ui.theme.ElevatedDark

enum class TrailingType {
    DOUBLE_ARROW,
    EXPAND_UP,
    EXTERNAL_ARROW,
    NONE
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsTopBar(
    title: String,
    onBack: () -> Unit,
    trailingAction: (@Composable () -> Unit)? = null
) {
    TopAppBar(
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = TextPrimaryLight
                )
            }
        },
        actions = {
            trailingAction?.invoke()
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = AmoledBlack,
            titleContentColor = TextPrimaryLight,
            navigationIconContentColor = TextPrimaryLight
        )
    )
}

@Composable
fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = SectionHeaderColor,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 6.dp, end = 6.dp, top = 16.dp, bottom = 8.dp)
    )
}

@Composable
fun SettingsGroupCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = CardSlateDark,
        border = BorderStroke(0.5.dp, ElevatedDark)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            content = content
        )
    }
}

@Composable
fun CardItemDivider() {
    HorizontalDivider(
        thickness = 1.dp,
        color = CardDividerDark
    )
}

@Composable
fun SettingsSwitchRow(
    icon: ImageVector? = null,
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = IconTintLavender,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(18.dp))
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimaryLight
            )
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondaryMuted
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = AccentBlueThumb,
                checkedTrackColor = AccentBlueTrack,
                checkedBorderColor = Color.Transparent,
                uncheckedThumbColor = TextSecondaryMuted,
                uncheckedTrackColor = SwitchUncheckedTrack,
                uncheckedBorderColor = SwitchUncheckedBorder
            )
        )
    }
}

@Composable
fun SettingsNavRow(
    icon: ImageVector? = null,
    leadingBadge: (@Composable () -> Unit)? = null,
    title: String,
    subtitle: String? = null,
    trailingType: TrailingType = TrailingType.DOUBLE_ARROW,
    customTrailing: (@Composable () -> Unit)? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        when {
            leadingBadge != null -> {
                leadingBadge()
                Spacer(modifier = Modifier.width(18.dp))
            }
            icon != null -> {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = IconTintLavender,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(18.dp))
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimaryLight
            )
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondaryMuted
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        if (customTrailing != null) {
            customTrailing()
        } else {
            when (trailingType) {
                TrailingType.DOUBLE_ARROW -> Icon(
                    imageVector = Icons.Rounded.KeyboardDoubleArrowRight,
                    contentDescription = null,
                    tint = TextSecondaryMuted,
                    modifier = Modifier.size(20.dp)
                )
                TrailingType.EXPAND_UP -> Icon(
                    imageVector = Icons.Rounded.KeyboardDoubleArrowUp,
                    contentDescription = null,
                    tint = TextSecondaryMuted,
                    modifier = Modifier.size(18.dp)
                )
                TrailingType.EXTERNAL_ARROW -> Icon(
                    imageVector = Icons.Rounded.NorthEast,
                    contentDescription = null,
                    tint = TextSecondaryMuted,
                    modifier = Modifier.size(18.dp)
                )
                TrailingType.NONE -> Unit
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSliderRow(
    title: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    displayValue: String? = null,
    onValueChange: (Float) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (displayValue != null) {
            Text(
                text = displayValue,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimaryLight,
                modifier = Modifier.width(42.dp)
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimaryLight
            )
            Spacer(modifier = Modifier.height(6.dp))
            Slider(
                value = value,
                onValueChange = onValueChange,
                valueRange = valueRange,
                thumb = {
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(26.dp)
                            .clip(CircleShape)
                            .background(AccentBlueThumb)
                    )
                },
                track = { sliderState ->
                    SliderDefaults.Track(
                        sliderState = sliderState,
                        modifier = Modifier.height(12.dp),
                        colors = SliderDefaults.colors(
                            activeTrackColor = SliderActiveTrack,
                            inactiveTrackColor = SliderInactiveTrack
                        ),
                        thumbTrackGapSize = 4.dp
                    )
                }
            )
        }
    }
}

@Composable
fun EngineMonogramBadge(
    letter: String,
    bgColor: Color,
    fgColor: Color = Color.White,
    sizeDp: Int = 34
) {
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = letter,
            color = fgColor,
            fontWeight = FontWeight.Bold,
            fontSize = (sizeDp * 0.45f).sp
        )
    }
}

/**
 * An engine's badge: its real app icon when the app is installed, otherwise the monogram.
 *
 * The reference app shows Google, YouTube and Maps as themselves; a letter is only a
 * fallback for engines that have no app on the device.
 */
@Composable

/** A row's leading badge: the app's real icon when it is installed, otherwise a monogram. */
@Composable
fun AppBadge(
    packageName: String?,
    fallbackLetter: String,
    fallbackColor: Color,
    sizeDp: Int = 34,
) {
    val context = LocalContext.current
    val icon = remember(packageName) {
        packageName?.takeIf { it.isNotBlank() }?.let {
            runCatching { AppIconLoader.load(context, it) }.getOrNull()
        }
    }
    if (icon != null) {
        Image(
            bitmap = icon,
            contentDescription = null,
            modifier = Modifier.size(sizeDp.dp)
        )
    } else {
        EngineMonogramBadge(
            letter = fallbackLetter,
            bgColor = fallbackColor,
            sizeDp = sizeDp
        )
    }
}

fun EngineIcon(
    engine: SearchEngineOption,
    sizeDp: Int = 34,
) {
    val context = LocalContext.current
    val icon = remember(engine.packageName, engine.id) {
        engine.packageName?.let { pkg ->
            runCatching { AppIconLoader.load(context, pkg) }.getOrNull()
        }
    }
    if (icon != null) {
        Image(
            bitmap = icon,
            contentDescription = engine.name,
            modifier = Modifier.size(sizeDp.dp)
        )
    } else {
        EngineMonogramBadge(
            letter = engine.badgeText,
            bgColor = Color(engine.badgeBgHex),
            fgColor = Color(engine.badgeFgHex),
            sizeDp = sizeDp
        )
    }
}

