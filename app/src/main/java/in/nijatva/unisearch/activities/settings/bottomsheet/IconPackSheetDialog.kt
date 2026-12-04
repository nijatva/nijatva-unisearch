package `in`.nijatva.unisearch.activities.settings.bottomsheet

import android.app.Dialog
import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import `in`.nijatva.unisearch.App
import `in`.nijatva.unisearch.R
import `in`.nijatva.unisearch.constants.ThemeConstants
import `in`.nijatva.unisearch.utils.LaunchUtils

/**
 * The icon pack sheet.
 *
 * Only System is listed because reading another app's drawables needs a pack engine, and
 * showing a pack that cannot be applied would be a lie in a settings screen.
 */
class IconPackSheetDialog(
    private val host: Context,
    private val onPicked: () -> Unit,
) {

    private val app = App.from(host)

    fun show() {
        val dialog = Dialog(host)
        dialog.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE)

        val column = LinearLayout(host).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(10), 0, dp(24))
            background = GradientDrawable().apply {
                cornerRadii = floatArrayOf(
                    dp(28).toFloat(), dp(28).toFloat(), dp(28).toFloat(), dp(28).toFloat(),
                    0f, 0f, 0f, 0f,
                )
                setColor(ThemeConstants.CONTAINER_HIGH)
            }
        }

        column.addView(View(host).apply { setBackgroundColor(ThemeConstants.ON_SURFACE_VARIANT) },
            LinearLayout.LayoutParams(dp(32), dp(4)).apply {
                gravity = Gravity.CENTER_HORIZONTAL
                topMargin = dp(6)
                bottomMargin = dp(10)
            })

        column.addView(TextView(host).apply {
            text = host.getString(R.string.select_icon_pack)
            setTextColor(ThemeConstants.ON_SURFACE)
            textSize = 18f
            setPadding(dp(24), dp(14), dp(24), dp(10))
        })

        column.addView(row(
            host.getString(R.string.icon_pack_system),
            R.drawable.ic_iconpack,
            app.prefs.iconPack.isBlank(),
        ) {
            app.prefs.iconPack = ""
            dialog.dismiss()
            onPicked()
        })

        column.addView(row(host.getString(R.string.icon_pack_more), R.drawable.ic_download, false) {
            dialog.dismiss()
            LaunchUtils.openUrl(host, "https://github.com/nijatva/nijatva-unisearch")
        })

        dialog.setContentView(column)
        dialog.window?.apply {
            setBackgroundDrawableResource(android.R.color.transparent)
            setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            setGravity(Gravity.BOTTOM)
            attributes = attributes.apply { width = WindowManager.LayoutParams.MATCH_PARENT }
        }
        dialog.show()
    }

    private fun row(title: String, icon: Int, selected: Boolean, onClick: () -> Unit): View {
        val row = LinearLayout(host).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(24), dp(18), dp(24), dp(18))
            isClickable = true
            setOnClickListener { onClick() }
        }
        row.addView(ImageView(host).apply { setImageResource(icon) },
            LinearLayout.LayoutParams(dp(34), dp(34)).apply { rightMargin = dp(20) })
        row.addView(TextView(host).apply {
            text = title
            setTextColor(if (selected) ThemeConstants.ACCENT else ThemeConstants.ON_SURFACE)
            textSize = 17f
        })
        return row
    }

    private fun dp(value: Int): Int = (value * host.resources.displayMetrics.density).toInt()
}
