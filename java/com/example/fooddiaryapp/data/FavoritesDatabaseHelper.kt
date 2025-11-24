package com.example.fooddiaryapp.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class FavoriteItem(
    val id: Long,
    val name: String,
    val calories: Double,
    val fat: Double,
    val protein: Double,
    val carbs: Double,
    val sugar: Double
)

class FavoritesDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, "favorites.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS favorites (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                calories REAL NOT NULL,
                fat REAL NOT NULL,
                protein REAL NOT NULL,
                carbs REAL NOT NULL,
                sugar REAL NOT NULL
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // future migrations here
    }

    fun addFavorite(
        name: String,
        calories: Double,
        fat: Double,
        protein: Double,
        carbs: Double,
        sugar: Double
    ): Long {
        val cv = ContentValues().apply {
            put("name", name)
            put("calories", calories)
            put("fat", fat)
            put("protein", protein)
            put("carbs", carbs)
            put("sugar", sugar)
        }
        return writableDatabase.insert("favorites", null, cv)
    }

    fun deleteFavorite(id: Long): Int =
        writableDatabase.delete("favorites", "id=?", arrayOf(id.toString()))

    fun getFavorites(): List<FavoriteItem> {
        val out = mutableListOf<FavoriteItem>()
        val c = readableDatabase.rawQuery(
            "SELECT id, name, calories, fat, protein, carbs, sugar FROM favorites ORDER BY id DESC",
            null
        )
        c.use {
            while (it.moveToNext()) {
                out += FavoriteItem(
                    id = it.getLong(0),
                    name = it.getString(1),
                    calories = it.getDouble(2),
                    fat = it.getDouble(3),
                    protein = it.getDouble(4),
                    carbs = it.getDouble(5),
                    sugar = it.getDouble(6)
                )
            }
        }
        return out
    }
}
