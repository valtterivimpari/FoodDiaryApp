package com.example.fooddiaryapp

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.CalendarView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.fooddiaryapp.data.Food
import com.example.fooddiaryapp.data.FoodDatabaseHelper
import com.example.fooddiaryapp.ui.theme.FoodDiaryAppTheme
import java.text.SimpleDateFormat
import java.util.*
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarResult
import kotlinx.coroutines.launch


fun getTodayDate(): String {
    return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FoodDiaryAppTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    CalendarScreen()
                }
            }
        }
    }
}

@SuppressLint("ResourceAsColor", "ResourceType")
@Composable
fun CalendarScreen() {
    val context = LocalContext.current
    val dbHelper = remember { FoodDatabaseHelper(context) }

    var selectedDate by remember { mutableStateOf(getTodayDate()) }
    var foodEntries by remember { mutableStateOf(emptyList<Food>()) }
    var refreshKey by remember { mutableStateOf(0) } // bump to recompute weekly totals on resume/deletes
    // NEW: snackbar + scope + a single pending delete
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var pendingDelete by remember { mutableStateOf<Food?>(null) }

    fun refreshEntries() {
        foodEntries = dbHelper.getFoodsByDate(selectedDate)
        refreshKey++ // trigger weekly recomputation
    }

    // Refresh whenever date changes
    LaunchedEffect(selectedDate) { refreshEntries() }

    // Also refresh when the screen resumes (e.g., coming back from Add/Meals)
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                refreshEntries()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Daily total for the selected day
    val totalCalories by remember(foodEntries) {
        mutableStateOf(foodEntries.sumOf { it.calories }.toInt())
    }

    // yyyy-MM-dd -> d.M.yyyy (e.g., 2025-08-25 -> 25.8.2025)
    fun formatDisplayDate(date: String): String {
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val formatter = SimpleDateFormat("d.M.yyyy", Locale.getDefault())
            parser.parse(date)?.let { formatter.format(it) } ?: date
        } catch (_: Exception) { date }
    }

    // --- Helpers for weekly range (Mon–Sun) in yyyy-MM-dd ---
    fun weekBounds(dateStr: String): Pair<String, String> {
        val parser = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val base = parser.parse(dateStr) ?: Date()
        val cal = Calendar.getInstance().apply {
            firstDayOfWeek = Calendar.MONDAY
            time = base
        }
        // Move to Monday
        cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        val start = parser.format(cal.time)
        // Move to Sunday
        cal.add(Calendar.DAY_OF_MONTH, 6)
        val end = parser.format(cal.time)
        return start to end
    }

    fun datesBetween(start: String, end: String): List<String> {
        val parser = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val cal = Calendar.getInstance()
        val startDate = parser.parse(start) ?: return emptyList()
        val endDate = parser.parse(end) ?: return emptyList()
        cal.time = startDate
        val out = mutableListOf<String>()
        while (!cal.time.after(endDate)) {
            out += parser.format(cal.time)
            cal.add(Calendar.DAY_OF_MONTH, 1)
        }
        return out
    }

    // Weekly total (recompute when date changes or when refreshKey bumps)
    val weeklyTotalCalories by remember(selectedDate, refreshKey) {
        mutableStateOf(run {
            val (weekStart, weekEnd) = weekBounds(selectedDate)
            datesBetween(weekStart, weekEnd).sumOf { day ->
                dbHelper.getFoodsByDate(day).sumOf { it.calories }
            }.toInt()
        })
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    val intent = Intent(context, MealsActivity::class.java)
                    context.startActivity(intent)
                }
            ) { Icon(Icons.Filled.Add, contentDescription = "Add") }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            AndroidView(
                factory = {
                    val view = LayoutInflater.from(context)
                        .inflate(R.layout.calendar_view, null, false) as CalendarView

                    view.setDate(System.currentTimeMillis(), false, true)
                    view.setOnDateChangeListener { _, year, month, dayOfMonth ->
                        selectedDate = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth)
                    }

                    val blue = ContextCompat.getColor(context, R.color.light_blue)
                    view.setSelectedWeekBackgroundColor(blue)
                    view.setSelectedDateVerticalBar(blue)
                    view
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            )

            // Daily total card
            val displayDate = formatDisplayDate(selectedDate)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Total calories for $displayDate",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "$totalCalories cal",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Weekly total card (Mon–Sun)
            run {
                val (weekStart, weekEnd) = weekBounds(selectedDate)
                val displayRange = "${formatDisplayDate(weekStart)} – ${formatDisplayDate(weekEnd)}"
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Weekly total ($displayRange)",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "$weeklyTotalCalories cal",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            Button(
                onClick = {
                    val intent = Intent(context, com.example.fooddiaryapp.ui.GoalsActivity::class.java)
                    context.startActivity(intent)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            ) {
                Text("Edit daily goals")
            }

            Button(
                onClick = {
                    val intent = Intent(context, com.example.fooddiaryapp.ui.WaterActivity::class.java)
                    context.startActivity(intent)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            ) {
                Text("Track water")
            }


            Button(
                onClick = {
                    val intent = Intent(
                        context,
                        com.example.fooddiaryapp.ui.WeeklyStatsActivity::class.java
                    ).putExtra("date", selectedDate)   // pass selected date
                    context.startActivity(intent)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            ) {
                Text("View weekly stats")
            }


            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(foodEntries) { food ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable {
                                val intent = Intent(context, EditFoodActivity::class.java)
                                intent.putExtra("foodId", food.id)
                                context.startActivity(intent)
                            },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "- ${food.name} (${food.meal}): ${food.calories.toInt()} cal",
                            fontSize = 16.sp,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = {
                                // If there was a previous pending delete, commit it now
                                pendingDelete?.let { dbHelper.deleteFood(it.id) }
                                pendingDelete = null

                                // Optimistically remove from UI
                                val deleted = food
                                foodEntries = foodEntries.filter { it.id != deleted.id }
                                pendingDelete = deleted

                                // Show snackbar with UNDO
                                scope.launch {
                                    val result = snackbarHostState.showSnackbar(
                                        message = "Item deleted",
                                        actionLabel = "UNDO",
                                        withDismissAction = true,
                                        duration = SnackbarDuration.Short
                                    )
                                    if (result == SnackbarResult.ActionPerformed) {
                                        // Restore to UI (no DB change since we hadn't deleted it)
                                        foodEntries = listOf(deleted) + foodEntries
                                        pendingDelete = null
                                    } else {
                                        // Commit delete to DB
                                        dbHelper.deleteFood(deleted.id)
                                        pendingDelete = null
                                    }
                                }
                            }
                        ) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete")
                        }

                    }
                }

                if (foodEntries.isEmpty()) {
                    item { Text("No entries for this date.", fontSize = 16.sp) }
                }
            }
        }
    }
}





