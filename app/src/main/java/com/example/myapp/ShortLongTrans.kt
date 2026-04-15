package com.example.myapp

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentTransaction
import com.google.android.material.bottomnavigation.BottomNavigationView

class ShortLongTrans : AppCompatActivity() {
    lateinit var bottomnav:BottomNavigationView
    lateinit var fragmentManager:FragmentManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.design_short_long_trans)
//        enableEdgeToEdge()

        bottomnav = findViewById(R.id.ShortLongMenuNav)
        replaceFragment(fragment_shortlong_scanner())
        bottomnav.setOnItemSelectedListener { item ->
            when(item.itemId){
                R.id.shortlongscan -> replaceFragment(fragment_shortlong_scanner())
                R.id.draw -> replaceFragment(fragment_shortlong_strokes())
            }
            true
        }
        val gotoShorthandHome = findViewById<ImageButton>(R.id.backtoShorthandHome)
        gotoShorthandHome.setOnClickListener { v ->
            val nextPage = Intent(v.context, ShorthandTranslator::class.java)
            startActivity(nextPage)
        }
    }
    private fun replaceFragment(fragment:Fragment){
        fragmentManager = supportFragmentManager
        val fragmentTransaction: FragmentTransaction = fragmentManager.beginTransaction()
        fragmentTransaction.replace(R.id.fragmentContainer, fragment)
        fragmentTransaction.commit()
    }
}