package com.example.myapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.FrameLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import java.security.MessageDigest

class LoginPage : AppCompatActivity() {

    private lateinit var database: FirebaseDatabase
    private lateinit var userRef: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.design_login_page)
//        enableEdgeToEdge()

        database = FirebaseDatabase.getInstance()
        userRef = database.getReference("user_accounts").child("Students")

        val createAcc = findViewById<TextView>(R.id.newAccount)
        createAcc.setOnClickListener { v ->
            val nextPage = Intent(v.context, RegistrationPage::class.java)
            startActivity(nextPage)
        }

        val adminAuth = findViewById<FrameLayout>(R.id.loginIconPic)
        adminAuth.setOnClickListener { v ->
            val nextPage = Intent(v.context, HomePage::class.java)
            Toast.makeText(this@LoginPage, "Welcome Admin!", Toast.LENGTH_SHORT).show()
            startActivity((nextPage))
        }

        val login = findViewById<Button>(R.id.Login)
        val emailLayout = findViewById<TextInputLayout>(R.id.textInputLayoutEmail)
        val emailInput = findViewById<TextInputEditText>(R.id.logEmail)
        val passwordLayout = findViewById<TextInputLayout>(R.id.textInputLayoutPassword)
        val passwordInput = findViewById<TextInputEditText>(R.id.logPassword)

        emailInput.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                emailLayout.boxStrokeColor = ContextCompat.getColor(this, android.R.color.transparent)
            }
            else {
                ContextCompat.getColor(this, R.color.black)
            }
        }

        passwordInput.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                passwordLayout.boxStrokeColor = ContextCompat.getColor(this, android.R.color.transparent)
            }
            else {
                ContextCompat.getColor(this, R.color.black)
            }
        }

        login.setOnClickListener { v ->
            val email = emailInput.text.toString()
            val password = passwordInput.text.toString()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill in all fields!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Fetch email on Firebase
            userRef.orderByChild("email").equalTo(email).addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (snapshot.exists()) {
                        for (userSnapshot in snapshot.children) {
                            val userData = userSnapshot.getValue(user_accounts::class.java)
                            if (userData != null) {
                                // Hash checker
                                if (userData.password == hashPassword(password)) {
                                    // Check the status
                                    when (userData.status) {
                                        "approved" -> {
                                            Toast.makeText(this@LoginPage, "Login Successful! Welcome ${userData.username}", Toast.LENGTH_SHORT).show()
                                            val nextPage = Intent(v.context, HomePage::class.java)
                                            startActivity(nextPage)
                                        }
                                        "rejected" -> {
                                            Toast.makeText(this@LoginPage, "Your account has been rejected!", Toast.LENGTH_SHORT).show()
                                        }
                                        else -> {
                                            Toast.makeText(this@LoginPage, "Your account is pending approval. Please wait.", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                    return
                                }
                                else {
                                    Toast.makeText(this@LoginPage, "Invalid Password!", Toast.LENGTH_SHORT).show()
                                    return
                                }
                            }
                        }
                    }
                    Toast.makeText(this@LoginPage, "Invalid Email!", Toast.LENGTH_SHORT).show()
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(this@LoginPage, "Failed to fetch user data!", Toast.LENGTH_SHORT).show()
                }
            })
        }
    }

    private fun hashPassword(password: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(password.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
