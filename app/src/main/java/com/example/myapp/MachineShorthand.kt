package com.example.myapp

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import android.widget.Button
import android.widget.ImageButton
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.opencsv.CSVReader
import java.io.InputStreamReader

data class ShorthandEntry(val word: String, val key_combinations: String)

class MachineShorthand : AppCompatActivity() {

    private val shorthandEntries = mutableListOf<ShorthandEntry>()
    private var isHoldButtonPressed = false
    private val accumulatedText = StringBuilder()
    private var initialKeyPressed = false // Flag to track if an initial key was pressed

    @SuppressLint("ClickableViewAccessibility")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.design_machine_shorthand)
//        enableEdgeToEdge()

        loadCSVFromAssets()

        val instructions = findViewById<ImageButton>(R.id.machshortInfoButton)
        instructions.setOnClickListener { v ->

            val dialogView = layoutInflater.inflate(R.layout.vms_instructions, null)

            val showInstructions = AlertDialog.Builder(this, R.style.CustomAlertDialog)
//            showInstructions.setTitle("How to use the Virtual Machine Shorthand")
//            showInstructions.setMessage("Are you sure you want to logout?")
            showInstructions.setView(dialogView)
            showInstructions.setPositiveButton("Okay") { dialog, _ ->
                dialog.dismiss()
            }

            showInstructions.create().show()
//            showInstructions.show()
        }

        val returnHome = findViewById<ImageButton>(R.id.backToHomeButton)
        returnHome.setOnClickListener {
            val nextPage = Intent(this, HomePage::class.java)
            startActivity(nextPage)
        }

        val goToGuides = findViewById<Button>(R.id.vmsGuideBtn)
        goToGuides.setOnClickListener {
            val nextPage = Intent(this, MachShorthandGuides::class.java)
            startActivity(nextPage)
        }

        val showRes = findViewById<TextView>(R.id.showMachShortTrans)

        val holdButton = findViewById<Button>(R.id.holdButton)

        holdButton.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    isHoldButtonPressed = true
                    accumulatedText.clear()
                    initialKeyPressed = false // Reset the initial key flag
                }
                MotionEvent.ACTION_UP -> {
                    isHoldButtonPressed = false

                    val keyCombination = accumulatedText.toString()
                    if (keyCombination.isNotEmpty()) {
                        val resultWord = searchWordForCombination(keyCombination)

                        // Determine how to display the word based on initial key press
                        val displayWord = if (initialKeyPressed) {
                            capitalizeFirst(resultWord ?: keyCombination)
                        }
                        else {
                            resultWord?.lowercase() ?: keyCombination.lowercase()
                        }

                        showRes.append("\n$displayWord")
                        accumulatedText.clear() // Reset after displaying
                    }
                }
            }
            true
        }

        val buttonIds = listOf(
            R.id.leftS, R.id.leftT, R.id.leftP, R.id.leftH, R.id.star, R.id.rightF, R.id.rightP,
            R.id.rightL, R.id.rightT, R.id.rightD, R.id.leftK, R.id.leftW, R.id.leftR,
            R.id.rightR, R.id.rightB, R.id.rightG, R.id.rightS, R.id.rightZ, R.id.vowelA,
            R.id.vowelO, R.id.vowelE, R.id.vowelU
        )

        val initialKeys = listOf(
            R.id.leftS, R.id.leftT, R.id.leftP, R.id.leftH, R.id.leftK, R.id.leftW, R.id.leftR
        )

        val markKey = R.id.star

        for (buttonId in buttonIds) {
            val button = findViewById<Button>(buttonId)

            button.setOnTouchListener { _, event ->
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        if (buttonId == markKey) {
                            showRes.append("*")
                        }
                        else if (isHoldButtonPressed) {
                            accumulatedText.append(button.text.toString())

                            // Set the flag if an initial key is pressed
                            if (initialKeys.contains(buttonId)) {
                                initialKeyPressed = true
                            }
                        }
                        else {
                            val keyText = button.text.toString()
                            accumulatedText.append(keyText)

                            val resultWord = searchWordForCombination(accumulatedText.toString())
                            val displayWord = if (initialKeys.contains(buttonId)) {
                                capitalizeFirst(resultWord ?: keyText)
                            }
                            else {
                                resultWord ?: "*No match for the combination pressed*"
                            }

                            showRes.append("\n$displayWord")
                            accumulatedText.clear()
                        }
                    }
                }
                true
            }
        }

        val scrollView = findViewById<ScrollView>(R.id.scrollViewHolder)
        val textView = findViewById<TextView>(R.id.showMachShortTrans)

        // Autoscroll function
        scrollView.post {
            scrollView.fullScroll(ScrollView.FOCUS_DOWN) // Scroll to the bottom
        }

        // Continuously autoscroll
        val scrollSpeed = 10L // Adjust speed (lower value = faster scrolling)
        val autoScrollTask = object : Runnable {
            override fun run() {
                scrollView.smoothScrollBy(0, 5) // Scroll pixels by 5
                scrollView.postDelayed(this, scrollSpeed)
            }
        }

        // Start the autoscroll
        scrollView.post(autoScrollTask)

        // Handler to track inactivity
        val handler = Handler(Looper.getMainLooper())
        val inactivityDelay = 3000L // delay before resuming autoscroll

        // Function to restart the autoscroll after inactivity
        val inactivityRunnable = object : Runnable {
            override fun run() {
                // Restart the autoscroll
                scrollView.post(autoScrollTask)
            }
        }

        // Stopping the autoscroll when touched
        scrollView.setOnTouchListener { _, _ ->
            scrollView.removeCallbacks(autoScrollTask) // Stop the autoscroll
            handler.removeCallbacks(inactivityRunnable)

            // Schedule a task to resume scrolling
            handler.postDelayed(inactivityRunnable, inactivityDelay)

            false // Allow other touch events
        }


    }

    private fun loadCSVFromAssets() {
        try {
            val inputStream = assets.open("mach_shorthnd.csv")
            val reader = CSVReader(InputStreamReader(inputStream))
            parseCSV(reader)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun parseCSV(reader: CSVReader) {
        var line: Array<String>?
        reader.readNext() // Skip header row
        while (reader.readNext().also { line = it } != null) {
            val word = line!![0].trim()
            val key_combinations = line!![1].trim()
            shorthandEntries.add(ShorthandEntry(word, key_combinations))
        }
    }

    private fun searchWordForCombination(key_combination: String): String? {
        return shorthandEntries.firstOrNull { it.key_combinations == key_combination }?.word
    }

    private fun capitalizeFirst(input: String): String {
        return input.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
    }
}
