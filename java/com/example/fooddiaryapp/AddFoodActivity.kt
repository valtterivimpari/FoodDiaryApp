package com.example.fooddiaryapp

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import com.example.fooddiaryapp.data.FavoriteItem
import com.example.fooddiaryapp.data.FavoritesDatabaseHelper
import com.example.fooddiaryapp.data.Food
import com.example.fooddiaryapp.data.FoodDatabaseHelper
import java.util.Locale

class AddFoodActivity : ComponentActivity() {

    private lateinit var dbHelper: FoodDatabaseHelper
    private lateinit var favDb: FavoritesDatabaseHelper
    private lateinit var mealType: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_food)

        dbHelper = FoodDatabaseHelper(this)
        favDb = FavoritesDatabaseHelper(this)
        mealType = intent.getStringExtra("mealType") ?: "Unknown"

        // Views
        val etName      = findViewById<EditText>(R.id.editTextFoodName)
        val etQuantity  = findViewById<EditText>(R.id.editTextQuantity)
        val spinnerUnit = findViewById<Spinner>(R.id.spinnerUnit)
        val etCalories  = findViewById<EditText>(R.id.editTextCalories)
        val etFat       = findViewById<EditText>(R.id.editTextFat)
        val etProtein   = findViewById<EditText>(R.id.editTextProtein)
        val etCarbs     = findViewById<EditText>(R.id.editTextCarbs)
        val etSugar     = findViewById<EditText>(R.id.editTextSugar)
        val btnSave     = findViewById<Button>(R.id.buttonSaveFood)
        val btnTracker  = findViewById<Button>(R.id.buttonNutritionTracker)
        val btnSearch   = findViewById<Button>(R.id.buttonSearchFood)
        val btnAddFav   = findViewById<Button>(R.id.buttonAddFavorite)
        val btnPick     = findViewById<Button>(R.id.buttonPickSaved)

        // --- Search launcher ---
        val foodSearchLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == RESULT_OK && result.data != null) {
                val data = result.data!!
                etName.setText(data.getStringExtra("name") ?: "")

                val kcal100 = data.getFloatExtra("kcal_per_100g", 0f)
                val fat100  = data.getFloatExtra("fat_per_100g", 0f)
                val carb100 = data.getFloatExtra("carb_per_100g", 0f)
                val sugar100= data.getFloatExtra("sugar_per_100g", 0f)
                val prot100 = data.getFloatExtra("prot_per_100g", 0f)

                val qty  = etQuantity.text.toString().toDoubleOrNull() ?: 100.0
                val unit = spinnerUnit.selectedItem?.toString()?.lowercase(Locale.ROOT) ?: "g"
                val factor = if (unit == "g" || unit == "ml") qty / 100.0 else 1.0

                etCalories.setText((kcal100 * factor).toString())
                etFat.setText((fat100 * factor).toString())
                etProtein.setText((prot100 * factor).toString())
                etCarbs.setText((carb100 * factor).toString())
                etSugar.setText((sugar100 * factor).toString())
                Toast.makeText(this, "Autofilled from search", Toast.LENGTH_SHORT).show()
            }
        }

        // --- Barcode launcher ---
        val barcodeLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == RESULT_OK && result.data != null) {

                val data = result.data!!
                etName.setText(data.getStringExtra("name") ?: "")

                val kcal100 = data.getFloatExtra("kcal_per_100g", 0f)
                val fat100  = data.getFloatExtra("fat_per_100g", 0f)
                val carb100 = data.getFloatExtra("carb_per_100g", 0f)
                val sugar100= data.getFloatExtra("sugar_per_100g", 0f)
                val prot100 = data.getFloatExtra("prot_per_100g", 0f)

                val qty  = etQuantity.text.toString().toDoubleOrNull() ?: 100.0
                val unit = spinnerUnit.selectedItem?.toString()?.lowercase(Locale.ROOT) ?: "g"
                val factor = if (unit == "g" || unit == "ml") qty / 100.0 else 1.0

                etCalories.setText((kcal100 * factor).toString())
                etFat.setText((fat100 * factor).toString())
                etProtein.setText((prot100 * factor).toString())
                etCarbs.setText((carb100 * factor).toString())
                etSugar.setText((sugar100 * factor).toString())

                Toast.makeText(this, "Autofilled from barcode", Toast.LENGTH_SHORT).show()
            }
        }



        val btnScan = findViewById<Button>(R.id.buttonScanBarcode)
        btnScan.setOnClickListener {
            val i = Intent(this, com.example.fooddiaryapp.ui.BarcodeScannerActivity::class.java)
            barcodeLauncher.launch(i)
        }




        // Save new meal entry
        btnSave.setOnClickListener {
            val name     = etName.text.toString().trim().ifEmpty {
                Toast.makeText(this, "Please enter a food name", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val quantity = etQuantity.text.toString().toDoubleOrNull() ?: 0.0
            val unit     = spinnerUnit.selectedItem.toString()
            val calories = etCalories.text.toString().toDoubleOrNull() ?: 0.0
            val fat      = etFat.text.toString().toDoubleOrNull() ?: 0.0
            val protein  = etProtein.text.toString().toDoubleOrNull() ?: 0.0
            val carbs    = etCarbs.text.toString().toDoubleOrNull() ?: 0.0
            val sugar    = etSugar.text.toString().toDoubleOrNull() ?: 0.0

            val newId = dbHelper.addFood(
                name, quantity, unit,
                calories, fat, protein, carbs, sugar,
                mealType
            )
            if (newId != -1L) {
                Toast.makeText(this, "Saved $mealType entry!", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, "Save failed", Toast.LENGTH_SHORT).show()
            }
        }

        // Preview tracker with current inputs
        btnTracker.setOnClickListener {
            val calories = etCalories.text.toString().toDoubleOrNull() ?: 0.0
            val fat      = etFat.text.toString().toDoubleOrNull() ?: 0.0
            val protein  = etProtein.text.toString().toDoubleOrNull() ?: 0.0
            val carbs    = etCarbs.text.toString().toDoubleOrNull() ?: 0.0
            val sugar    = etSugar.text.toString().toDoubleOrNull() ?: 0.0

            val preview = Intent(this, NutritionTrackerActivity::class.java)
                .putExtra("EXTRA_CALORIES", calories)
                .putExtra("EXTRA_FAT",      fat)
                .putExtra("EXTRA_PROTEIN",  protein)
                .putExtra("EXTRA_CARBS",    carbs)
                .putExtra("EXTRA_SUGAR",    sugar)
            startActivity(preview)
        }

        // ⭐ Add to Favorites
        btnAddFav.setOnClickListener {
            val name     = etName.text.toString().trim().ifEmpty {
                Toast.makeText(this, "Enter a name first", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val calories = etCalories.text.toString().toDoubleOrNull() ?: 0.0
            val fat      = etFat.text.toString().toDoubleOrNull() ?: 0.0
            val protein  = etProtein.text.toString().toDoubleOrNull() ?: 0.0
            val carbs    = etCarbs.text.toString().toDoubleOrNull() ?: 0.0
            val sugar    = etSugar.text.toString().toDoubleOrNull() ?: 0.0

            val id = favDb.addFavorite(name, calories, fat, protein, carbs, sugar)
            if (id != -1L) {
                Toast.makeText(this, "Added to favorites", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Could not add favorite", Toast.LENGTH_SHORT).show()
            }
        }

        // 🗂 Pick Saved (Favorites + Recents)
        btnPick.setOnClickListener {
            val favorites = favDb.getFavorites()
            val recents = recentItems() // from main foods table
            showPickDialog(favorites, recents) { picked ->
                etName.setText(picked.name)
                etCalories.setText(picked.calories.toString())
                etFat.setText(picked.fat.toString())
                etProtein.setText(picked.protein.toString())
                etCarbs.setText(picked.carbs.toString())
                etSugar.setText(picked.sugar.toString())
                Toast.makeText(this, "Loaded ${picked.name}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    /** Last ~10 distinct names from foods table, newest first. */
    private fun recentItems(limit: Int = 10): List<FavoriteItem> {
        val list = mutableListOf<FavoriteItem>()
        val all = dbHelper.getAllFoods() // list of Food
        // newest first by id, unique by name
        val seen = mutableSetOf<String>()
        all.sortedByDescending { it.id }.forEach { f ->
            if (seen.add(f.name.lowercase(Locale.getDefault()))) {
                list += FavoriteItem(
                    id = -1L,
                    name = f.name,
                    calories = f.calories,
                    fat = f.fat,
                    protein = f.protein,
                    carbs = f.carbs,
                    sugar = f.sugar
                )
            }
            if (list.size >= limit) return@forEach
        }
        return list
    }

    private fun showPickDialog(
        favorites: List<FavoriteItem>,
        recents: List<FavoriteItem>,
        onPick: (FavoriteItem) -> Unit
    ) {
        val items = mutableListOf<String>()
        val sources = mutableListOf<FavoriteItem>()

        if (favorites.isNotEmpty()) {
            items += "— Favorites —"
            sources += FavoriteItem(-2,"",0.0,0.0,0.0,0.0,0.0) // header placeholder
            favorites.forEach {
                items += "${it.name}  (${it.calories.toInt()} kcal)"
                sources += it
            }
        }
        if (recents.isNotEmpty()) {
            items += if (favorites.isEmpty()) "— Recents —" else "\n— Recents —"
            sources += FavoriteItem(-2,"",0.0,0.0,0.0,0.0,0.0)
            recents.forEach {
                items += "${it.name}  (${it.calories.toInt()} kcal)"
                sources += it
            }
        }

        if (items.isEmpty()) {
            Toast.makeText(this, "No favorites or recents yet", Toast.LENGTH_SHORT).show()
            return
        }

        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, items)
        AlertDialog.Builder(this)
            .setTitle("Pick saved food")
            .setAdapter(adapter) { dialog, which ->
                val picked = sources[which]
                if (picked.id == -2L) return@setAdapter // ignore header rows
                onPick(picked)
                dialog.dismiss()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}








