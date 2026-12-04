package `in`.nijatva.unisearch.activities.settings

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.ScrollView
import `in`.nijatva.unisearch.R
import `in`.nijatva.unisearch.views.SettingsView

/** The four ways in: widget, tile, shortcut, assistant. */
class LaunchIntegrationActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(build())
    }

    private fun build(): ScrollView {
        val view = SettingsView(this)

        view.card {
            view.navRow(
                this, getString(R.string.launch_widget), getString(R.string.launch_widget_note),
                icon = R.drawable.ic_widget,
            ) { startActivity(Intent(android.appwidget.AppWidgetManager.ACTION_APPWIDGET_PICK).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
            view.divider(this)
            view.navRow(
                this, getString(R.string.launch_tile), getString(R.string.launch_tile_note),
                icon = R.drawable.ic_overlay, chevron = "\u2197",
            ) { openTileSettings() }
            view.divider(this)
            view.navRow(
                this, getString(R.string.launch_shortcut), getString(R.string.launch_shortcut_note),
                icon = R.drawable.ic_iconpack, chevron = "\u2197",
            ) { pinShortcut() }
            view.divider(this)
            view.navRow(
                this, getString(R.string.launch_assistant), getString(R.string.launch_assistant_note),
                icon = R.drawable.ic_assistant, chevron = "\u2699",
            ) { startActivity(Intent(android.provider.Settings.ACTION_VOICE_INPUT_SETTINGS)) }
        }

        return ScrollView(this).apply {
            setBackgroundColor(Color.BLACK)
            addView(view)
        }
    }

    /** Android 13 lets an app ask the system to add its own tile; older versions open settings. */
    private fun openTileSettings() {
        val direct = Intent("android.settings.QUICK_SETTINGS").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { startActivity(direct) }.onFailure {
            runCatching {
                startActivity(
                    Intent(android.provider.Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                )
            }
        }
    }

    private fun pinShortcut() {
        val manager = getSystemService(android.content.pm.ShortcutManager::class.java) ?: return
        val shortcut = android.content.pm.ShortcutInfo.Builder(this, "search")
            .setShortLabel(getString(R.string.app_name))
            .setLongLabel(getString(R.string.launch_shortcut_note))
            .setIcon(
                android.graphics.drawable.Icon.createWithResource(this, R.mipmap.ic_launcher),
            )
            .setIntent(
                Intent(this, `in`.nijatva.unisearch.activities.HomeActivity::class.java)
                    .setAction(Intent.ACTION_MAIN),
            )
            .build()
        runCatching { manager.requestPinShortcut(shortcut, null) }
    }
}
