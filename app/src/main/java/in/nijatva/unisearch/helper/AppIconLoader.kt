package `in`.nijatva.unisearch.helper

import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap

/**
 * App icons, cached as bitmaps the Compose layer can draw.
 *
 * Icons are resolved once per package and kept, because a search redraws on every keystroke
 * and drawing a fresh drawable each time is what makes a launcher feel slow.
 */
object AppIconLoader {

    private const val SIZE_PX = 128

    private val cache = HashMap<String, ImageBitmap?>()
    private var currentPack: String = ""

    fun setPack(packPackage: String) {
        if (packPackage == currentPack) return
        currentPack = packPackage
        cache.clear()
        IconPackHelper.clearCache()
    }

    fun load(context: Context, packageName: String, componentName: String? = null): ImageBitmap? {
        val key = packageName + "#" + (componentName ?: "")
        if (cache.containsKey(key)) return cache[key]

        val drawable = packIcon(context, packageName, componentName)
            ?: appIcon(context, packageName)

        val bitmap = drawable?.let { toBitmap(it) }
        cache[key] = bitmap
        return bitmap
    }

    private fun packIcon(context: Context, packageName: String, componentName: String?): Drawable? =
        if (currentPack.isBlank()) {
            null
        } else {
            runCatching {
                IconPackHelper.iconFor(context, currentPack, packageName, componentName)
            }.getOrNull()
        }

    private fun appIcon(context: Context, packageName: String): Drawable? = runCatching {
        context.packageManager.getApplicationIcon(packageName)
    }.getOrNull()

    private fun toBitmap(drawable: Drawable): ImageBitmap? = runCatching {
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            return drawable.bitmap.asImageBitmap()
        }
        val bitmap = Bitmap.createBitmap(SIZE_PX, SIZE_PX, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, SIZE_PX, SIZE_PX)
        drawable.draw(canvas)
        bitmap.asImageBitmap()
    }.getOrNull()

    fun clear() {
        cache.clear()
    }

    /** True when the device has at least one pack installed. */
    fun hasPacks(context: Context): Boolean = runCatching {
        context.packageManager.queryIntentActivities(
            android.content.Intent("org.adw.launcher.THEME")
                .addCategory(android.content.Intent.CATEGORY_DEFAULT),
            0,
        ).isNotEmpty()
    }.getOrDefault(false)

    /** Kept for callers that only want to know whether a package resolves at all. */
    fun exists(context: Context, packageName: String): Boolean = runCatching {
        context.packageManager.getApplicationInfo(packageName, 0)
        true
    }.getOrDefault(false)

    @Suppress("unused")
    private const val UNUSED = ""
}
