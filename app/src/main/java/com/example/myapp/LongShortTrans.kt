package com.example.myapp

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentTransaction
import com.google.android.material.bottomnavigation.BottomNavigationView

class LongShortTrans : AppCompatActivity() {
    lateinit var bottomnav: BottomNavigationView
    lateinit var fragmentManager: FragmentManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.design_long_short_trans)

        bottomnav = findViewById(R.id.LongShortMenuNav)
        // Initially show the scanner fragment
        replaceFragment(fragment_longshort_scanner())

        bottomnav.setOnItemSelectedListener { item ->
            when(item.itemId) {
                R.id.longshortscan -> replaceFragment(fragment_longshort_scanner())
                R.id.speak -> replaceFragment(fragment_longshort_speech())
            }
            true
        }

        val gotoShorthandHome = findViewById<ImageButton>(R.id.backtoShorthandHome)
        gotoShorthandHome.setOnClickListener { v ->
            val nextPage = Intent(v.context, ShorthandTranslator::class.java)
            startActivity(nextPage)
        }
    }

    // Helper method to instantiate the scanner fragment
    /*private fun fragmentlongshortscanner(): Fragment {
        // Replace 'FragmentLongShortScanner' with the actual class name of your scanner fragment.
        return fragment_longshort_scanner()
    }*/

    // No recursive method is needed for the speech fragment.
    // Instead, instantiate it directly in the navigation listener:
    // For example:
    // private fun getFragmentLongShortSpeech(): Fragment {
    //     return FragmentLongShortSpeech()
    // }

    // Fragment replacement method
    private fun replaceFragment(fragment: Fragment) {
        fragmentManager = supportFragmentManager
        val fragmentTransaction: FragmentTransaction = fragmentManager.beginTransaction()
        fragmentTransaction.replace(R.id.fragmentContainer, fragment)
        fragmentTransaction.commit() // You can use commitAllowingStateLoss() if necessary.
    }
}
