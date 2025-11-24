package com.example.fooddiaryapp.ui

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.fooddiaryapp.GoalsPrefs
import com.example.fooddiaryapp.R
import com.example.fooddiaryapp.data.WaterDatabaseHelper
import com.google.android.material.progressindicator.CircularProgressIndicator
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

class WaterActivity : AppCompatActivity() {

    private lateinit var db: WaterDatabaseHelper

    private lateinit var tvSubtitle: TextView
    private lateinit var progressRing: CircularProgressIndicator
    private lateinit var tvSummary: TextView
    private lateinit var etGoal: EditText
    private lateinit var btnSaveGoal: Button
    private lateinit var btnAdd250: Button
    private lateinit var btnAdd500: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_water)

        db = WaterDatabaseHelper(this)

        tvSubtitle = findViewById(R.id.tvWaterSubtitle)
        progressRing = findViewById(R.id.circularWaterProgress)
        tvSummary = findViewById(R.id.tvWaterSummary)
        etGoal = findViewById(R.id.etWaterGoal)
        btnSaveGoal = findViewById(R.id.btnSaveWaterGoal)
        btnAdd250 = findViewById(R.id.btnAdd250)
        btnAdd500 = findViewById(R.id.btnAdd500)

        tvSubtitle.text = "Today (${todayDisplay()})"

        // Prefill goal
        val goalMl = GoalsPrefs.getWater(this)
        etGoal.setText(goalMl.toString())
        progressRing.max = goalMl.coerceAtLeast(1)

        updateUi()

        btnAdd250.setOnClickListener {
            db.addIntake(250)
            updateUi()
        }

        btnAdd500.setOnClickListener {
            db.addIntake(500)
            updateUi()
        }

        btnSaveGoal.setOnClickListener {
            val newGoal = etGoal.text.toString().toIntOrNull() ?: 0
            if (newGoal <= 0) {
                Toast.makeText(this, "Please enter a positive goal", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            GoalsPrefs.setWater(this, newGoal)
            progressRing.max = newGoal
            updateUi()
            Toast.makeText(this, "Water goal saved", Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateUi() {
        val total = db.getTodayTotal()
        val goal = GoalsPrefs.getWater(this).coerceAtLeast(1)

        progressRing.max = goal
        progressRing.progress = total.coerceAtMost(goal)

        val pct = ((total.toDouble() / goal.toDouble()) * 100.0)
            .coerceIn(0.0, 999.9)
        val pctText = if (pct >= 100.0) "100%+" else "${(pct * 10).roundToInt() / 10.0}%"

        tvSummary.text = "$total / $goal ml ($pctText)"
    }

    private fun todayDisplay(): String {
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val fmt = SimpleDateFormat("d.M.yyyy", Locale.getDefault())
            val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            parser.parse(today)?.let { fmt.format(it) } ?: today
        } catch (_: Exception) {
            ""
        }
    }
}
