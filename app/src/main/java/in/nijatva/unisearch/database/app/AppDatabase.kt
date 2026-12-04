package `in`.nijatva.unisearch.database.app

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import `in`.nijatva.unisearch.constants.Constants

/** The app index, on disk, so the search opens with a list instead of an empty screen. */
class AppDatabase(context: Context) :
    SQLiteOpenHelper(context, Constants.DB_APP, null, Constants.DB_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(AppDao.CREATE)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // The index is a cache: rebuilding it costs one scan, so drop and recreate.
        db.execSQL("DROP TABLE IF EXISTS " + AppDao.TABLE)
        onCreate(db)
    }
}
