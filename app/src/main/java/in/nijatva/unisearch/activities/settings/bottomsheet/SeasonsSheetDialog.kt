package `in`.nijatva.unisearch.activities.settings.bottomsheet

import android.app.Dialog
import android.content.Context
import android.graphics.Color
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

/**
 * The seasonal theme sheet.
 *
 * A sheet per picker, as the reference app does it: each one knows its own options, its own
 * icons and its own captions, and the caller only says what to do afterwards.
 */
class SeasonsSheetDialog(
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
            text = host.getString(R.string.choose_seasonal)
            setTextColor(ThemeConstants.ON_SURFACE)
            textSize = 18f
            setPadding(dp(24), dp(14), dp(24), dp(10))
        })

        val options = listOf(
            Triple(host.getString(R.string.seasonal_auto), host.getString(R.string.seasonal_auto_note), R.drawable.ic_seasonal),
            Triple(host.getString(R.string.seasonal_none), host.getString(R.string.seasonal_none_note), R.drawable.ic_none),
            Triple(host.getString(R.string.seasonal_christmas), host.getString(R.string.seasonal_christmas_note), R.drawable.ic_theme),
            Triple(host.getString(R.string.seasonal_newyear), host.getString(R.string.seasonal_newyear_note), R.drawable.ic_seasonal),
        )

        for ((index, option) in options.withIndex()) {
            val row = LinearLayout(host).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(24), dp(16), dp(24), dp(16))
                isClickable = true
                setOnClickListener {
                    app.prefs.seasonal = index
                    dialog.dismiss()
                    onPicked()
                }
            }
            row.addView(ImageView(host).apply { setImageResource(option.third) },
                LinearLayout.LayoutParams(dp(34), dp(34)).apply { rightMargin = dp(20) })

            val texts = LinearLayout(host).apply { orientation = LinearLayout.VERTICAL }
            texts.addView(TextView(host).apply {
                text = option.first
                setTextColor(
                    if (app.prefs.seasonal == index) ThemeConstants.ACCENT else ThemeConstants.ON_SURFACE,
                )
                textSize = 17f
            })
            texts.addView(TextView(host).apply {
                text = option.second
                setTextColor(ThemeConstants.ON_SURFACE_VARIANT)
                textSize = 12f
                setPadding(0, dp(3), 0, 0)
            })
            row.addView(texts, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            column.addView(row)
        }

        dialog.setContentView(column)
        dialog.window?.apply {
            setBackgroundDrawableResource(android.R.color.transparent)
            setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            setGravity(Gravity.BOTTOM)
            attributes = attributes.apply { width = WindowManager.LayoutParams.MATCH_PARENT }
        }
        dialog.show()
    }

    private fun dp(value: Int): Int = (value * host.resources.displayMetrics.density).toInt()
}
