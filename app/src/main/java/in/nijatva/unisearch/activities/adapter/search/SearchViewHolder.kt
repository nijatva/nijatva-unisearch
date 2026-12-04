package `in`.nijatva.unisearch.activities.adapter.search

import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

/** The four things a search row can be. */
enum class SearchRowType { SECTION, ANSWER, APP, CONTACT, SHORTCUT, FILE, CALENDAR, RECENT, WEB }

/** Holds one search row, whatever shape it takes. */
class SearchViewHolder(
    val root: LinearLayout,
    val icon: ImageView,
    val title: TextView,
    val subtitle: TextView,
) : RecyclerView.ViewHolder(root) {
    fun showIcon(visible: Boolean) {
        icon.visibility = if (visible) View.VISIBLE else View.GONE
    }
}
