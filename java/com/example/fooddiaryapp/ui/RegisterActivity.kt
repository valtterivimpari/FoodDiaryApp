package com.example.fooddiaryapp.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.fooddiaryapp.R
import com.example.fooddiaryapp.data.UserDatabaseHelper
import com.example.fooddiaryapp.ui.LoginActivity

class RegisterActivity : AppCompatActivity() {

    private lateinit var dbHelper: UserDatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        dbHelper = UserDatabaseHelper(this)

        val usernameEt = findViewById<EditText>(R.id.editTextUsername)
        val passwordEt = findViewById<EditText>(R.id.editTextPassword)
        val registerBtn = findViewById<Button>(R.id.buttonRegister)

        registerBtn.setOnClickListener {
            val username = usernameEt.text.toString().trim()
            val password = passwordEt.text.toString().trim()

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill in both fields", Toast.LENGTH_SHORT).show()
            } else {
                val result = dbHelper.addUser(username, password)
                if (result == -1L) {
                    Toast.makeText(this, "Registration failed: username taken", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Registered successfully!", Toast.LENGTH_SHORT).show()
                    // Go back to login
                    val intent = Intent(this, LoginActivity::class.java)
                    startActivity(intent)
                    finish()
                }
            }
        }
    }
}