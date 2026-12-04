package `in`.nijatva.unisearch.views

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import `in`.nijatva.unisearch.constants.ThemeConstants

/**
 * The building blocks every settings screen is made of.
 *
 * The reference app has one of these and it is the reason its sixteen settings screens look
 * identical: the card, the divider, the header and the four row types are written once.
 */
class SettingsView(context: Context) : LinearLayout(context) {

    init {
        orientation = VERTICAL
        setBackgroundColor(ThemeConstants.SURFACE)
        setPadding(0, dp(4), 0, dp(32))
    }

    fun header(text: String) {
        addView(TextView(context).apply {
            this.text = text
            setTextColor(ThemeConstants.HEADER)
            textSize = 13f
            setPadding(dp(22), dp(20), dp(22), dp(6))
        })
    }

    fun card(build: LinearLayout.() -> Unit) {
        val card = LinearLayout(context).apply {
            orientation = VERTICAL
            background = GradientDrawable().apply {
                cornerRadius = dp(24).toFloat()
                setColor(ThemeConstants.CONTAINER)
            }
        }
        card.build()
        addView(card, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply {
            setMargins(dp(14), dp(6), dp(14), dp(6))
        })
    }

    /** A hairline between two rows of the same card, inset past the icon column. */
    fun divider(card: LinearLayout) {
        card.addView(View(context).apply { setBackgroundColor(ThemeConstants.DIVIDER) },
            LayoutParams(LayoutParams.MATCH_PARENT, 1).apply { setMargins(dp(56), 0, 0, 0) })
    }

    fun navRow(
        card: LinearLayout,
        title: String,
        caption: String,
        icon: Int? = null,
        chevron: String = "\u00BB",
        onClick: () -> Unit,
    ) {
        val row = LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(18), dp(16), dp(16), dp(16))
            isClickable = true
            setOnClickListener { onClick() }
        }
        if (icon != null) {
            row.addView(android.widget.ImageView(context).apply {
                setImageResource(icon)
                setPadding(0, 0, dp(16), 0)
            }, LayoutParams(dp(38), dp(24)))
        }
        row.addView(texts(title, caption), LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f))
        row.addView(TextView(context).apply {
            text = chevron
            setTextColor(ThemeConstants.ON_SURFACE_VARIANT)
            textSize = 18f
        })
        card.addView(row)
    }

    fun switchRow(
        card: LinearLayout,
        title: String,
        caption: String,
        checked: Boolean,
        onChange: (Boolean) -> Unit,
    ) {
        val row = LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(18), dp(14), dp(16), dp(14))
        }
        row.addView(texts(title, caption), LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f))
        row.addView(Switch(context).apply {
            isChecked = checked
            setButtonDrawable(null)
            trackDrawable = androidx.core.content.ContextCompat.getDrawable(
                context, `in`.nijatva.unisearch.R.drawable.switch_track,
            )
            thumbDrawable = androidx.core.content.ContextCompat.getDrawable(
                context, `in`.nijatva.unisearch.R.drawable.switch_thumb,
            )
            setPadding(0, 0, 0, 0)
            setOnCheckedChangeListener { _, value -> onChange(value) }
        })
        card.addView(row)
    }

    /** Title above, the readout on the left, the track on the right. */
    fun sliderRow(
        card: LinearLayout,
        title: String,
        value: Int,
        min: Int,
        max: Int,
        onChange: (Int) -> Unit,
    ) {
        val holder = LinearLayout(context).apply {
            orientation = VERTICAL
            setPadding(dp(18), dp(16), dp(18), dp(16))
        }
        holder.addView(TextView(context).apply {
            text = title
            setTextColor(ThemeConstants.ON_SURFACE)
            textSize = 16f
        })

        val line = LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(8), 0, 0)
        }
        val number = TextView(context).apply {
            text = value.toString()
            setTextColor(ThemeConstants.ON_SURFACE)
            textSize = 15f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
        }
        line.addView(number, LayoutParams(dp(44), LayoutParams.WRAP_CONTENT))
        line.addView(SeekBar(context).apply {
            this.max = max - min
            progress = value - min
            progressDrawable = androidx.core.content.ContextCompat.getDrawable(
                context, `in`.nijatva.unisearch.R.drawable.slider_track,
            )
            thumb = androidx.core.content.ContextCompat.getDrawable(
                context, `in`.nijatva.unisearch.R.drawable.slider_thumb,
            )
            thumbOffset = dp(2)
            splitTrack = false
            setPadding(dp(6), dp(14), dp(6), dp(14))
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seek: SeekBar?, progress: Int, fromUser: Boolean) {
                    val actual = progress + min
                    number.text = actual.toString()
                    if (fromUser) onChange(actual)
                }
                override fun onStartTrackingTouch(seek: SeekBar?) = Unit
                override fun onStopTrackingTouch(seek: SeekBar?) = Unit
            })
        }, LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f))
        holder.addView(line)
        card.addView(holder)
    }

    private fun texts(title: String, caption: String): LinearLayout =
        LinearLayout(context).apply {
            orientation = VERTICAL
            addView(TextView(context).apply {
                text = title
                setTextColor(ThemeConstants.ON_SURFACE)
                textSize = 16f
            })
            if (caption.isNotBlank()) {
                addView(TextView(context).apply {
                    text = caption
                    setTextColor(ThemeConstants.ON_SURFACE_VARIANT)
                    textSize = 12f
                    setPadding(0, dp(3), 0, 0)
                })
            }
        }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
