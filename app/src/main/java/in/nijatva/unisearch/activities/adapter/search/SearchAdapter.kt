package `in`.nijatva.unisearch.activities.adapter.search

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

/** One row of the result list, before it becomes a view. */
data class SearchRow(
    val type: SearchRowType,
    val title: String,
    val subtitle: String = "",
    val icon: android.graphics.drawable.Drawable? = null,
    val key: String = title,
)

/**
 * The result list.
 *
 * One adapter for every source: apps, contacts, shortcuts, files, calendar, settings and the
 * web row all become a [SearchRow] first, so the adapter never needs to know which indexer
 * produced what.
 */
class SearchAdapter(
    private val context: Context,
    private val showLabels: Boolean,
    private val iconSize: Int,
    private val bottomResults: Boolean,
    private val onClick: (SearchRow) -> Unit,
) : RecyclerView.Adapter<SearchViewHolder>() {

    private var rows: List<SearchRow> = emptyList()

    fun submit(newRows: List<SearchRow>) {
        rows = if (bottomResults) newRows.reversed() else newRows
        notifyDataSetChanged()
    }

    fun rows(): List<SearchRow> = rows

    override fun getItemCount(): Int = rows.size

    override fun getItemViewType(position: Int): Int = rows[position].type.ordinal

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SearchViewHolder {
        val root = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(16), dp(10), dp(16), dp(10))
            layoutParams = RecyclerView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
            )
        }
        val icon = ImageView(context)
        val column = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        val title = TextView(context)
        val subtitle = TextView(context).apply {
            setTextColor(Color.parseColor("#8E90A6"))
            textSize = 12f
            visibility = View.GONE
        }
        column.addView(title)
        column.addView(subtitle)

        val size = (dp(40) * (iconSize / 100f)).toInt().coerceAtLeast(dp(20))
        root.addView(icon, LinearLayout.LayoutParams(size, size))
        root.addView(column, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        return SearchViewHolder(root, icon, title, subtitle)
    }

    override fun onBindViewHolder(holder: SearchViewHolder, position: Int) {
        val row = rows[position]
        holder.root.setOnClickListener { onClick(row) }
        holder.icon.setImageDrawable(row.icon)
        holder.title.text = row.title
        holder.subtitle.text = row.subtitle
        holder.subtitle.visibility = if (row.subtitle.isBlank()) View.GONE else View.VISIBLE

        when (row.type) {
            SearchRowType.SECTION -> {
                holder.showIcon(false)
                holder.title.setTextColor(Color.parseColor("#7FA8FF"))
                holder.title.textSize = 13f
                holder.root.setPadding(dp(4), dp(14), dp(4), dp(6))
                holder.root.isClickable = false
            }
            SearchRowType.ANSWER -> {
                holder.showIcon(false)
                holder.title.setTextColor(Color.WHITE)
                holder.title.textSize = 26f
                holder.title.setTypeface(holder.title.typeface, Typeface.BOLD)
            }
            SearchRowType.RECENT, SearchRowType.WEB -> {
                holder.showIcon(false)
                holder.title.setTextColor(Color.parseColor("#C8D6FF"))
                holder.title.textSize = 15f
            }
            else -> {
                holder.showIcon(true)
                holder.title.setTextColor(Color.WHITE)
                holder.title.textSize = 16f
                holder.title.visibility = if (showLabels) View.VISIBLE else View.GONE
            }
        }
    }

    private fun dp(value: Int): Int = (value * context.resources.displayMetrics.density).toInt()
}
