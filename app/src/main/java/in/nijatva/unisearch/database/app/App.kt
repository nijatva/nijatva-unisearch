package `in`.nijatva.unisearch.database.app

import android.content.ComponentName

/**
 * One launchable app, as stored.
 *
 * The component and the profile together are the key: the same package in a work profile is
 * a different row, because it is a different thing to launch.
 */
data class App(
    val component: String,
    val label: String,
    val packageName: String,
    val userHandle: Int,
    val launchCount: Int = 0,
) {
    val isNijatva: Boolean =
        packageName.startsWith("com.nijatva.") || packageName.startsWith("in.nijatva.")

    fun componentName(): ComponentName = ComponentName.unflattenFromString(component)
        ?: ComponentName(packageName, "")
}
