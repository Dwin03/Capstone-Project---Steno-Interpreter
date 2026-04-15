package com.example.myapp

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

class LoadingPage : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.design_loading_page)
//        enableEdgeToEdge()
        val handler = window.decorView
        handler.postDelayed({
            val nextPage = Intent(this@LoadingPage, LoginPage::class.java)
            startActivity(nextPage)
        }, 3000)
    }
}