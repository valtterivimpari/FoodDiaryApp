package com.example.fooddiaryapp.data


import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.content.ContentValues
import android.database.Cursor

private const val DB_NAME    = "users.db"
private const val DB_VERSION = 1

class UserDatabaseHelper(context: Context)
    : SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    companion object {
        const val TABLE_USERS    = "users"
        const val COL_ID         = "id"
        const val COL_USERNAME   = "username"
        const val COL_PASSWORD   = "password"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TABLE_USERS (
              $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
              $COL_USERNAME TEXT UNIQUE,
              $COL_PASSWORD TEXT
            )
        """.trimIndent()
        db.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldV: Int, newV: Int) {
        // for now, just drop and recreate
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        onCreate(db)
    }

    /** Insert a new user. Returns row ID or -1 if failed (e.g. username exists). */
    fun addUser(username: String, password: String): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_USERNAME, username)
            put(COL_PASSWORD, password)
        }
        return db.insert(TABLE_USERS, null, values)
    }

    /** Check if username/password match an existing row. */
    fun checkUser(username: String, password: String): Boolean {
        val db: SQLiteDatabase = readableDatabase
        val cursor: Cursor = db.query(
            TABLE_USERS,
            arrayOf(COL_ID),
            "$COL_USERNAME = ? AND $COL_PASSWORD = ?",
            arrayOf(username, password),
            null, null, null
        )
        val exists = cursor.count > 0
        cursor.close()
        return exists
    }
}
