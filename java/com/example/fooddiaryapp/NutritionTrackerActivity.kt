package com.example.fooddiaryapp

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.fooddiaryapp.data.FoodDatabaseHelper

class NutritionTrackerActivity : AppCompatActivity() {

    private lateinit var dbHelper: FoodDatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_nutrition_tracker)

        dbHelper = FoodDatabaseHelper(this)

        findViewById<Button?>(R.id.btnEditGoals)?.setOnClickListener {
            startActivity(Intent(this, com.example.fooddiaryapp.ui.GoalsActivity::class.java))
        }

        loadAndDisplayTotals()
    }

    private fun loadAndDisplayTotals() {
        val allFoods = dbHelper.getAllFoods()

        var totalFat  = allFoods.sumByDouble { it.fat }
        var totalCarb = allFoods.sumByDouble { it.carbs }
        var totalSug  = allFoods.sumByDouble { it.sugar }
        var totalProt = allFoods.sumByDouble { it.protein }
        val totalKcal = allFoods.sumByDouble { it.calories }

        // preview extras (optional)
        intent?.let {
            totalFat  += it.getDoubleExtra("EXTRA_FAT", 0.0)
            totalProt += it.getDoubleExtra("EXTRA_PROTEIN", 0.0)
            totalCarb += it.getDoubleExtra("EXTRA_CARBS", 0.0)
            totalSug  += it.getDoubleExtra("EXTRA_SUGAR", 0.0)
        }

        // legend
        findViewById<TextView>(R.id.textFat).text   = "  Fat: %.1fg".format(totalFat)
        findViewById<TextView>(R.id.textCarbs).text = "  Carbohydrates: %.1fg".format(totalCarb)
        findViewById<TextView>(R.id.textSugar).text = "  Sugar: %.1fg".format(totalSug)
        findViewById<TextView>(R.id.textProt).text  = "  Protein: %.1fg".format(totalProt)

        // pie chart
        val values = listOf(totalFat.toFloat(), totalCarb.toFloat(), totalSug.toFloat(), totalProt.toFloat())
        val colors = listOf(
            Color.parseColor("#FFA500"), // fat
            Color.parseColor("#2196F3"), // carbs
            Color.parseColor("#9C27B0"), // sugar
            Color.parseColor("#4CAF50")  // protein
        )
        findViewById<PieChartView>(R.id.pieChartView).setData(values, colors)

        // goals
        val gCal  = GoalsPrefs.getCalories(this)
        val gPro  = GoalsPrefs.getProtein(this)
        val gCar  = GoalsPrefs.getCarbs(this)
        val gFat  = GoalsPrefs.getFat(this)
        val gSug  = GoalsPrefs.getSugar(this)

        findViewById<TextView>(R.id.textGoalCalories)?.text = "Calories: ${totalKcal.toInt()} / $gCal kcal"
        findViewById<TextView>(R.id.textGoalProtein)?.text  = "Protein: ${totalProt.toInt()} / $gPro g"
        findViewById<TextView>(R.id.textGoalCarbs)?.text    = "Carbs: ${totalCarb.toInt()} / $gCar g"
        findViewById<TextView>(R.id.textGoalFat)?.text      = "Fat: ${totalFat.toInt()} / $gFat g"
        findViewById<TextView>(R.id.textGoalSugar)?.text    = "Sugar: ${totalSug.toInt()} / $gSug g"

        findViewById<ProgressBar>(R.id.progCalories)?.apply { max = gCal.coerceAtLeast(1);  progress = totalKcal.toInt().coerceAtMost(max) }
        findViewById<ProgressBar>(R.id.progProtein )?.apply { max = gPro.coerceAtLeast(1);  progress = totalProt.toInt().coerceAtMost(max) }
        findViewById<ProgressBar>(R.id.progCarbs   )?.apply { max = gCar.coerceAtLeast(1);  progress = totalCarb.toInt().coerceAtMost(max) }
        findViewById<ProgressBar>(R.id.progFat     )?.apply { max = gFat.coerceAtLeast(1);  progress = totalFat.toInt().coerceAtMost(max) }
        findViewById<ProgressBar>(R.id.progSugar   )?.apply { max = gSug.coerceAtLeast(1);  progress = totalSug.toInt().coerceAtMost(max) }
    }
}




