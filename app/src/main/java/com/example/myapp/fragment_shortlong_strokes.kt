package com.example.myapp

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.os.Bundle
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class fragment_shortlong_strokes : Fragment(R.layout.desfrag_shortlong_strokes) {

    private lateinit var drawingView: DrawingView


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.desfrag_shortlong_strokes, container, false)

        // Initialize DrawingView
        val placeholderView = view.findViewById<View>(R.id.drawingView)
        val parentLayout = placeholderView.parent as ConstraintLayout

        drawingView = DrawingView(requireContext()).apply {
            layoutParams = placeholderView.layoutParams
            id = placeholderView.id
            setBackgroundColor(ContextCompat.getColor(context, android.R.color.white))
        }
        parentLayout.removeView(placeholderView)
        parentLayout.addView(drawingView)

        // Set up Undo button
        view.findViewById<Button>(R.id.undoButton).setOnClickListener {
            drawingView.undo()
        }

        // Set up Go button: When pressed, capture the drawing, process it, and display the steno name.
        view.findViewById<Button>(R.id.goButton).setOnClickListener {
            // Capture the drawing as a bitmap.
            val bitmap = Bitmap.createBitmap(drawingView.width, drawingView.height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            drawingView.draw(canvas)

            // Get reference to result EditText.
            val resultEditText = view.findViewById<EditText>(R.id.resultDisplay)

            // Process the drawing in a background coroutine.
            viewLifecycleOwner.lifecycleScope.launch {
                val strokeName = getBestMatchingStroke(bitmap)  // Use 'bitmap' here, not drawnBitmap.
                // Update the result on the main thread.
                resultEditText.setText(strokeName)
            }
        }


        return view
    }

    private var candidateStrokes: List<String>? = null

    // Function to load candidate strokes (called once, for example in onCreate)
    private suspend fun loadCandidateStrokes(): List<String> {
        if (candidateStrokes == null) {
            candidateStrokes = withContext(Dispatchers.IO) {
                requireContext().assets.list("dataset")?.toList() ?: emptyList()
            }
        }
        return candidateStrokes!!
    }

    /**
     * Stub function to process the drawn stroke.
     * Replace this with your actual logic (e.g. a TFLite model or direct image matching)
     * to determine the steno stroke's name.
     */

    private suspend fun getBestMatchingStroke(bitmap: Bitmap): String = coroutineScope {
        // Dynamically load candidate strokes from assets.
        val candidates = listOf("art", "aim", "all", "afraid", "aid")
        // Launch concurrent tasks for each candidate
        Toast.makeText(requireContext(), "Processing...", Toast.LENGTH_SHORT).show()
        val deferredResults = candidates.map { stroke ->
            async(Dispatchers.IO) {
                val assetPath = "dataset/$stroke/img1.png"
                try {
                    val refBitmap = requireContext().assets.open(assetPath).use { BitmapFactory.decodeStream(it) }
                    val similarity = compareBitmaps(bitmap, refBitmap)
                    stroke to similarity
                } catch (e: Exception) {
                    Toast.makeText(requireContext(), "Error loading $assetPath", Toast.LENGTH_SHORT).show()
                    // Log.e("StrokeMatching", "Error loading $assetPath", e)
                    stroke to 0f
                }
            }
        }
        // Await all results and find the candidate with the highest similarity
        val results = deferredResults.awaitAll()
        results.maxByOrNull { it.second }?.first ?: "Unknown"
    }



    /**
     * Converts a bitmap to a binary mask.
     * Pixels with a grayscale value below the threshold are marked as true (i.e. stroke).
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
                // Calculate grayscale value using standard luminosity formula.
                val gray = (0.299 * red + 0.587 * green + 0.114 * blue).toInt()
                mask[x][y] = gray < threshold
            }
        }
        return mask
    }

    /**
     * Dilates a binary mask by a given radius.
     * For each pixel marked true in the original mask, its neighbors within the specified radius are also marked true.
     */
    private fun dilateMask(mask: Array<BooleanArray>, radius: Int): Array<BooleanArray> {
        val width = mask.size
        val height = mask[0].size
        val dilated = Array(width) { BooleanArray(height) { false } }
        for (x in 0 until width) {
            for (y in 0 until height) {
                if (mask[x][y]) {
                    // Mark all pixels within the radius as true.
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
     * Compares two bitmaps (userBitmap and refBitmap) using an Intersection over Union (IoU) metric.
     *
     * The method scales the reference bitmap to match the user bitmap's dimensions (if necessary),
     * converts both images to binary masks using a threshold,
     * optionally applies dilation to account for minor misalignments,
     * and then computes the IoU, returning a percentage.
     */
    private fun compareBitmaps(userBitmap: Bitmap, refBitmap: Bitmap): Float {
        // Scale the reference image to the user drawing dimensions.
        val scaledRef = Bitmap.createScaledBitmap(refBitmap, userBitmap.width, userBitmap.height, true)

        // Convert both bitmaps to binary masks.
        val userMask = bitmapToBinaryMask(userBitmap, threshold = 200)
        val refMask = bitmapToBinaryMask(scaledRef, threshold = 200)

        // Apply dilation to both masks. Adjust the radius as needed.
        val dilationRadius = 50  // Experiment with this value for tolerance.
        val dilatedUserMask = dilateMask(userMask, dilationRadius)
        val dilatedRefMask = dilateMask(refMask, dilationRadius)

        var intersection = 0
        var union = 0
        // Compute the IoU.
        for (x in 0 until userBitmap.width) {
            for (y in 0 until userBitmap.height) {
                val userPixel = dilatedUserMask[x][y]
                val refPixel = dilatedRefMask[x][y]
                if (userPixel || refPixel) {
                    union++
                    if (userPixel && refPixel) {
                        intersection++
                    }
                }
            }
        }
        // If union is zero (no stroke), return 0.
        if (union == 0) return 0f
        return (intersection.toFloat() / union.toFloat()) * 100f
    }


    inner class DrawingView(context: Context) : View(context) {
        private val paths = mutableListOf<Path>()
        private val undonePaths = mutableListOf<Path>()
        private var currentPath = Path()
        private val paint = Paint().apply {
            color = ContextCompat.getColor(context, android.R.color.black)
            style = Paint.Style.STROKE
            strokeWidth = 8f
            isAntiAlias = true
        }

        override fun onTouchEvent(event: MotionEvent): Boolean {
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    currentPath = Path() // Start a new path
                    currentPath.moveTo(event.x, event.y)
                    paths.add(currentPath)
                    undonePaths.clear() // Clear redo stack
                    return true
                }
                MotionEvent.ACTION_MOVE -> {
                    currentPath.lineTo(event.x, event.y)
                    invalidate()
                }
            }
            return super.onTouchEvent(event)
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            for (path in paths) {
                canvas.drawPath(path, paint)
            }
        }

        fun undo() {
            if (paths.isNotEmpty()) {
                val lastPath = paths.removeAt(paths.size - 1)
                undonePaths.add(lastPath)
                invalidate()
            }
        }

        fun clearDrawing() {
            paths.clear()
            undonePaths.clear()
            invalidate()
        }
    }
}
