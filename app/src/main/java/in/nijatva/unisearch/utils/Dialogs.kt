package `in`.nijatva.unisearch.utils

import android.content.Context
import android.widget.EditText

/** The two dialogs worth having: a confirm, and a one-line text entry. */
object Dialogs {

    fun confirm(
        context: Context,
        title: String,
        message: String,
        onConfirm: () -> Unit,
    ) {
        android.app.AlertDialog.Builder(context)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton(android.R.string.ok) { _, _ -> onConfirm() }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    fun input(
        context: Context,
        title: String,
        hint: String,
        value: String,
        onDone: (String) -> Unit,
    ) {
        val field = EditText(context).apply {
            setText(value)
            this.hint = hint
            setTextColor(android.graphics.Color.WHITE)
            setHintTextColor(android.graphics.Color.parseColor("#8E90A6"))
        }
        android.app.AlertDialog.Builder(context)
            .setTitle(title)
            .setView(field)
            .setPositiveButton(android.R.string.ok) { _, _ -> onDone(field.text.toString().trim()) }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }
}
