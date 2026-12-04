package `in`.nijatva.unisearch.views

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout

/**
 * The search field and its two ends: the engine badge and the tune button.
 *
 * A custom view so the activity never touches the EditText directly — it listens, it does
 * not build.
 */
class SearchBarView(context: Context) : LinearLayout(context) {

    val field: EditText = EditText(context)
    private val badge = ImageView(context)
    private val tune = ImageView(context)

    init {
        orientation = HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(dp(16), dp(14), dp(10), dp(10))

        addView(badge, LayoutParams(dp(34), dp(34)))

        field.apply {
            hint = "Search…"
            setHintTextColor(Color.parseColor("#9AA3B2"))
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.TRANSPARENT)
            isSingleLine = true
            textSize = 20f
            imeOptions = EditorInfo.IME_ACTION_SEARCH
            setPadding(dp(14), dp(10), dp(14), dp(10))
        }
        addView(field, LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f))

        tune.apply {
            setImageResource(`in`.nijatva.unisearch.R.drawable.ic_tune)
            setPadding(dp(12), dp(10), dp(10), dp(10))
        }
        addView(tune, LayoutParams(dp(44), dp(44)))
    }

    fun onQueryChanged(action: (String) -> Unit) {
        field.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) = Unit
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) = Unit
            override fun afterTextChanged(s: Editable?) = action(s?.toString().orEmpty())
        })
    }

    fun onSubmit(action: () -> Unit) {
        field.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                action()
                true
            } else {
                false
            }
        }
    }

    fun onTune(action: () -> Unit) {
        tune.setOnClickListener { action() }
    }

    fun setBadge(drawable: android.graphics.drawable.Drawable?) {
        badge.setImageDrawable(drawable)
    }

    fun focus() {
        field.requestFocus()
        (context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager)
            ?.showSoftInput(field, InputMethodManager.SHOW_IMPLICIT)
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
