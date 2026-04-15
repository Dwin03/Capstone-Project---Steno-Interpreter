import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream

class DatabaseHelper(private val context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "shorthand.db"
        private const val DATABASE_VERSION = 1
    }

    private val databasePath: String = context.getDatabasePath(DATABASE_NAME).absolutePath

    init {
        createDatabase()
    }

    private fun createDatabase() {
        if (!checkDatabase()) {
            this.writableDatabase
            copyDatabase()
        }
    }

    private fun checkDatabase(): Boolean {
        val dbFile = File(databasePath)
        return dbFile.exists()
    }

    private fun copyDatabase() {
        try {
            val input: InputStream = context.assets.open(DATABASE_NAME)
            val output: OutputStream = FileOutputStream(databasePath)

            val buffer = ByteArray(1024)
            var length: Int
            while (input.read(buffer).also { length = it } > 0) {
                output.write(buffer, 0, length)
            }

            output.flush()
            output.close()
            input.close()
        }
        catch (e: IOException) {
            e.printStackTrace()
        }
    }

    override fun onCreate(db: SQLiteDatabase?) {
        // Database catcher
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        // Database upgrades (If needed)
    }

    fun getWordsAndStrokesForLevel(level: Int): List<Pair<String, ByteArray?>> {
        val wordsAndStrokes = mutableListOf<Pair<String, ByteArray?>>()
        val db = this.readableDatabase
        val query = "SELECT words, strokes FROM shorthand WHERE levels = ?"
        val cursor: Cursor = db.rawQuery(query, arrayOf(level.toString()))

        if (cursor.moveToFirst()) {
            do {
                val word = cursor.getString(0)
                val strokeBlob = cursor.getBlob(1)
                wordsAndStrokes.add(Pair(word, strokeBlob))
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return wordsAndStrokes
    }
}
