package `in`.nijatva.unisearch.helper

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Resources
import android.graphics.drawable.Drawable
import android.util.Xml
import org.xmlpull.v1.XmlPullParser

/**
 * Icon packs.
 *
 * A pack is an ordinary app that ships `res/xml/appfilter.xml` (or `assets/appfilter.xml`)
 * listing `<item component="ComponentInfo{pkg/cls}" drawable="name"/>`, plus the drawables
 * themselves. There is no API for this — the whole feature is reading another app's
 * resources by name, which is what this file does.
 *
 * The lookup order is the one every launcher uses: the pack's exact component, then its
 * package name, then the app's own icon.
 */
object IconPackHelper {

    /** Intent actions that identify an icon pack app. */
    private val PACK_INTENTS = listOf(
        "org.adw.launcher.THEME",
        "com.gau.go.launcherex.theme",
        "com.anddoes.launcher.THEME",
        "com.teslacoilsw.launcher.THEME",
        "ch.deletescape.lawnchair.ICONPACK",
    )

    /** Every installed pack, as (packageName, label). */
    fun availablePacks(context: Context): List<Pair<String, String>> {
        val pm = context.packageManager
        val found = LinkedHashMap<String, String>()
        for (action in PACK_INTENTS) {
            val intent = Intent(action).addCategory(Intent.CATEGORY_DEFAULT)
            for (info in pm.queryIntentActivities(intent, 0)) {
                val packageName = info.activityInfo.packageName
                if (packageName == context.packageName) continue
                if (found.containsKey(packageName)) continue
                found[packageName] = info.loadLabel(pm).toString()
            }
        }
        return found.map { it.key to it.value }.sortedBy { it.second.lowercase() }
    }

    /**
     * The icon this pack gives the app, or null when it has none — in which case the caller
     * falls back to the app's own icon.
     */
    fun iconFor(
        context: Context,
        packPackage: String,
        appPackage: String,
        componentName: String?,
    ): Drawable? {
        if (packPackage.isBlank()) return null
        val pm = context.packageManager

        val resources: Resources = try {
            pm.getResourcesForApplication(packPackage)
        } catch (missing: PackageManager.NameNotFoundException) {
            return null
        }

        // The component string the appfilter uses: "pkg/cls" or "ComponentInfo{pkg/cls}".
        val candidates = buildList {
            componentName?.let {
                add(it)
                add("ComponentInfo{$it}")
            }
            add(appPackage)
            add("ComponentInfo{$appPackage}")
        }

        val mapping = parseAppFilter(resources, packPackage)
        for (candidate in candidates) {
            val drawableName = mapping[candidate] ?: continue
            val id = resources.getIdentifier(drawableName, "drawable", packPackage)
            if (id > 0) {
                return try {
                    @Suppress("DEPRECATION")
                    resources.getDrawable(id, null)
                } catch (bad: Exception) {
                    null
                }
            }
        }
        return null
    }

    /** component/package -> drawable name, read once per pack and cached. */
    private val filterCache = HashMap<String, Map<String, String>>()

    private fun parseAppFilter(resources: Resources, packPackage: String): Map<String, String> {
        filterCache[packPackage]?.let { return it }

        val mapping = HashMap<String, String>()
        val parser = openAppFilter(resources, packPackage)
        if (parser != null) {
            try {
                var event = parser.eventType
                while (event != XmlPullParser.END_DOCUMENT) {
                    if (event == XmlPullParser.START_TAG && parser.name == "item") {
                        var component: String? = null
                        var drawable: String? = null
                        for (index in 0 until parser.attributeCount) {
                            when (parser.getAttributeName(index)) {
                                "component" -> component = parser.getAttributeValue(index)
                                "drawable" -> drawable = parser.getAttributeValue(index)
                            }
                        }
                        if (component != null && drawable != null) {
                            mapping[component] = drawable
                        }
                    }
                    event = parser.next()
                }
            } catch (bad: Exception) {
                // A malformed pack simply contributes nothing.
            }
        }
        filterCache[packPackage] = mapping
        return mapping
    }

    /** Packs put the filter in res/xml or in assets; both are legal, so both are tried. */
    private fun openAppFilter(resources: Resources, packPackage: String): XmlPullParser? {
        val id = resources.getIdentifier("appfilter", "xml", packPackage)
        if (id > 0) {
            return try {
                resources.getXml(id)
            } catch (bad: Exception) {
                null
            }
        }
        return try {
            val stream = resources.assets.open("appfilter.xml")
            Xml.newPullParser().apply {
                setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
                setInput(stream, "utf-8")
            }
        } catch (missing: Exception) {
            null
        }
    }

    /** Called when the user picks a different pack, so the next read re-parses. */
    fun clearCache() {
        filterCache.clear()
    }
}
