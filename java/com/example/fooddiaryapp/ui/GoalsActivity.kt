package com.example.fooddiaryapp.ui

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.fooddiaryapp.GoalsPrefs
import com.example.fooddiaryapp.R
import com.example.fooddiaryapp.data.FoodDatabaseHelper
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

class GoalsActivity : AppCompatActivity() {

    private lateinit var etCal: EditText
    private lateinit var etProt: EditText
    private lateinit var etCarb: EditText
    private lateinit var etFat: EditText
    private lateinit var etSugar: EditText

    private lateinit var tvCalPct: TextView
    private lateinit var tvProtPct: TextView
    private lateinit var tvCarbPct: TextView
    private lateinit var tvFatPct: TextView
    private lateinit var tvSugarPct: TextView

    private lateinit var db: FoodDatabaseHelper

    // Today in DB format yyyy-MM-dd
    private fun today(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_goals)

        db = FoodDatabaseHelper(this)

        etCal   = findViewById(R.id.etGoalCalories)
        etProt  = findViewById(R.id.etGoalProtein)
        etCarb  = findViewById(R.id.etGoalCarbs)
        etFat   = findViewById(R.id.etGoalFat)
        etSugar = findViewById(R.id.etGoalSugar)

        tvCalPct   = findViewById(R.id.tvCalorieProgress)
        tvProtPct  = findViewById(R.id.tvProteinProgress)
        tvCarbPct  = findViewById(R.id.tvCarbProgress)
        tvFatPct   = findViewById(R.id.tvFatProgress)
        tvSugarPct = findViewById(R.id.tvSugarProgress)

        val btnSave = findViewById<Button>(R.id.btnSaveGoals)

        // Prefill current goals
        etCal.setText(GoalsPrefs.getCalories(this).toString())
        etProt.setText(GoalsPrefs.getProtein(this).toString())
        etCarb.setText(GoalsPrefs.getCarbs(this).toString())
        etFat.setText(GoalsPrefs.getFat(this).toString())
        etSugar.setText(GoalsPrefs.getSugar(this).toString())

        // Initial progress for today
        updateProgressTexts()

        // Recalculate percentages live when user edits any goal field
        val watcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                updateProgressTexts()
            }
            override fun afterTextChanged(s: Editable?) {}
        }
        etCal.addTextChangedListener(watcher)
        etProt.addTextChangedListener(watcher)
        etCarb.addTextChangedListener(watcher)
        etFat.addTextChangedListener(watcher)
        etSugar.addTextChangedListener(watcher)

        btnSave.setOnClickListener {
            val cal  = etCal.text.toString().toIntOrNull() ?: 0
            val prot = etProt.text.toString().toIntOrNull() ?: 0
            val carb = etCarb.text.toString().toIntOrNull() ?: 0
            val fat  = etFat.text.toString().toIntOrNull() ?: 0
            val sug  = etSugar.text.toString().toIntOrNull() ?: 0

            GoalsPrefs.setAll(this, cal, prot, carb, fat, sug)
            Toast.makeText(this, "Goals saved", Toast.LENGTH_SHORT).show()
            // Refresh percentages with saved values (in case user entered 0 etc.)
            updateProgressTexts()
        }
    }

    private fun updateProgressTexts() {
        // Totals for TODAY from DB
        val foodsToday = db.getFoodsByDate(today())

        val kcalToday  = foodsToday.sumOf { it.calories }.toDouble()
        val protToday  = foodsToday.sumOf { it.protein }.toDouble()
        val carbToday  = foodsToday.sumOf { it.carbs }.toDouble()
        val fatToday   = foodsToday.sumOf { it.fat }.toDouble()
        val sugarToday = foodsToday.sumOf { it.sugar }.toDouble()

        val goalCal  = etCal.text.toString().toDoubleOrNull() ?: 0.0
        val goalProt = etProt.text.toString().toDoubleOrNull() ?: 0.0
        val goalCarb = etCarb.text.toString().toDoubleOrNull() ?: 0.0
        val goalFat  = etFat.text.toString().toDoubleOrNull() ?: 0.0
        val goalSug  = etSugar.text.toString().toDoubleOrNull() ?: 0.0

        tvCalPct.text   = progressLine(kcalToday, goalCal, "calories", "kcal")
        tvProtPct.text  = progressLine(protToday, goalProt, "protein", "g")
        tvCarbPct.text  = progressLine(carbToday, goalCarb, "carbs", "g")
        tvFatPct.text   = progressLine(fatToday, goalFat, "fat", "g")
        tvSugarPct.text = progressLine(sugarToday, goalSug, "sugar", "g")
    }

    private fun progressLine(consumed: Double, goal: Double, label: String, unit: String): String {
        if (goal <= 0.0) return "Goal for $label not set"
        val pct = ((consumed / goal) * 100.0).coerceIn(0.0, 999.9)
        val pctText = if (pct >= 100.0) "100%+" else "${(pct * 10).roundToInt() / 10.0}%"
        val consumedInt = if (unit == "kcal") consumed.roundToInt() else consumed.roundToInt()
        return "$pctText of daily $label consumed (${consumedInt} $unit / ${goal.roundToInt()} $unit)"
    }
}

