package com.example.myapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity

class ShortHand : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.design_short_hand)
//        enableEdgeToEdge()

        val returnHome = findViewById<ImageButton>(R.id.backToHomeButton)
        returnHome.setOnClickListener { v ->
            val nextPage = Intent(v.context, HomePage::class.java)
            startActivity(nextPage)
        }

        val goToTutorial = findViewById<Button>(R.id.tutorBtn)
        goToTutorial.setOnClickListener { v ->
            val nextPage = Intent(v.context, ShorthandLevels::class.java)
            startActivity(nextPage)
        }

        val gototranslator = findViewById<Button>(R.id.transBtn)
        gototranslator.setOnClickListener { v ->
            val nextPage = Intent(v.context, ShorthandTranslator::class.java)
            startActivity(nextPage)
        }
    }
}