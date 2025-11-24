package com.example.fooddiaryapp.ui

import android.app.Activity
import android.os.Bundle
import android.view.KeyEvent
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.fooddiaryapp.R
import com.example.fooddiaryapp.net.OFFProduct
import com.example.fooddiaryapp.net.OFFSearchResponse
import com.example.fooddiaryapp.net.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class FoodSearchActivity : AppCompatActivity() {

    private lateinit var searchEt: EditText
    private lateinit var searchBtn: Button
    private lateinit var listView: ListView
    private lateinit var progress: ProgressBar

    private var results: List<OFFProduct> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_food_search)

        searchEt = findViewById(R.id.editTextSearch)
        searchBtn = findViewById(R.id.buttonDoSearch)
        listView = findViewById(R.id.listViewResults)
        progress = findViewById(R.id.progressBar)

        // Attach Android's built-in empty view
        listView.emptyView = findViewById(android.R.id.empty)

        // Search when the button is pressed
        searchBtn.setOnClickListener {
            val q = searchEt.text.toString().trim()
            performSearch(q)
        }

        // Search when the keyboard's search action is pressed
        searchEt.setOnEditorActionListener { _, actionId, event ->
            val isSearchAction = actionId == EditorInfo.IME_ACTION_SEARCH ||
                    (event?.keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN)
            if (isSearchAction) {
                performSearch(searchEt.text.toString().trim())
                true
            } else {
                false
            }
        }

        // When user taps an item, return its nutrients to AddFoodActivity
        listView.setOnItemClickListener { _, _, position, _ ->
            val p = results[position]
            val data = intent
                .putExtra("name", p.product_name ?: "")
                .putExtra("kcal_per_100g", p.nutriments?.energy_kcal_100g ?: 0f)
                .putExtra("fat_per_100g", p.nutriments?.fat_100g ?: 0f)
                .putExtra("carb_per_100g", p.nutriments?.carbohydrates_100g ?: 0f)
                .putExtra("sugar_per_100g", p.nutriments?.sugars_100g ?: 0f)
                .putExtra("prot_per_100g", p.nutriments?.proteins_100g ?: 0f)

            setResult(Activity.RESULT_OK, data)
            finish()
        }
    }

    private fun performSearch(query: String) {
        if (query.isEmpty()) {
            Toast.makeText(this, "Type something", Toast.LENGTH_SHORT).show()
            return
        }

        hideKeyboard()
        setLoading(true)

        RetrofitClient.off.search(terms = query).enqueue(object : Callback<OFFSearchResponse> {
            override fun onResponse(call: Call<OFFSearchResponse>, response: Response<OFFSearchResponse>) {
                setLoading(false)
                if (!response.isSuccessful) {
                    Toast.makeText(this@FoodSearchActivity, "HTTP ${response.code()}", Toast.LENGTH_LONG).show()
                    return
                }

                results = response.body()?.products.orEmpty().filter { !it.product_name.isNullOrBlank() }

                // If no results, empty view will show automatically
                val names = results.map { it.product_name ?: "(no name)" }
                listView.adapter = ArrayAdapter(
                    this@FoodSearchActivity,
                    android.R.layout.simple_list_item_1,
                    names
                )
            }

            override fun onFailure(call: Call<OFFSearchResponse>, t: Throwable) {
                setLoading(false)
                Toast.makeText(this@FoodSearchActivity, "Failed: ${t.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        })
    }

    private fun setLoading(loading: Boolean) {
        progress.visibility = if (loading) android.view.View.VISIBLE else android.view.View.GONE
        searchBtn.isEnabled = !loading
    }

    private fun hideKeyboard() {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(searchEt.windowToken, 0)
    }
}
