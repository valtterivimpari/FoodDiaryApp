package com.example.fooddiaryapp

import android.content.Context
import androidx.core.content.edit

object GoalsPrefs {
    private const val FILE = "goals_prefs"

    private const val K_CAL = "goal_calories"
    private const val K_PROT = "goal_protein"
    private const val K_CARB = "goal_carbs"
    private const val K_FAT = "goal_fat"
    private const val K_SUGAR = "goal_sugar"
    private const val K_WATER = "goal_water_ml"
    private const val D_WATER = 2000


    // sensible defaults
    private const val D_CAL = 2000
    private const val D_PROT = 100
    private const val D_CARB = 250
    private const val D_FAT = 70
    private const val D_SUGAR = 50

    fun getCalories(ctx: Context) = ctx.getSharedPreferences(FILE, 0).getInt(K_CAL, D_CAL)
    fun getProtein(ctx: Context)  = ctx.getSharedPreferences(FILE, 0).getInt(K_PROT, D_PROT)
    fun getCarbs(ctx: Context)    = ctx.getSharedPreferences(FILE, 0).getInt(K_CARB, D_CARB)
    fun getFat(ctx: Context)      = ctx.getSharedPreferences(FILE, 0).getInt(K_FAT, D_FAT)
    fun getSugar(ctx: Context)    = ctx.getSharedPreferences(FILE, 0).getInt(K_SUGAR, D_SUGAR)
    fun getWater(ctx: Context) =
        ctx.getSharedPreferences(FILE, 0).getInt(K_WATER, D_WATER)

    fun setWater(ctx: Context, ml: Int) {
        ctx.getSharedPreferences(FILE, 0).edit {
            putInt(K_WATER, ml)
        }
    }


    fun setAll(ctx: Context, cal: Int, prot: Int, carb: Int, fat: Int, sugar: Int) {
        ctx.getSharedPreferences(FILE, 0).edit {
            putInt(K_CAL, cal)
            putInt(K_PROT, prot)
            putInt(K_CARB, carb)
            putInt(K_FAT, fat)
            putInt(K_SUGAR, sugar)
        }
    }
}
