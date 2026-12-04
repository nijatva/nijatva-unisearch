package `in`.nijatva.unisearch.activities

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import `in`.nijatva.unisearch.R
import `in`.nijatva.unisearch.activities.settings.AppearanceActivity
import `in`.nijatva.unisearch.activities.settings.LaunchIntegrationActivity
import `in`.nijatva.unisearch.activities.settings.SearchSourcesActivity
import `in`.nijatva.unisearch.activities.settings.search.ManageSearchActivity
import `in`.nijatva.unisearch.utils.LaunchUtils
import `in`.nijatva.unisearch.views.SettingsView

/**
 * The settings root: three cards.
 *
 * The first is what needs a permission, the second is the pages, the third is the app's own
 * name and version — which belongs here because this is the screen people open to find out
 * what they installed.
 */
class SettingsActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(build())
    }

    private fun build(): View {
        val view = SettingsView(this)

        view.card {
            view.switchRow(
                this,
                getString(R.string.settings_overlay),
                getString(R.string.settings_overlay_note2),
                android.provider.Settings.canDrawOverlays(this@SettingsActivity),
            ) { on -> toggleOverlay(on) }
            view.divider(this)
            view.navRow(
                this,
                getString(R.string.settings_assistant),
                getString(R.string.settings_assistant_note),
                icon = R.drawable.ic_assistant,
                chevron = "\u2699",
            ) {
                startActivity(Intent(android.provider.Settings.ACTION_VOICE_INPUT_SETTINGS))
            }
        }

        view.card {
            view.navRow(
                this, getString(R.string.settings_appearance), getString(R.string.settings_appearance_note),
                icon = R.drawable.ic_appearance,
            ) { startActivity(Intent(this@SettingsActivity, AppearanceActivity::class.java)) }
            view.divider(this)
            view.navRow(
                this, getString(R.string.settings_results), getString(R.string.settings_results_note2),
                icon = R.drawable.ic_results,
            ) { startActivity(Intent(this@SettingsActivity, SearchSourcesActivity::class.java)) }
            view.divider(this)
            view.navRow(
                this, getString(R.string.settings_engine), getString(R.string.settings_engine_note2),
                icon = R.drawable.ic_engine,
            ) { startActivity(Intent(this@SettingsActivity, ManageSearchActivity::class.java)) }
            view.divider(this)
            view.navRow(
                this, getString(R.string.settings_launch), getString(R.string.settings_launch_note),
                icon = R.drawable.ic_launch,
            ) { startActivity(Intent(this@SettingsActivity, LaunchIntegrationActivity::class.java)) }
        }

        view.card {
            val inner = LinearLayout(this@SettingsActivity).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(18), dp(16), dp(18), dp(16))
            }
            inner.addView(TextView(this@SettingsActivity).apply {
                text = getString(R.string.app_name) + "  v" + versionName()
                setTextColor(Color.parseColor("#F2F2F7"))
                textSize = 18f
            })
            inner.addView(TextView(this@SettingsActivity).apply {
                text = getString(R.string.made_by)
                setTextColor(Color.parseColor("#8E90A6"))
                textSize = 13f
                setPadding(0, dp(4), 0, dp(14))
            })
            val buttons = LinearLayout(this@SettingsActivity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            buttons.addView(pill(getString(R.string.donate)) {
                LaunchUtils.openUrl(this@SettingsActivity, "https://github.com/sponsors")
            })
            buttons.addView(View(this@SettingsActivity), LinearLayout.LayoutParams(dp(12), 1))
            buttons.addView(pill(getString(R.string.review)) {
                LaunchUtils.openUrl(this@SettingsActivity, "https://github.com/nijatva/nijatva-unisearch")
            })
            inner.addView(buttons)
            addView(inner)
        }

        return ScrollView(this).apply {
            setBackgroundColor(Color.BLACK)
            addView(view)
        }
    }

    private fun toggleOverlay(on: Boolean) {
        if (on && !android.provider.Settings.canDrawOverlays(this)) {
            startActivity(
                Intent(
                    android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    android.net.Uri.parse("package:$packageName"),
                ),
            )
        }
    }

    private fun pill(label: String, onClick: () -> Unit): TextView = TextView(this).apply {
        text = label
        setTextColor(Color.WHITE)
        textSize = 14f
        setPadding(dp(22), dp(12), dp(22), dp(12))
        background = android.graphics.drawable.GradientDrawable().apply {
            cornerRadius = dp(16).toFloat()
            setColor(Color.parseColor("#090A10"))
            setStroke(dp(1), Color.parseColor("#26293A"))
        }
        setOnClickListener { onClick() }
    }

    private fun versionName(): String = runCatching {
        packageManager.getPackageInfo(packageName, 0).versionName ?: ""
    }.getOrDefault("")

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
