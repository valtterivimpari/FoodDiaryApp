package com.example.fooddiaryapp

import android.content.ContentValues
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.ComponentActivity
import com.example.fooddiaryapp.data.FoodDatabaseHelper

class EditFoodActivity : ComponentActivity() {

    private lateinit var dbHelper: FoodDatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_food)

        dbHelper = FoodDatabaseHelper(this)

        val foodId = intent.getLongExtra("foodId", -1)
        if (foodId == -1L) {
            Toast.makeText(this, "Invalid food ID", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val food = dbHelper.getAllFoods().find { it.id == foodId }
        if (food == null) {
            Toast.makeText(this, "Meal not found", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val etName = findViewById<EditText>(R.id.editTextFoodName)
        val etQuantity = findViewById<EditText>(R.id.editTextQuantity)
        val etUnit = findViewById<EditText>(R.id.editTextUnit)
        val etCalories = findViewById<EditText>(R.id.editTextCalories)
        val etFat = findViewById<EditText>(R.id.editTextFat)
        val etProtein = findViewById<EditText>(R.id.editTextProtein)
        val etCarbs = findViewById<EditText>(R.id.editTextCarbs)
        val etSugar = findViewById<EditText>(R.id.editTextSugar)
        val etMeal = findViewById<EditText>(R.id.editTextMeal)
        val etDate = findViewById<EditText>(R.id.editTextDate)
        val btnSave = findViewById<Button>(R.id.buttonSaveChanges)

        // Fill fields with current values
        etName.setText(food.name)
        etQuantity.setText("1") // If you want to support quantity, you should store it
        etUnit.setText(food.unit)
        etCalories.setText(food.calories.toString())
        etFat.setText(food.fat.toString())
        etProtein.setText(food.protein.toString())
        etCarbs.setText(food.carbs.toString())
        etSugar.setText(food.sugar.toString())
        etMeal.setText(food.meal)
        etDate.setText(food.date)

        btnSave.setOnClickListener {
            val values = ContentValues().apply {
                put("name", etName.text.toString().trim())
                put("unit", etUnit.text.toString().trim())
                put("calories", etCalories.text.toString().toDoubleOrNull() ?: 0.0)
                put("fat", etFat.text.toString().toDoubleOrNull() ?: 0.0)
                put("protein", etProtein.text.toString().toDoubleOrNull() ?: 0.0)
                put("carbs", etCarbs.text.toString().toDoubleOrNull() ?: 0.0)
                put("sugar", etSugar.text.toString().toDoubleOrNull() ?: 0.0)
                put("meal", etMeal.text.toString().trim())
                put("date", etDate.text.toString().trim())
            }

            val rowsUpdated = dbHelper.writableDatabase.update(
                FoodDatabaseHelper.TABLE_FOODS,
                values,
                "id = ?",
                arrayOf(foodId.toString())
            )

            if (rowsUpdated > 0) {
                Toast.makeText(this, "Meal updated", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show()
            }
        }
    }
}

