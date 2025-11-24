package com.example.fooddiaryapp.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class WaterDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    companion object {
        private const val DB_NAME = "water.db"
        private const val DB_VERSION = 1

        const val TABLE_WATER = "water_intake"
        const val COL_ID = "id"
        const val COL_DATE = "date"
        const val COL_ML = "ml"
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_WATER (
                $COL_ID   INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_DATE TEXT NOT NULL,
                $COL_ML   INTEGER NOT NULL
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_WATER")
        onCreate(db)
    }

    private fun today(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    /** Add an intake entry (e.g. +250 ml) for today. */
    fun addIntake(amountMl: Int) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_DATE, today())
            put(COL_ML, amountMl)
        }
        db.insert(TABLE_WATER, null, values)
    }

    /** Total water (ml) for today. */
    fun getTodayTotal(): Int {
        val db = readableDatabase
        val c = db.rawQuery(
            "SELECT SUM($COL_ML) FROM $TABLE_WATER WHERE $COL_DATE = ?",
            arrayOf(today())
        )
        var total = 0
        c.use {
            if (it.moveToFirst()) {
                total = it.getInt(0)
            }
        }
        return total
    }
}

