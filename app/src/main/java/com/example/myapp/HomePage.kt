package com.example.myapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class HomePage : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.design_home_page)
//        enableEdgeToEdge()

        val shorthand = findViewById<Button>(R.id.shrthand)
        shorthand.setOnClickListener { v ->
            val nextPage = Intent(v.context, ShortHand::class.java)
            startActivity(nextPage)

        }
        val machine = findViewById<Button>(R.id.machshrthand)
        machine.setOnClickListener { v ->
            val nextPage = Intent(v.context, MachineShorthand::class.java)
            startActivity(nextPage)
        }

        val logout = findViewById<ImageButton>(R.id.logoutbutton)
        logout.setOnClickListener { v ->

            val choice = AlertDialog.Builder(this,R.style.CustomAlertDialog)
            choice.setTitle("Logout")
            choice.setMessage("Are you sure you want to logout?")

            choice.setPositiveButton("Yes") { dialog, _ ->
                val nextPage = Intent(v.context, LoginPage::class.java)
                startActivity(nextPage)
                dialog.dismiss()
                finish()
            }
            choice.setNegativeButton("No") { dialog, _ ->
                dialog.dismiss()
            }
            choice.create().show()
        }
    }
}