package com.example.fooddiaryapp.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.fooddiaryapp.MainActivity
import com.example.fooddiaryapp.R
import com.example.fooddiaryapp.data.UserDatabaseHelper

class LoginActivity : AppCompatActivity() {

    private lateinit var dbHelper: UserDatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        dbHelper = UserDatabaseHelper(this)

        // New layout IDs
        val usernameEt = findViewById<EditText>(R.id.editTextUsername)
        val passwordEt = findViewById<EditText>(R.id.editTextPassword)
        val loginBtn = findViewById<Button>(R.id.buttonLogin)
        val registerText = findViewById<TextView>(R.id.tvRegister)

        // LOGIN BUTTON CLICK
        loginBtn.setOnClickListener {
            val username = usernameEt.text.toString().trim()
            val password = passwordEt.text.toString().trim()

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter username and password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val result = dbHelper.checkUser(username, password)
            if (result) {
                Toast.makeText(this, "Login successful!", Toast.LENGTH_SHORT).show()

                // Navigate to MainActivity (Compose calendar screen)
                val intent = Intent(this, MainActivity::class.java)
                startActivity(intent)
                finish()
            } else {
                Toast.makeText(this, "Invalid credentials", Toast.LENGTH_SHORT).show()
            }
        }

        // REGISTER NAVIGATION
        registerText.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }
}

