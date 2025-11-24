package com.example.fooddiaryapp.ui

import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.fooddiaryapp.R
import com.example.fooddiaryapp.data.FoodDatabaseHelper
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class WeeklyStatsActivity : AppCompatActivity() {

    private lateinit var db: FoodDatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_weekly_stats)

        db = FoodDatabaseHelper(this)

        val selectedDate = intent.getStringExtra("date") ?: today()

        val (weekStart, weekEnd) = weekBounds(selectedDate)
        val days = datesBetween(weekStart, weekEnd)

        // compute daily totals
        data class DayStat(val date: String, val totalCalories: Int)

        val dayStats = days.map { dateStr ->
            val totalKcal = db.getFoodsByDate(dateStr)
                .sumOf { it.calories }
                .toInt()
            DayStat(dateStr, totalKcal)
        }

        val tvRange = findViewById<TextView>(R.id.tvWeekRange)
        val tvTotal = findViewById<TextView>(R.id.tvWeekTotal)
        val tvAverage = findViewById<TextView>(R.id.tvWeekAverage)
        val containerDaily = findViewById<LinearLayout>(R.id.containerDailyStats)

        // header texts
        tvRange.text =
            "${formatDisplayDate(weekStart)} – ${formatDisplayDate(weekEnd)}"

        val weekTotal = dayStats.sumOf { it.totalCalories }
        val avg = if (dayStats.isNotEmpty()) weekTotal / dayStats.size else 0

        tvTotal.text = "Total: $weekTotal kcal"
        tvAverage.text = "Average per day: $avg kcal"

        // populate daily list
        containerDaily.removeAllViews()

        if (dayStats.all { it.totalCalories == 0 }) {
            val tvEmpty = TextView(this).apply {
                text = "No entries for this week yet."
                textSize = 16f
            }
            containerDaily.addView(tvEmpty)
        } else {
            dayStats.forEach { stat ->
                val row = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    val lp = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                    lp.topMargin = dp(4)
                    layoutParams = lp
                }

                val tvDate = TextView(this).apply {
                    text = formatDisplayDate(stat.date)
                    textSize = 16f
                    layoutParams = LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1f
                    )
                }

                val tvKcal = TextView(this).apply {
                    text = "${stat.totalCalories} kcal"
                    textSize = 16f
                }

                row.addView(tvDate)
                row.addView(tvKcal)
                containerDaily.addView(row)
            }
        }
    }

    // --- Helpers --------------------------------------------------------

    private fun today(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    /** yyyy-MM-dd -> d.M.yyyy */
    private fun formatDisplayDate(date: String): String {
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val formatter = SimpleDateFormat("d.M.yyyy", Locale.getDefault())
            parser.parse(date)?.let { formatter.format(it) } ?: date
        } catch (_: Exception) {
            date
        }
    }

    /** For a given date string, return Monday–Sunday bounds in yyyy-MM-dd */
    private fun weekBounds(dateStr: String): Pair<String, String> {
        val parser = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val base = parser.parse(dateStr) ?: Date()
        val cal = Calendar.getInstance().apply {
            firstDayOfWeek = Calendar.MONDAY
            time = base
        }
        // move to Monday
        cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        val start = parser.format(cal.time)
        // move to Sunday
        cal.add(Calendar.DAY_OF_MONTH, 6)
        val end = parser.format(cal.time)
        return start to end
    }

    /** List of dates between start and end inclusive, in yyyy-MM-dd. */
    private fun datesBetween(start: String, end: String): List<String> {
        val parser = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val out = mutableListOf<String>()
        val cal = Calendar.getInstance()

        val startDate = parser.parse(start) ?: return emptyList()
        val endDate = parser.parse(end) ?: return emptyList()

        cal.time = startDate
        while (!cal.time.after(endDate)) {
            out += parser.format(cal.time)
            cal.add(Calendar.DAY_OF_MONTH, 1)
        }
        return out
    }

    private fun dp(value: Int): Int {
        val scale = resources.displayMetrics.density
        return (value * scale + 0.5f).toInt()
    }
}
