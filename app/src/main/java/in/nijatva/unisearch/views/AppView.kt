package `in`.nijatva.unisearch.views

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

/**
 * One app in the idle grid: a rounded tile with the icon on it and the name under it.
 *
 * A ViewGroup rather than a layout file, so the grid cell and the search row can share the
 * same measurements without two XML files drifting apart.
 */
class AppView(context: Context) : LinearLayout(context) {

    private val tile = FrameLayout(context)
    private val icon = ImageView(context)
    private val label = TextView(context)

    init {
        orientation = VERTICAL
        gravity = Gravity.CENTER_HORIZONTAL
        setPadding(dp(2), dp(6), dp(2), dp(6))

        tile.background = GradientDrawable().apply {
            cornerRadius = dp(18).toFloat()
            setColor(Color.parseColor("#12131D"))
        }
        tile.addView(icon, FrameLayout.LayoutParams(dp(46), dp(46), Gravity.CENTER))
        addView(tile, LayoutParams(dp(72), dp(72)))

        label.setTextColor(Color.parseColor("#C4C6D8"))
        label.textSize = 11f
        label.gravity = Gravity.CENTER_HORIZONTAL
        label.maxLines = 1
        label.ellipsize = android.text.TextUtils.TruncateAt.END
        label.setPadding(0, dp(4), 0, 0)
        addView(label)
    }

    fun bind(iconDrawable: android.graphics.drawable.Drawable?, text: String, scale: Int) {
        icon.setImageDrawable(iconDrawable)
        val size = (dp(46) * (scale / 100f)).toInt().coerceAtLeast(dp(20))
        icon.layoutParams = FrameLayout.LayoutParams(size, size, Gravity.CENTER)
        label.text = text
        label.visibility = if (scale > 0) VISIBLE else GONE
    }

    fun hideLabel() {
        label.visibility = GONE
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
