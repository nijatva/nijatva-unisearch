package `in`.nijatva.unisearch.service

import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import `in`.nijatva.unisearch.activities.HomeActivity

/** The Quick Settings tile: pull the shade, tap, type. */
class TileService : android.service.quicksettings.TileService() {

    override fun onClick() {
        super.onClick()
        val open = Intent(this, HomeActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)

        if (Build.VERSION.SDK_INT >= 34) {
            startActivityAndCollapse(
                PendingIntent.getActivity(
                    this, 0, open,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                ),
            )
        } else {
            @Suppress("DEPRECATION")
            startActivityAndCollapse(open)
        }
    }
}
