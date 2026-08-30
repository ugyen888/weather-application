package com.example.weatherapllication

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class RegisterActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        auth = FirebaseAuth.getInstance()

        val email = findViewById<EditText>(R.id.registerEmailEditText)
        val password = findViewById<EditText>(R.id.registerPasswordEditText)
        val confirmPassword =
            findViewById<EditText>(R.id.confirmPasswordEditText)

        val registerButton =
            findViewById<Button>(R.id.registerAccountButton)
        val progressBar =
            findViewById<android.widget.ProgressBar>(R.id.registerProgressBar)

        registerButton.setOnClickListener {

            val emailText = email.text.toString().trim()
            val passwordText = password.text.toString()
            val confirmText = confirmPassword.text.toString()

            if (emailText.isEmpty() ||
                passwordText.isEmpty() ||
                confirmText.isEmpty()
            ) {
                Toast.makeText(
                    this,
                    "Please fill all fields",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            if (passwordText != confirmText) {
                Toast.makeText(
                    this,
                    "Passwords do not match",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            if (passwordText.length < 6) {
                Toast.makeText(
                    this,
                    "Password must be at least 6 characters",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            registerButton.isEnabled = false
            progressBar.visibility = android.view.View.VISIBLE

            auth.createUserWithEmailAndPassword(
                emailText,
                passwordText
            ).addOnCompleteListener { task ->

                registerButton.isEnabled = true
                progressBar.visibility = android.view.View.GONE

                if (task.isSuccessful) {

                    Toast.makeText(
                        this,
                        "Registration successful",
                        Toast.LENGTH_SHORT
                    ).show()

                    finish()

                } else {

                    Toast.makeText(
                        this,
                        "Registration failed: ${task.exception?.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }
}