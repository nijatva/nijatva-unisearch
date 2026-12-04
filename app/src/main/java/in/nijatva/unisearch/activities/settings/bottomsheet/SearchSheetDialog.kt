package `in`.nijatva.unisearch.activities.settings.bottomsheet

import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import `in`.nijatva.unisearch.App
import `in`.nijatva.unisearch.R
import `in`.nijatva.unisearch.constants.Constants
import `in`.nijatva.unisearch.constants.ThemeConstants

/** Who answers a web search: every app that can open a page, with its icon. */
class SearchSheetDialog(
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
            text = host.getString(R.string.engine_pick)
            setTextColor(ThemeConstants.ON_SURFACE)
            textSize = 18f
            setPadding(dp(24), dp(14), dp(24), dp(10))
        })

        val handlers = host.packageManager.queryIntentActivities(
            Intent(Intent.ACTION_VIEW, Uri.parse(Constants.SCHEME_HTTPS)), 0,
        ).map { it.activityInfo.packageName to it.loadLabel(host.packageManager).toString() }
            .distinctBy { it.first }
            .sortedBy { it.second.lowercase() }

        for (handler in handlers) {
            val supportsCustom = runCatching {
                host.packageManager.resolveActivity(
                    Intent(Intent.ACTION_VIEW, Uri.parse(Constants.SCHEME_HTTPS)).setPackage(handler.first),
                    0,
                ) != null
            }.getOrDefault(false)

            column.addView(row(
                title = handler.second,
                caption = if (supportsCustom) host.getString(R.string.engine_custom_supported) else "",
                icon = runCatching { host.packageManager.getApplicationIcon(handler.first) }.getOrNull(),
                selected = app.prefs.webEngine == handler.first,
            ) {
                app.prefs.webEngine = handler.first
                dialog.dismiss()
                onPicked()
            })
        }

        dialog.setContentView(ScrollView(host).apply { addView(column) })
        dialog.window?.apply {
            setBackgroundDrawableResource(android.R.color.transparent)
            setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            setGravity(Gravity.BOTTOM)
            attributes = attributes.apply { width = WindowManager.LayoutParams.MATCH_PARENT }
        }
        dialog.show()
    }

    private fun row(
        title: String,
        caption: String,
        icon: android.graphics.drawable.Drawable?,
        selected: Boolean,
        onClick: () -> Unit,
    ): View {
        val row = LinearLayout(host).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(24), dp(14), dp(24), dp(14))
            isClickable = true
            setOnClickListener { onClick() }
        }
        row.addView(ImageView(host).apply { setImageDrawable(icon) },
            LinearLayout.LayoutParams(dp(34), dp(34)).apply { rightMargin = dp(20) })

        val texts = LinearLayout(host).apply { orientation = LinearLayout.VERTICAL }
        texts.addView(TextView(host).apply {
            text = title
            setTextColor(if (selected) ThemeConstants.ACCENT else ThemeConstants.ON_SURFACE)
            textSize = 17f
        })
        if (caption.isNotBlank()) {
            texts.addView(TextView(host).apply {
                text = caption
                setTextColor(ThemeConstants.ON_SURFACE_VARIANT)
                textSize = 12f
                setPadding(0, dp(3), 0, 0)
            })
        }
        row.addView(texts, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        return row
    }

    private fun dp(value: Int): Int = (value * host.resources.displayMetrics.density).toInt()
}
