package `in`.nijatva.unisearch.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import `in`.nijatva.unisearch.ui.components.CardItemDivider
import `in`.nijatva.unisearch.ui.components.SettingsGroupCard
import `in`.nijatva.unisearch.ui.components.SettingsNavRow
import `in`.nijatva.unisearch.ui.components.SettingsTopBar
import `in`.nijatva.unisearch.ui.theme.AmoledBlack
import `in`.nijatva.unisearch.ui.theme.TextSecondaryMuted

private const val SUPPORT_EMAIL = "Nijatva.dev@zohomail.in"
private const val REPO_URL = "https://github.com/nijatva/nijatva-unisearch"
private const val WEBSITE_URL = "https://nijatva.github.io/"
private const val PLAY_STORE_URL =
    "https://play.google.com/store/apps/details?id=in.nijatva.unisearch"

/**
 * Feedback & Development: the screen behind the settings row of that name.
 *
 * Every action is an external intent, so each one is wrapped in runCatching — a device with
 * no mail app or no browser must get a toast, not a crash.
 */
@Composable
fun FeedbackScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val versionLabel = remember(context) { appVersionLabel(context) }

    fun openUrl(url: String) {
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
            .onFailure { Toast.makeText(context, "Could not open the link", Toast.LENGTH_SHORT).show() }
    }

    fun rateApp() {
        // Play Store first, the browser page if the store is not installed.
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=${context.packageName}")))
        }.onFailure { openUrl(PLAY_STORE_URL) }
    }

    fun shareApp() {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_TEXT,
                "Nijatva Unisearch — offline universal search for Android.\n$REPO_URL"
            )
        }
        runCatching {
            context.startActivity(Intent.createChooser(send, "Share Nijatva Unisearch"))
        }
    }

    fun sendFeedback() {
        val mail = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$SUPPORT_EMAIL")).apply {
            putExtra(Intent.EXTRA_SUBJECT, "Nijatva Unisearch $versionLabel — feedback")
        }
        runCatching { context.startActivity(mail) }
            .onFailure {
                Toast.makeText(context, "No email app found. Write to $SUPPORT_EMAIL", Toast.LENGTH_LONG).show()
            }
    }

    Scaffold(
        containerColor = AmoledBlack,
        topBar = { SettingsTopBar(title = "Feedback & Development", onBack = onBack) }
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
                    SettingsNavRow(
                        icon = Icons.Outlined.StarOutline,
                        title = "Rate on Play Store",
                        subtitle = "A rating helps other people find it",
                        onClick = { rateApp() }
                    )
                    CardItemDivider()
                    SettingsNavRow(
                        icon = Icons.Outlined.BugReport,
                        title = "Report a bug",
                        subtitle = SUPPORT_EMAIL,
                        onClick = { sendFeedback() }
                    )
                    CardItemDivider()
                    SettingsNavRow(
                        icon = Icons.Outlined.Share,
                        title = "Share the app",
                        subtitle = "Send the link to a friend",
                        onClick = { shareApp() }
                    )
                }
            }

            item {
                SettingsGroupCard {
                    SettingsNavRow(
                        icon = Icons.Outlined.Code,
                        title = "Source code",
                        subtitle = "github.com/nijatva/nijatva-unisearch",
                        onClick = { openUrl(REPO_URL) }
                    )
                    CardItemDivider()
                    SettingsNavRow(
                        icon = Icons.Outlined.Public,
                        title = "Website",
                        subtitle = "nijatva.github.io",
                        onClick = { openUrl(WEBSITE_URL) }
                    )
                    CardItemDivider()
                    SettingsNavRow(
                        icon = Icons.Outlined.FavoriteBorder,
                        title = "Donate",
                        subtitle = "Support development",
                        onClick = { openUrl(WEBSITE_URL) }
                    )
                }
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Nijatva Unisearch $versionLabel",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondaryMuted
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Free software under the GNU GPL v3. No ads, no trackers.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondaryMuted
                    )
                }
            }
        }
    }
}

/** The installed version, read from the package manager so it can never drift from the build. */
private fun appVersionLabel(context: Context): String = runCatching {
    val info = context.packageManager.getPackageInfo(context.packageName, 0)
    "v${info.versionName}"
}.getOrDefault("")
