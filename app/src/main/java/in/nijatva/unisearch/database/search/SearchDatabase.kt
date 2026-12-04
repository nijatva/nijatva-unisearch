package `in`.nijatva.unisearch.database.search

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import `in`.nijatva.unisearch.constants.Constants

/** The history database, kept apart from the app index: different lifetime, different owner. */
class SearchDatabase(context: Context) :
    SQLiteOpenHelper(context, Constants.DB_SEARCH, null, Constants.DB_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(SearchDao.CREATE)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS " + SearchDao.TABLE)
        onCreate(db)
    }
}
