package `in`.nijatva.unisearch.manager

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager

/**
 * The three permissions this app may ask for, and nothing else.
 *
 * Each one is asked at the moment its feature is switched on, never at launch, and a refusal
 * turns the feature back off rather than leaving a switch that lies.
 */
class PermissionManager(private val context: Context) {

    fun hasContacts(): Boolean = has(Manifest.permission.READ_CONTACTS)
    fun hasCalendar(): Boolean = has(Manifest.permission.READ_CALENDAR)
    fun hasMedia(): Boolean = has(Manifest.permission.READ_MEDIA_IMAGES) ||
        has(Manifest.permission.READ_MEDIA_AUDIO)

    private fun has(permission: String): Boolean =
        context.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED

    fun requestContacts(activity: Activity) =
        activity.requestPermissions(arrayOf(Manifest.permission.READ_CONTACTS), REQUEST_CONTACTS)

    fun requestCalendar(activity: Activity) =
        activity.requestPermissions(arrayOf(Manifest.permission.READ_CALENDAR), REQUEST_CALENDAR)

    fun requestMedia(activity: Activity) =
        activity.requestPermissions(arrayOf(Manifest.permission.READ_MEDIA_IMAGES), REQUEST_MEDIA)

    companion object {
        const val REQUEST_CONTACTS = 101
        const val REQUEST_CALENDAR = 102
        const val REQUEST_MEDIA = 103
    }
}
