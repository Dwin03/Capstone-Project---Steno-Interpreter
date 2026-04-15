package com.example.myapp

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity

class ShorthandTranslator : AppCompatActivity() {
    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.design_shorthand_translator)
//        enableEdgeToEdge()

        val returnShorthand = findViewById<ImageButton>(R.id.backtoShorthandButton)
        returnShorthand.setOnClickListener { v ->
            val nextPage = Intent(v.context, ShortHand::class.java)
            startActivity(nextPage)
        }

        val ShortLong = findViewById<Button>(R.id.shortlongbtn)
        ShortLong.setOnClickListener { v ->
            val nextPage = Intent(v.context, ShortLongTrans::class.java)
            startActivity(nextPage)
        }

        val LongShort = findViewById<Button>(R.id.longshortbtn)
        LongShort.setOnClickListener { v ->
            val nextPage = Intent(v.context, LongShortTrans::class.java)
            startActivity(nextPage)
        }
    }
}