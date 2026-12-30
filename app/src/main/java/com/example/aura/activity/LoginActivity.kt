package com.example.aura.activity

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.aura.R

class LoginActivity : AppCompatActivity() {
    private lateinit var etPassword: EditText
    private lateinit var etUsername: EditText
    private lateinit var btnLogin: Button
    private lateinit var reg: TextView
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE)
        setContentView(R.layout.activity_main)
        etPassword = findViewById(R.id.etPassword)
        etUsername = findViewById(R.id.etUsername)
        btnLogin = findViewById(R.id.btnLogin)
        reg = findViewById(R.id.reg)

        reg.setOnClickListener {
            val intent = Intent(this@LoginActivity, RegisterActivity::class.java)
            startActivity(intent)
        }

        btnLogin.setOnClickListener {
            val username = etUsername.text.toString()
            val password = etPassword.text.toString()
            val registeredUsername = sharedPreferences.getString("USERNAME", null)
            val registeredPassword = sharedPreferences.getString("PASSWORD", null)

            if (username.isBlank() || password.isBlank()) {
                Toast.makeText(this, "Enter your email and password", Toast.LENGTH_SHORT).show()
            } else if (registeredUsername.isNullOrBlank() || registeredPassword.isNullOrBlank()) {
                Toast.makeText(this, "Register a demo account first", Toast.LENGTH_SHORT).show()
            } else if (username == registeredUsername && password == registeredPassword) {
                Toast.makeText(this, "Login Successful", Toast.LENGTH_SHORT).show()
                val intent = Intent(this@LoginActivity, NewActivity::class.java)
                startActivity(intent)
                finish()
            } else {
                Toast.makeText(this, "Email or password is incorrect", Toast.LENGTH_SHORT).show()
            }
        }
    }

}
