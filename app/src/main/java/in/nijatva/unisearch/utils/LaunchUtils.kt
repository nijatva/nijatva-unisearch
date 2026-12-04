package `in`.nijatva.unisearch.utils

import android.content.Context
import android.content.Intent
import android.app.SearchManager
import android.net.Uri

/** Every way a result can be opened, in one place. */
object LaunchUtils {

    /** Opens a web search with the chosen engine, the custom URL, or the system's own. */
    fun web(context: Context, query: String, customUrl: String, engine: String): Boolean {
        val intent = if (customUrl.contains("%s")) {
            Intent(Intent.ACTION_VIEW, Uri.parse(customUrl.replace("%s", Uri.encode(query))))
        } else {
            Intent(Intent.ACTION_WEB_SEARCH).putExtra(SearchManager.QUERY, query)
        }.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        if (engine.isNotBlank()) intent.setPackage(engine)
        return runCatching { context.startActivity(intent) }.isSuccess
    }

    fun open(context: Context, packageName: String): Boolean = runCatching {
        context.startActivity(
            context.packageManager.getLaunchIntentForPackage(packageName)
                ?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }.isSuccess

    fun dial(context: Context, number: String?): Boolean {
        if (number.isNullOrBlank()) return false
        return runCatching {
            context.startActivity(
                Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + Uri.encode(number)))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        }.isSuccess
    }

    fun openUrl(context: Context, url: String): Boolean = runCatching {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }.isSuccess
}
