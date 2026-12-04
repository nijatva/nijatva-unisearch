package `in`.nijatva.unisearch.activities.adapter.app

import android.content.Context
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import `in`.nijatva.unisearch.database.app.App
import `in`.nijatva.unisearch.views.AppView

/**
 * The idle grid: five across, icon over name.
 *
 * The icon is loaded by the caller (it already holds the drawable cache) so this adapter
 * stays free of I/O.
 */
class AppAdapter(
    private val context: Context,
    private val scale: Int,
    private val showLabels: Boolean,
    private val onClick: (App) -> Unit,
) : RecyclerView.Adapter<AppViewHolder>() {

    private var apps: List<App> = emptyList()
    private var icons: (String) -> android.graphics.drawable.Drawable? = { null }

    fun submit(newApps: List<App>, iconLoader: (String) -> android.graphics.drawable.Drawable?) {
        apps = newApps
        icons = iconLoader
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int = apps.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AppViewHolder {
        val view = AppView(context)
        view.layoutParams = RecyclerView.LayoutParams(dp(76), ViewGroup.LayoutParams.WRAP_CONTENT)
        return AppViewHolder(view)
    }

    override fun onBindViewHolder(holder: AppViewHolder, position: Int) {
        val app = apps[position]
        holder.view.bind(icons(app.packageName), app.label, scale)
        if (!showLabels) holder.view.hideLabel()
        holder.view.setOnClickListener { onClick(app) }
    }

    private fun dp(value: Int): Int = (value * context.resources.displayMetrics.density).toInt()
}
