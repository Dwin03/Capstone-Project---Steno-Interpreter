package com.example.myapp

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.View

class StrokeAnimationView(context: Context, attrs: AttributeSet) : View(context, attrs) {
    private var strokes: FloatArray? = null

    /**
     * Sets the stroke data and requests a redraw.
     *
     * The stroke data is expected to be a flat FloatArray where a pair (-1f, -1f)
     * indicates the break between strokes.
     */
    fun setStrokes(strokes: FloatArray) {
        this.strokes = strokes
        invalidate() // Request a redraw
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        strokes?.let { points ->
            if (points.size < 4) return  // At least two points are needed for one line segment

            val paint = Paint().apply {
                color = Color.BLACK
                strokeWidth = 5f
                style = Paint.Style.STROKE
                isAntiAlias = true
            }

            var path: Path? = null

            // Iterate over the points in steps of two (x, y)
            for (i in points.indices step 2) {
                if (i + 1 >= points.size) break  // Ensure there is a valid pair

                val x = points[i]
                val y = points[i + 1]

                // Check for a stroke separator marker (-1, -1)
                if (x == -1f && y == -1f) {
                    // If we have an existing path, draw it and then reset for the next stroke
                    path?.let { canvas.drawPath(it, paint) }
                    path = null
                    continue
                }

                // If no path exists, start a new one with a moveTo
                if (path == null) {
                    path = Path().apply {
                        moveTo(x, y)
                    }
                } else {
                    // Otherwise, add a line to the current path
                    path.lineTo(x, y)
                }
            }

            // Draw any remaining path
            path?.let { canvas.drawPath(it, paint) }
        }
    }
}
