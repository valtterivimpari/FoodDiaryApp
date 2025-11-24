package com.example.fooddiaryapp.data

import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.content.ContentValues
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Simple model to hold one row */
data class Food(
    val id: Long,
    val name: String,
    val unit: String,
    val calories: Double,
    val fat: Double,
    val protein: Double,
    val carbs: Double,
    val sugar: Double,
    val meal: String,
    val date: String
)

private const val DB_NAME = "food.db"
private const val DB_VERSION = 3

class FoodDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    companion object {
        const val TABLE_FOODS = "foods"
        const val COL_ID = "id"
        const val COL_NAME = "name"
        const val COL_QUANTITY = "quantity"
        const val COL_UNIT = "unit"
        const val COL_CALORIES = "calories"
        const val COL_FAT = "fat"
        const val COL_PROTEIN = "protein"
        const val COL_CARBS = "carbs"
        const val COL_SUGAR = "sugar"
        const val COL_MEAL = "meal"
        const val COL_DATE = "date"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TABLE_FOODS (
              $COL_ID       INTEGER PRIMARY KEY AUTOINCREMENT,
              $COL_NAME     TEXT,
              $COL_QUANTITY REAL,
              $COL_UNIT     TEXT,
              $COL_CALORIES REAL,
              $COL_FAT      REAL,
              $COL_PROTEIN  REAL,
              $COL_CARBS    REAL,
              $COL_SUGAR    REAL,
              $COL_MEAL     TEXT,
              $COL_DATE     TEXT
            )
        """.trimIndent()
        db.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_FOODS")
        onCreate(db)
    }

    /** Insert a food entry, including its meal type and date. */
    fun addFood(
        name: String,
        quantity: Double,
        unit: String,
        calories: Double,
        fat: Double,
        protein: Double,
        carbs: Double,
        sugar: Double,
        meal: String
    ): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_NAME, name)
            put(COL_QUANTITY, quantity)
            put(COL_UNIT, unit)
            put(COL_CALORIES, calories)
            put(COL_FAT, fat)
            put(COL_PROTEIN, protein)
            put(COL_CARBS, carbs)
            put(COL_SUGAR, sugar)
            put(COL_MEAL, meal)
            put(COL_DATE, getTodayDate())
        }
        return db.insert(TABLE_FOODS, null, values)
    }

    /** Delete a food entry by its ID. */
    fun deleteFood(id: Long): Int {
        val db = writableDatabase
        return db.delete(TABLE_FOODS, "$COL_ID = ?", arrayOf(id.toString()))
    }

    /** Query all foods for a given meal. */
    fun getFoodsByMeal(meal: String): List<Food> {
        val db = readableDatabase
        val cursor: Cursor = db.query(
            TABLE_FOODS,
            null,
            "$COL_MEAL = ?",
            arrayOf(meal),
            null, null, null
        )
        val list = mutableListOf<Food>()
        while (cursor.moveToNext()) {
            list += foodFromCursor(cursor)
        }
        cursor.close()
        return list
    }

    /** Query all foods on a specific date. */
    fun getFoodsByDate(date: String): List<Food> {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_FOODS,
            null,
            "$COL_DATE = ?",
            arrayOf(date),
            null, null, null
        )
        val list = mutableListOf<Food>()
        while (cursor.moveToNext()) {
            list += foodFromCursor(cursor)
        }
        cursor.close()
        return list
    }

    /** Query all foods across all meals. */
    fun getAllFoods(): List<Food> {
        val db = readableDatabase
        val cursor = db.query(TABLE_FOODS, null, null, null, null, null, null)
        val list = mutableListOf<Food>()
        while (cursor.moveToNext()) {
            list += foodFromCursor(cursor)
        }
        cursor.close()
        return list
    }

    /** Helper to create Food object from cursor */
    private fun foodFromCursor(cursor: Cursor): Food {
        return Food(
            id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID)),
            name = cursor.getString(cursor.getColumnIndexOrThrow(COL_NAME)),
            unit = cursor.getString(cursor.getColumnIndexOrThrow(COL_UNIT)),
            calories = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_CALORIES)),
            fat = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_FAT)),
            protein = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_PROTEIN)),
            carbs = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_CARBS)),
            sugar = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_SUGAR)),
            meal = cursor.getString(cursor.getColumnIndexOrThrow(COL_MEAL)),
            date = cursor.getString(cursor.getColumnIndexOrThrow(COL_DATE))
        )
    }

    /** Get today’s date in yyyy-MM-dd format */
    private fun getTodayDate(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }
}
