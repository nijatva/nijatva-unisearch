package `in`.nijatva.unisearch.activities.settings

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.widget.ScrollView
import `in`.nijatva.unisearch.App
import `in`.nijatva.unisearch.R
import `in`.nijatva.unisearch.activities.settings.bottomsheet.IconPackSheetDialog
import `in`.nijatva.unisearch.activities.settings.bottomsheet.SeasonsSheetDialog
import `in`.nijatva.unisearch.utils.Dialogs
import `in`.nijatva.unisearch.views.SettingsView

/** Appearance: App Theme, Search Background, Searchbar & Results, Quick search engines. */
class AppearanceActivity : Activity() {

    private lateinit var app: App

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        app = App.from(this)
        setContentView(build())
    }

    private fun build(): ScrollView {
        val view = SettingsView(this)

        view.header(getString(R.string.group_theme))
        view.card {
            view.navRow(
                this, getString(R.string.theme), themeLabel(),
                icon = R.drawable.ic_theme,
            ) { pickTheme() }
            view.divider(this)
            view.navRow(
                this, getString(R.string.seasonal_theme), seasonalLabel(),
                icon = R.drawable.ic_seasonal, chevron = "\u2303",
            ) { SeasonsSheetDialog(this@AppearanceActivity) { recreate() }.show() }
            view.divider(this)
            view.navRow(
                this, getString(R.string.icon_pack),
                if (app.prefs.iconPack.isBlank()) getString(R.string.icon_pack_system) else app.prefs.iconPack,
                icon = R.drawable.ic_iconpack, chevron = "\u2303",
            ) { IconPackSheetDialog(this@AppearanceActivity) { recreate() }.show() }
        }

        view.header(getString(R.string.group_background))
        view.card {
            view.sliderRow(this, getString(R.string.background_blur), app.prefs.blur, 0, 100) {
                app.prefs.blur = it
            }
            view.divider(this)
            view.sliderRow(
                this, getString(R.string.background_transparency),
                100 - app.prefs.backgroundAlpha, 0, 100,
            ) { app.prefs.backgroundAlpha = 100 - it }
            view.divider(this)
            view.switchRow(
                this, getString(R.string.wallpaper_background),
                getString(R.string.wallpaper_background_note),
                app.prefs.wallpaper,
            ) { app.prefs.wallpaper = it }
        }

        view.header(getString(R.string.group_bar))
        view.card {
            view.switchRow(
                this, getString(R.string.bottom_bar), getString(R.string.bottom_bar_note),
                app.prefs.bottomBar,
            ) { app.prefs.bottomBar = it }
            view.divider(this)
            view.switchRow(
                this, getString(R.string.bottom_results), getString(R.string.bottom_results_note),
                app.prefs.bottomResults,
            ) { app.prefs.bottomResults = it }
        }

        view.header(getString(R.string.group_quick))
        view.card {
            view.switchRow(
                this, getString(R.string.compact_list), getString(R.string.compact_list_note),
                app.prefs.compactList,
            ) { app.prefs.compactList = it }
        }

        return ScrollView(this).apply {
            setBackgroundColor(Color.BLACK)
            addView(view)
        }
    }

    private fun themeLabel(): String = when (app.prefs.theme) {
        1 -> getString(R.string.theme_light)
        2 -> getString(R.string.theme_dark)
        3 -> getString(R.string.theme_amoled)
        else -> getString(R.string.theme_system)
    }

    private fun seasonalLabel(): String = when (app.prefs.seasonal) {
        1 -> getString(R.string.seasonal_none)
        2 -> getString(R.string.seasonal_christmas)
        3 -> getString(R.string.seasonal_newyear)
        else -> getString(R.string.seasonal_auto)
    }

    private fun pickTheme() {
        val labels = arrayOf(
            getString(R.string.theme_system),
            getString(R.string.theme_light),
            getString(R.string.theme_dark),
            getString(R.string.theme_amoled),
        )
        android.app.AlertDialog.Builder(this)
            .setTitle(R.string.theme)
            .setItems(labels) { _, which ->
                app.prefs.theme = which
                recreate()
            }
            .show()
    }
}
