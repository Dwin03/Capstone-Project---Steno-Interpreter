package com.example.myapp

import android.content.Context
import android.content.Intent
import android.content.res.AssetManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.os.Bundle
import android.os.SystemClock
import android.util.Log
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.firebase.database.FirebaseDatabase

class ShorthandGame : AppCompatActivity() {

    // Custom drawing view
    private lateinit var drawingView: DrawingView

    // UI elements for instructions, timer, accuracy and next button.
    private lateinit var instructionTextView: TextView
    private lateinit var timerTextView: TextView
    private lateinit var accuracyTextView: TextView
    private lateinit var nextButton: Button

    // Game round variables
    private var selectedLevel: Int = 1
    private lateinit var currentStrokes: List<String> // List of file names from the level folder
    private var currentStrokeIndex = 0

    // Timing and accuracy accumulation
    private var strokeStartTime = 0L
    private var totalTime: Long = 0L
    private var totalAccuracy = 0f

    // Firebase Database reference (using Realtime Database in this example)
    private val firebaseDatabase = FirebaseDatabase.getInstance()
    private val resultsRef = firebaseDatabase.getReference("gameResults")

    // Base asset folder for strokes. (Assumes images are in assets/dataset/level_X/)
    private val baseAssetPath = "dataset"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.design_shorthand_game)

        // Retrieve selected level (passed from previous activity)
        selectedLevel = intent.getIntExtra("level", 1)

        // Find UI elements from layout.
        instructionTextView = findViewById(R.id.instructionTextView)
        timerTextView = findViewById(R.id.timerTextView)
        accuracyTextView = findViewById(R.id.accuracyTextView)
        nextButton = findViewById(R.id.nextButton)

        // Back button to return to previous screen.
        val goToStrokes = findViewById<ImageButton>(R.id.backToStrokesButton)
        goToStrokes.setOnClickListener {
            val nextPage = Intent(this, ShorthandStrokes::class.java)
            startActivity(nextPage)
        }

        // Replace placeholder view with our DrawingView.
        val placeholderView = findViewById<View>(R.id.gameDrawingView)
        drawingView = DrawingView(this).apply {
            layoutParams = placeholderView.layoutParams
            id = placeholderView.id
            setBackgroundColor(ContextCompat.getColor(context, android.R.color.white))
            // When user lifts finger, evaluate current stroke.
            onStrokeFinished = { evaluateCurrentStroke() }
        }
        (placeholderView.parent as ViewGroup).apply {
            removeView(placeholderView)
            addView(drawingView)
        }

        // Reset button to clear drawing.
        val resetButton = findViewById<Button>(R.id.resetButton)
        resetButton.setOnClickListener { drawingView.clearDrawing() }

        // Next button: moves to next stroke or submits final result.
        nextButton.setOnClickListener { moveToNextStroke() }

        // Load available stroke names for the selected level.
        currentStrokes = loadStrokeNamesForLevel(selectedLevel)
        if (currentStrokes.size < 5) {
            Toast.makeText(this, "Not enough strokes available for level $selectedLevel", Toast.LENGTH_LONG).show()
            finish()
            return
        }
        // Randomly select 5 strokes.
        currentStrokes = currentStrokes.shuffled().take(5)
        currentStrokeIndex = 0
        totalTime = 0L
        totalAccuracy = 0f

        // Set up first stroke.
        setupCurrentStroke()
    }

    /**
     * Loads file names from assets/dataset/level_{selectedLevel}.
     */
    private fun loadStrokeNamesForLevel(level: Int): List<String> {
        val assetManager: AssetManager = assets
        val folderPath = "levels/Level_$level"
        return try {
            assetManager.list(folderPath)?.toList() ?: emptyList()
        } catch (e: Exception) {
            Log.e("ShorthandGame", "Error loading strokes for level $level: ${e.message}")
            emptyList()
        }
    }

    /**
     * Sets up the UI for the current stroke.
     */
    private fun setupCurrentStroke() {
        // Display the current stroke name in the instruction TextView.
        val strokeName = currentStrokes[currentStrokeIndex]
        instructionTextView.text = "Draw: $strokeName"

        // Reset timer and accuracy display.
        timerTextView.text = "Time: 0 sec"
        accuracyTextView.text = "Accuracy: 0%"
        drawingView.clearDrawing()

        // Start timing for this stroke.
        strokeStartTime = SystemClock.elapsedRealtime()

        // Update nextButton text: if last stroke, show "Submit"; otherwise, "Next".
        nextButton.text = if (currentStrokeIndex == 4) "Submit" else "Next"
    }

    /**
     * Called when the user lifts their finger. Evaluates the drawn stroke.
     */
    private fun evaluateCurrentStroke() {
        // Calculate elapsed time for this stroke.
        val strokeTime = SystemClock.elapsedRealtime() - strokeStartTime
        timerTextView.text = "Time: ${strokeTime / 1000} sec"

        // Load reference image for the current stroke.
        val strokeName = currentStrokes[currentStrokeIndex]
        val refImagePath = "levels/Level_$selectedLevel/$strokeName"
        val refBitmap: Bitmap? = try {
            assets.open(refImagePath).use { BitmapFactory.decodeStream(it) }
        } catch (e: Exception) {
            Toast.makeText(this, "Failed to load reference image: $refImagePath", Toast.LENGTH_SHORT).show()
            null
        }
        if (refBitmap == null) return

        // Capture the user's drawing as a bitmap.
        val userBitmap = Bitmap.createBitmap(drawingView.width, drawingView.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(userBitmap)
        drawingView.draw(canvas)

        // Compare the drawn image with the reference image.
        val accuracy = compareBitmaps(userBitmap, refBitmap)
        accuracyTextView.text = "Accuracy: ${"%.2f".format(accuracy)}%"

        // Accumulate this stroke's time and accuracy.
        totalTime += strokeTime
        totalAccuracy += accuracy
    }

    /**
     * Moves to the next stroke round or finishes the game.
     */
    private fun moveToNextStroke() {
        // Make sure the current stroke was evaluated.
        if (accuracyTextView.text.toString() == "Accuracy: 0%") {
            Toast.makeText(this, "Please draw your stroke before proceeding.", Toast.LENGTH_SHORT).show()
            return
        }
        currentStrokeIndex++
        if (currentStrokeIndex < 5) {
            setupCurrentStroke()
        } else {
            // Round complete: compute overall average accuracy.
            val averageAccuracy = totalAccuracy / 5
            // Save the result to Firebase.
            saveGameResult(selectedLevel, totalTime, averageAccuracy)
            Toast.makeText(
                this,
                "Round complete!\nAvg Accuracy: ${"%.2f".format(averageAccuracy)}%\nTotal Time: ${totalTime / 1000} sec",
                Toast.LENGTH_LONG
            ).show()
            // Optionally, navigate to a summary screen or return to level selection.
            val intent = Intent(this, ShorthandLevels::class.java)
            startActivity(intent)
            finish()
        }
    }

    /**
     * Saves the game result (level, total time, and average accuracy) to Firebase.
     */
    private fun saveGameResult(level: Int, totalTime: Long, averageAccuracy: Float) {
        val result = mapOf(
            "level" to level,
            "totalTime" to totalTime,
            "averageAccuracy" to averageAccuracy,
            "timestamp" to System.currentTimeMillis()
        )
        resultsRef.push().setValue(result)
            .addOnSuccessListener { Log.d("ShorthandGame", "Game result saved successfully.") }
            .addOnFailureListener { e -> Log.e("ShorthandGame", "Error saving game result: ${e.message}") }
    }

    /**
     * Converts the given bitmap into a binary mask.
     */
    private fun bitmapToBinaryMask(bitmap: Bitmap, threshold: Int = 200): Array<BooleanArray> {
        val width = bitmap.width
        val height = bitmap.height
        val mask = Array(width) { BooleanArray(height) }
        for (x in 0 until width) {
            for (y in 0 until height) {
                val pixel = bitmap.getPixel(x, y)
                val red = (pixel shr 16) and 0xFF
                val green = (pixel shr 8) and 0xFF
                val blue = pixel and 0xFF
                val gray = (0.299 * red + 0.587 * green + 0.114 * blue).toInt()
                mask[x][y] = gray < threshold
            }
        }
        return mask
    }

    /**
     * Dilates a binary mask by the given radius. For every true pixel, marks pixels in its neighborhood
     * (within the given radius) as true.
     */
    private fun dilateMask(mask: Array<BooleanArray>, radius: Int): Array<BooleanArray> {
        val width = mask.size
        val height = mask[0].size
        val dilated = Array(width) { BooleanArray(height) { false } }
        for (x in 0 until width) {
            for (y in 0 until height) {
                if (mask[x][y]) {
                    for (dx in -radius..radius) {
                        for (dy in -radius..radius) {
                            if (dx * dx + dy * dy <= radius * radius) {
                                val newX = x + dx
                                val newY = y + dy
                                if (newX in 0 until width && newY in 0 until height) {
                                    dilated[newX][newY] = true
                                }
                            }
                        }
                    }
                }
            }
        }
        return dilated
    }

    /**
     * Compares two bitmaps using an Intersection over Union (IoU) metric.
     * Both images are scaled (if needed), converted to binary masks, dilated, and then compared.
     */
    private fun compareBitmaps(userBitmap: Bitmap, refBitmap: Bitmap): Float {
        val scaledRef = Bitmap.createScaledBitmap(refBitmap, userBitmap.width, userBitmap.height, true)
        val userMask = bitmapToBinaryMask(userBitmap, threshold = 200)
        val refMask = bitmapToBinaryMask(scaledRef, threshold = 200)

        // Adjust the dilation radius as needed.
        val dilationRadius = 75
        val dilatedUserMask = dilateMask(userMask, dilationRadius)
        val dilatedRefMask = dilateMask(refMask, dilationRadius)

        var intersection = 0
        var union = 0

        for (x in 0 until userBitmap.width) {
            for (y in 0 until userBitmap.height) {
                val userPixel = dilatedUserMask[x][y]
                val refPixel = dilatedRefMask[x][y]
                if (userPixel || refPixel) {
                    union++
                    if (userPixel && refPixel) intersection++
                }
            }
        }
        if (union == 0) return 0f
        return (intersection.toFloat() / union.toFloat()) * 100f
    }

    /**
     * Custom DrawingView: allows the user to draw a stroke. Invokes onStrokeFinished when the user lifts their finger.
     */
    inner class DrawingView(context: Context) : View(context) {
        private val path = Path()
        private val paint = Paint().apply {
            color = ContextCompat.getColor(context, android.R.color.black)
            style = Paint.Style.STROKE
            strokeWidth = 8f
            isAntiAlias = true
        }
        // Callback to be invoked on finger-up.
        var onStrokeFinished: (() -> Unit)? = null

        override fun onTouchEvent(event: MotionEvent): Boolean {
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    path.moveTo(event.x, event.y)
                    return true
                }
                MotionEvent.ACTION_MOVE -> {
                    path.lineTo(event.x, event.y)
                    invalidate()
                }
                MotionEvent.ACTION_UP -> {
                    invalidate()
                    onStrokeFinished?.invoke()
                }
            }
            return super.onTouchEvent(event)
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            canvas.drawPath(path, paint)
        }

        fun clearDrawing() {
            path.reset()
            invalidate()
        }
    }
}
