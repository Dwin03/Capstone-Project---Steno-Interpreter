package com.example.myapp

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity

class ShorthandLevels : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.design_shorthand_levels)
//        enableEdgeToEdge()

        val goToShorthandHome = findViewById<ImageButton>(R.id.backToShorthandHomeButton)
        goToShorthandHome.setOnClickListener {
            val nextPage = Intent(this, ShortHand::class.java)
            startActivity(nextPage)
        }

        val levels = listOf(
            R.id.lvl1, R.id.lvl2, R.id.lvl3, R.id.lvl4,
            R.id.lvl5, R.id.lvl6, R.id.lvl7, R.id.lvl8,
            R.id.lvl9, R.id.lvl10
        )

        for (i in levels.indices) {
            findViewById<ImageView>(levels[i]).setOnClickListener {
                val nextPage = Intent(this, ShorthandStrokes::class.java).apply {
                    putExtra("level", i + 1)
                }
                startActivity(nextPage)
            }
        }
    }
}
