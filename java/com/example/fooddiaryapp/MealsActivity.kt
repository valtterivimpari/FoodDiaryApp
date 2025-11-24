package com.example.fooddiaryapp

import android.content.Intent
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.view.ViewGroup.LayoutParams
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import com.example.fooddiaryapp.data.FoodDatabaseHelper

class MealsActivity : ComponentActivity() {

    private lateinit var dbHelper: FoodDatabaseHelper

    private val mealConfigs = listOf(
        MealConfig("Breakfast",       R.id.buttonAddBreakfast,       R.id.containerBreakfast),
        MealConfig("Morning snack",   R.id.buttonAddMorningSnack,    R.id.containerMorningSnack),
        MealConfig("Lunch",           R.id.buttonAddLunch,           R.id.containerLunch),
        MealConfig("Afternoon snack", R.id.buttonAddAfternoonSnack,  R.id.containerAfternoonSnack),
        MealConfig("Dinner",          R.id.buttonAddDinner,          R.id.containerDinner),
        MealConfig("Evening snack",   R.id.buttonAddEveningSnack,    R.id.containerEveningSnack)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_meals)
        dbHelper = FoodDatabaseHelper(this)

        // wire each “+” button
        mealConfigs.forEach { (mealName, btnId, _) ->
            findViewById<ImageButton>(btnId).setOnClickListener {
                startActivity(
                    Intent(this, AddFoodActivity::class.java)
                        .putExtra("mealType", mealName)
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshAllMeals()
    }

    private fun refreshAllMeals() {
        mealConfigs.forEach { (mealName, _, containerId) ->
            val container = findViewById<LinearLayout>(containerId)
            container.removeAllViews()

            val foods = dbHelper.getFoodsByMeal(mealName)
            foods.forEach { food ->
                // create a horizontal row for each food
                val row = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    layoutParams = LinearLayout.LayoutParams(
                        LayoutParams.MATCH_PARENT,
                        LayoutParams.WRAP_CONTENT
                    ).also {
                        it.setMargins(0, 8, 0, 0)
                    }
                    gravity = Gravity.CENTER_VERTICAL
                }

                // name – unit – calories
                val tv = TextView(this).apply {
                    text = "${food.name} – ${food.unit} – ${food.calories.toInt()} cal"
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
                    layoutParams = LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f)
                }

                // delete button
                val ib = ImageButton(this).apply {
                    setImageResource(android.R.drawable.ic_delete)
                    setBackgroundResource(0) // remove default background
                    layoutParams = LinearLayout.LayoutParams(
                        LayoutParams.WRAP_CONTENT,
                        LayoutParams.WRAP_CONTENT
                    )
                    setOnClickListener {
                        dbHelper.deleteFood(food.id)
                        refreshAllMeals()
                    }
                }

                row.addView(tv)
                row.addView(ib)
                container.addView(row)
            }
        }
    }

    private data class MealConfig(
        val mealName: String,
        val buttonId: Int,
        val containerId: Int
    )
}



