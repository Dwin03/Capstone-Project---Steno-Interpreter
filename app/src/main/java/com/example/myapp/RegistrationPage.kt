package com.example.myapp

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import android.widget.Button
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import java.security.MessageDigest

// Create's Table on Firebase
data class user_accounts(
    val student_id: String? = null,
    val last_name: String? = null,
    val first_name: String? = null,
    val middle_initial: String? = null,
    val yearlvl_and_section: String? = null,
    val email: String? = null,
    val username: String? = null,
    val password: String? = null
) {
    val status: String? = null
}

class RegistrationPage : AppCompatActivity() {
    private lateinit var firebaseDatabase: FirebaseDatabase
    private lateinit var databaseReference: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.design_registration_page)
//        enableEdgeToEdge()

        firebaseDatabase = FirebaseDatabase.getInstance()
        databaseReference = firebaseDatabase.getReference("user_accounts")

        val userValRef = databaseReference.child("Students")

        // Value finder
        val lname = findViewById<TextInputEditText>(R.id.lnameHolder)
        val fname = findViewById<TextInputEditText>(R.id.fnameHolder)
        val mi = findViewById<TextInputEditText>(R.id.miHolder)
        val schoolId = findViewById<TextInputEditText>(R.id.schoolIdHolder)
        val yrLvlSec = findViewById<TextInputEditText>(R.id.yearLvlSecHolder)
        val regEmail = findViewById<TextInputEditText>(R.id.regEmailHolder)
        val username = findViewById<TextInputEditText>(R.id.usernameHolder)
        val regPass = findViewById<TextInputEditText>(R.id.regPassHolder)
        val confirmPass = findViewById<TextInputEditText>(R.id.confirmPassHolder)

        val requiredFields = listOf(
            findViewById<TextInputLayout>(R.id.textInputLayoutLname),
            findViewById<TextInputLayout>(R.id.textInputLayoutFname),
            findViewById<TextInputLayout>(R.id.textInputLayoutSchoolId),
            findViewById<TextInputLayout>(R.id.textInputLayoutYearAndSec),
            findViewById<TextInputLayout>(R.id.textInputLayoutRegEmail),
            findViewById<TextInputLayout>(R.id.textInputLayoutUsername),
            findViewById<TextInputLayout>(R.id.textInputLayoutPassword),
            findViewById<TextInputLayout>(R.id.textInputLayoutConfirmPass)
        )
        markRequiredFields(*requiredFields.toTypedArray())
        val backToLogin = findViewById<ImageButton>(R.id.backToLoginButton)
        backToLogin.setOnClickListener { v ->
            val nextPage = Intent(v.context, LoginPage::class.java)
            startActivity(nextPage)
        }

        val register = findViewById<Button>(R.id.regButton)
        register.setOnClickListener { v ->

            val password = regPass.text.toString()
            val confirmPassword = confirmPass.text.toString()

            val data = user_accounts(
                schoolId.text.toString(),
                lname.text.toString(),
                fname.text.toString(),
                mi.text.toString(),
                yrLvlSec.text.toString(),
                regEmail.text.toString(),
                username.text.toString(),
                hashPassword(password)
            )

            // Conditions
            if (lname.isEmpty() || fname.isEmpty() || schoolId.isEmpty() || yrLvlSec.isEmpty() || regEmail.isEmpty() || username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                Toast.makeText(this, " Please fill in all required fields!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val email = regEmail.text.toString()
            if (!validGmail(email)) {
                Toast.makeText(this, "Invalid Email!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password != confirmPassword) {
                Toast.makeText(this, "Passwords do not match!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Sets the username as subtitle for the user's data and Inserting data to Firebase
            userValRef.child(username.text.toString()).setValue(data, object : DatabaseReference.CompletionListener {
                override fun onComplete(error: DatabaseError?, ref: DatabaseReference) {
                    if (error != null) {
                        Toast.makeText(this@RegistrationPage, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
                    }
                    else {
                        val register = AlertDialog.Builder(this@RegistrationPage, R.style.CustomAlertDialog)
                        register.setTitle("Registered Successfully!")
                        register.setMessage("Registration complete, you will be directed to the login page.")

                        register.setPositiveButton("Okay") { dialog, _ ->
                            val nextPage = Intent(v.context, LoginPage::class.java)
                            startActivity(nextPage)
                            dialog.dismiss()

                        }
                        register.create().show()

//                        Toast.makeText(this@RegistrationPage, "Registered Successfully!", Toast.LENGTH_SHORT).show()
//                        val nextPage = Intent(v.context, HomePage::class.java)
//                        startActivity(nextPage)
                    }
                }
            })
        }
    }
    // Hashing PAssword
    private fun hashPassword(password: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(password.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
    // Verifies if the Email inserted ends with @gmail.com and don't only contain @gmail.com
    private fun validGmail(email: String): Boolean {
        return email.endsWith("@gmail.com") && email.substringBefore("@gmail.com").isNotEmpty()
    }
    // Places required sign (*) in front of the hints name in TextinputEditText
    private fun markRequiredFields(vararg textInputLayouts: TextInputLayout) {
        for (textInputLayout in textInputLayouts) {
            val hint = textInputLayout.hint?.toString() ?: ""
            val asterisk = " *"

            val spannableString = SpannableString("$hint$asterisk").apply {
                setSpan(ForegroundColorSpan(Color.RED), hint.length, hint.length + asterisk.length, 0)
            }

            textInputLayout.hint = spannableString
        }
    }
    // To use isEmpty Function
    private fun TextInputEditText.isEmpty(): Boolean {
        return this.text.toString().isEmpty()
    }
}
