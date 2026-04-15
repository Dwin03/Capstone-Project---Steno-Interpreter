package com.example.myapp

import android.content.Intent
import android.content.res.AssetManager
import android.graphics.BitmapFactory
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class ShorthandStrokes : AppCompatActivity() {
    private lateinit var textContainer: LinearLayout    // Upper container for overall stats and candidate words.
    private lateinit var wordsContainer: LinearLayout     // Lower container for displaying the stroke image.
    private var selectedLevel: Int = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.design_shorthand_strokes)

        // Retrieve the selected level passed from the levels screen.
        selectedLevel = intent.getIntExtra("level", 1)

        textContainer = findViewById(R.id.textContainer)
        wordsContainer = findViewById(R.id.wordsContainer)

        // Back button returns to level selection.
        val goBackButton = findViewById<ImageButton>(R.id.backToLevelButton)
        goBackButton.setOnClickListener {
            val nextPage = Intent(this, ShorthandLevels::class.java)
            startActivity(nextPage)
            finish()
        }

        // Play game button: launches the actual game.
        val goToGame = findViewById<Button>(R.id.goToGameButton)
        goToGame.setOnClickListener {
            val nextPage = Intent(this, ShorthandGame::class.java)
            startActivity(nextPage)
        }

        // Display the overall stats and candidate word list.
        displayOverallStatsAndWordList()
    }

    /**
     * Displays overall statistics (dummy values) and loads the candidate steno words
     * by listing the subfolder names from assets/levels/Level_{selectedLevel}.
     * We filter out any entries that look like files (e.g., contain a '.').
     */
    private fun displayOverallStatsAndWordList() {
        // Now list candidate steno words from assets/levels/Level_{selectedLevel}.
        val assetManager: AssetManager = assets
        // Note: Adjust folder path case if necessary – our folders are named "Level_1" etc.
        val folderPath = "levels/Level_$selectedLevel"
        try {
            // Filter out entries that contain a dot (assuming these are files, not folders).
            val wordFolders = assetManager.list(folderPath)
                ?.filter { !it.contains(".") }
                ?.toList() ?: emptyList()

            if (wordFolders.isEmpty()) {
                val emptyText = TextView(this).apply {
                    text = "No steno words found for level $selectedLevel."
                    setTextColor(Color.WHITE)
                    textSize = 16f
                }
                textContainer.addView(emptyText)
            } else {
                // For each folder, create a clickable TextView.
                for (word in wordFolders) {
                    val wordTv = TextView(this).apply {
                        text = word
                        textSize = 18f
                        setTextColor(Color.WHITE)
                        setPadding(16, 16, 16, 16)
                        setBackgroundColor(Color.parseColor("#55000000"))
                    }
                    wordTv.setOnClickListener {
                        loadAndDisplayStrokeImage(word)
                    }
                    textContainer.addView(wordTv)
                }
            }
        } catch (e: Exception) {
            Log.e("ShorthandStrokes", "Error listing folders from $folderPath: ${e.message}")
            val errorTv = TextView(this).apply {
                text = "Error loading word list."
                textSize = 16f
                setTextColor(Color.RED)
            }
            textContainer.addView(errorTv)
        }
    }

    /**
     * Loads and displays the stroke image for the given steno word.
     * Assumes the reference image is at assets/levels/Level_{selectedLevel}/{word}/img1.png.
     * The image is shown in the lower container (wordsContainer), replacing any previous image.
     */
    private fun loadAndDisplayStrokeImage(word: String) {
        // Clear the lower container.
        wordsContainer.removeAllViews()
        // Build the asset path – note folder name's case must match the actual assets.
        val assetPath = "levels/Level_$selectedLevel/$word/img1.png"
        try {
            val bitmap = assets.open(assetPath).use { BitmapFactory.decodeStream(it) }
            val imageView = ImageView(this).apply {
                setImageBitmap(bitmap)
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    setMargins(16, 16, 16, 16)
                }
                scaleType = ImageView.ScaleType.FIT_CENTER
            }
            wordsContainer.addView(imageView)
        } catch (e: Exception) {
            Log.e("ShorthandStrokes", "Error loading image from $assetPath: ${e.message}")
            val errorTv = TextView(this).apply {
                text = "No stroke image found for $word."
                textSize = 16f
                setTextColor(Color.RED)
            }
            wordsContainer.addView(errorTv)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
    }
}
